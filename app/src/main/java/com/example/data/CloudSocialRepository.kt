package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.security.SecureRandom

class CloudSocialRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(limitCount: Long = 50L): Flow<List<LeaderboardEntryDoc>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereGreaterThanOrEqualTo("totalXp", 0L)
                .orderBy("totalXp", Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePublicTeams(): Flow<List<StudyTeamDoc>> = flow {
        val uid = requireUserId()
        val path = "teams"
        emitAll(
            db.collection(path)
                .whereEqualTo("publicVisible", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyTeamDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.totalTeamXp }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTeamMembers(teamId: String): Flow<List<TeamMemberDoc>> = flow {
        val uid = requireUserId()
        if (teamId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "teams/$teamId/members"
        emitAll(
            db.collection("teams").document(teamId).collection("members")
                .whereEqualTo("teamId", teamId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TeamMemberDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.totalXp }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveOnboardingProfile(
        email: String,
        firstName: String,
        surname: String,
        nickname: String,
        phoneNumber: String,
        rawPassword: String,
        initialProgress: UserProgress
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val userPath = "users/$uid"
        return try {
            val cleanEmail = email.trim().take(120)
            val cleanFirst = firstName.trim().take(50)
            val cleanSurname = surname.trim().take(50)
            val cleanNick = nickname.trim().take(30)
            val cleanPhone = phoneNumber.trim().take(30)

            require(cleanEmail.length >= 3) { "Lütfen geçerli bir e-posta adresi gir." }
            require(cleanFirst.isNotEmpty()) { "Lütfen adını gir." }
            require(cleanSurname.isNotEmpty()) { "Lütfen soyadını gir." }
            require(cleanNick.length >= 2) { "Kullanıcı adı en az 2 karakter olmalıdır." }
            require(cleanPhone.length >= 5) { "Lütfen geçerli bir telefon numarası gir." }
            require(rawPassword.length >= 4) { "Şifre en az 4 karakter olmalıdır." }

            val passcodeHash = hashSaltedPasscode(uid, rawPassword)
            val existingUserDoc = db.collection("users").document(uid).get().await()

            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            val lbRef = db.collection("leaderboard").document(uid)

            if (existingUserDoc.exists()) {
                val prevXp = existingUserDoc.getLong("totalXp") ?: initialProgress.totalXp.toLong()
                val prevCoins = existingUserDoc.getLong("goldCoins") ?: initialProgress.goldCoins.toLong()
                val prevStreak = (existingUserDoc.getLong("dailyStreak") ?: initialProgress.dailyStreak.toLong()).coerceAtLeast(1L)
                val prevEnergy = (existingUserDoc.getLong("energy") ?: initialProgress.hearts.toLong()).coerceIn(0L, 5L)
                val prevPlan = existingUserDoc.getString("planTier") ?: PlanTier.FREE.name
                val prevTeam = existingUserDoc.getString("teamId") ?: ""

                batch.update(
                    userRef,
                    mapOf(
                        "email" to cleanEmail,
                        "firstName" to cleanFirst,
                        "surname" to cleanSurname,
                        "nickname" to cleanNick,
                        "phoneNumber" to cleanPhone,
                        "passcodeHash" to passcodeHash,
                        "onboardingDone" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val lbDoc = db.collection("leaderboard").document(uid).get().await()
                if (lbDoc.exists()) {
                    batch.update(
                        lbRef,
                        mapOf(
                            "nickname" to cleanNick,
                            "planTier" to prevPlan,
                            "totalXp" to prevXp,
                            "dailyStreak" to prevStreak,
                            "teamId" to prevTeam,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    batch.set(
                        lbRef,
                        mapOf(
                            "userId" to uid,
                            "nickname" to cleanNick,
                            "planTier" to prevPlan,
                            "totalXp" to prevXp,
                            "dailyStreak" to prevStreak,
                            "teamId" to prevTeam,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            } else {
                val startXp = initialProgress.totalXp.toLong().coerceAtLeast(0L)
                val startCoins = initialProgress.goldCoins.toLong().coerceAtLeast(0L)
                val startStreak = initialProgress.dailyStreak.toLong().coerceAtLeast(1L)
                val startEnergy = initialProgress.hearts.toLong().coerceIn(0L, 5L)
                val completedList = initialProgress.completedLessonIds.toList().take(50)

                batch.set(
                    userRef,
                    mapOf(
                        "userId" to uid,
                        "email" to cleanEmail,
                        "firstName" to cleanFirst,
                        "surname" to cleanSurname,
                        "nickname" to cleanNick,
                        "phoneNumber" to cleanPhone,
                        "passcodeHash" to passcodeHash,
                        "planTier" to PlanTier.FREE.name,
                        "privateLessonsActive" to false,
                        "totalXp" to startXp,
                        "goldCoins" to startCoins,
                        "dailyStreak" to startStreak,
                        "energy" to startEnergy,
                        "completedLessonIds" to completedList,
                        "teamId" to "",
                        "onboardingDone" to true,
                        "tutorialDone" to false,
                        "subscriptionPriceTry" to 0L,
                        "subscriptionRenewalEpochMs" to 0L,
                        "playPurchaseToken" to "",
                        "playOrderId" to "",
                        "bio" to initialProgress.bio.take(160),
                        "avatarPresetId" to initialProgress.avatarPresetId.ifBlank { ProfileAvatarPreset.HOPPY_CLASSIC.id }.take(40),
                        "youtubeUrl" to initialProgress.youtubeUrl.take(160),
                        "instagramHandle" to initialProgress.instagramHandle.take(80),
                        "websiteUrl" to initialProgress.websiteUrl.take(160),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                batch.set(
                    lbRef,
                    mapOf(
                        "userId" to uid,
                        "nickname" to cleanNick,
                        "planTier" to PlanTier.FREE.name,
                        "totalXp" to startXp,
                        "dailyStreak" to startStreak,
                        "teamId" to "",
                        "avatarPresetId" to initialProgress.avatarPresetId.ifBlank { ProfileAvatarPreset.HOPPY_CLASSIC.id }.take(40),
                        "youtubeUrl" to initialProgress.youtubeUrl.take(160),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun markTutorialDone(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "tutorialDone" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncProgressToCloud(
        progress: UserProgress,
        profile: UserProfileDoc?,
        xpDelta: Long = 0L
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (profile == null || !profile.onboardingDone) return Result.success(Unit)

        val userPath = "users/$uid"
        return try {
            val batch = db.batch()
            val newXp = progress.totalXp.toLong().coerceAtLeast(0L)
            val newCoins = progress.goldCoins.toLong().coerceAtLeast(0L)
            val newStreak = progress.dailyStreak.toLong().coerceAtLeast(1L)
            val newEnergy = progress.hearts.toLong().coerceIn(0L, 5L)
            val completedList = progress.completedLessonIds.toList().take(50)

            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "totalXp" to newXp,
                    "goldCoins" to newCoins,
                    "dailyStreak" to newStreak,
                    "energy" to newEnergy,
                    "completedLessonIds" to completedList,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.update(
                db.collection("leaderboard").document(uid),
                mapOf(
                    "totalXp" to newXp,
                    "dailyStreak" to newStreak,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (profile.teamId.isNotBlank()) {
                val teamRef = db.collection("teams").document(profile.teamId)
                val memberRef = teamRef.collection("members").document(uid)
                batch.update(
                    memberRef,
                    mapOf(
                        "totalXp" to newXp,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (xpDelta > 0L) {
                    batch.update(
                        teamRef,
                        mapOf(
                            "totalTeamXp" to FieldValue.increment(xpDelta),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun recordTeamGamePoints(
        profile: UserProfileDoc,
        clubPoints: Int,
        personalXp: Int
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Oturum açılmamış."))
        val pts = clubPoints.toLong().coerceAtLeast(1L)
        val xp = personalXp.toLong().coerceAtLeast(1L)
        val teamPath = if (profile.teamId.isNotBlank()) "teams/${profile.teamId}" else "users/$uid"

        return try {
            val batch = db.batch()

            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "totalXp" to FieldValue.increment(xp),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("leaderboard").document(uid),
                mapOf(
                    "totalXp" to FieldValue.increment(xp),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (profile.teamId.isNotBlank()) {
                val teamRef = db.collection("teams").document(profile.teamId)
                val memberRef = teamRef.collection("members").document(uid)
                batch.update(
                    teamRef,
                    mapOf(
                        "totalTeamXp" to FieldValue.increment(pts),
                        "clubGamesPlayed" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    memberRef,
                    mapOf(
                        "totalXp" to FieldValue.increment(xp),
                        "clubPointsContributed" to FieldValue.increment(pts),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, teamPath)
            Result.failure(e)
        }
    }

    suspend fun subscribeStorePass(
        profile: UserProfileDoc,
        sku: StoreSubscriptionSku,
        purchaseToken: String = "",
        orderId: String = ""
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Oturum açılmamış."))
        val path = "users/$uid"
        val renewalMs = System.currentTimeMillis() + 30L * 24L * 60L * 60L * 1000L
        val nextPlan = sku.targetPlanTier?.name ?: profile.planTier
        val nextPrivateLessons = profile.privateLessonsActive || sku.unlocksPrivateLessons
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "planTier" to nextPlan,
                    "privateLessonsActive" to nextPrivateLessons,
                    "subscriptionPriceTry" to sku.monthlyPriceTry,
                    "subscriptionRenewalEpochMs" to renewalMs,
                    "playPurchaseToken" to purchaseToken.take(512),
                    "playOrderId" to orderId.take(128),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("leaderboard").document(uid),
                mapOf(
                    "planTier" to nextPlan,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (profile.teamId.isNotBlank() && sku.targetPlanTier != null) {
                val teamSnap = db.collection("teams").document(profile.teamId).get().await()
                if (teamSnap.exists()) {
                    val teamOwner = teamSnap.getString("ownerId")
                    if (teamOwner == uid) {
                        batch.update(
                            db.collection("teams").document(profile.teamId),
                            mapOf(
                                "planTier" to nextPlan,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    batch.update(
                        db.collection("teams").document(profile.teamId)
                            .collection("members").document(uid),
                        mapOf(
                            "planTier" to nextPlan,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun subscribeProGamepass(
        profile: UserProfileDoc,
        purchaseToken: String = "",
        orderId: String = ""
    ): Result<Unit> = subscribeStorePass(profile, StoreSubscriptionSku.PRO_GAMEPASS, purchaseToken, orderId)

    suspend fun cancelProGamepass(profile: UserProfileDoc): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "planTier" to PlanTier.FREE.name,
                    "privateLessonsActive" to false,
                    "subscriptionPriceTry" to 0L,
                    "subscriptionRenewalEpochMs" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("leaderboard").document(uid),
                mapOf(
                    "planTier" to PlanTier.FREE.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (profile.teamId.isNotBlank()) {
                batch.update(
                    db.collection("teams").document(profile.teamId)
                        .collection("members").document(uid),
                    mapOf(
                        "planTier" to PlanTier.FREE.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createTeam(
        teamName: String,
        profile: UserProfileDoc
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = teamName.trim()
        if (cleanName.length !in 2..40) {
            return Result.failure(IllegalArgumentException("Kulüp adı 2–40 karakter arasında olmalıdır."))
        }
        if (profile.teamId.isNotBlank()) {
            return Result.failure(IllegalStateException("Yeni bir kulüp kurmadan önce mevcut kulübünden ayrıl."))
        }

        val teamRef = db.collection("teams").document()
        val teamId = teamRef.id
        val inviteCode = generateInviteCode()
        val planTier = PlanTier.fromRaw(profile.planTier).name

        return try {
            val batch = db.batch()
            batch.set(
                teamRef,
                mapOf(
                    "name" to cleanName,
                    "inviteCode" to inviteCode,
                    "ownerId" to uid,
                    "planTier" to planTier,
                    "memberCount" to 1L,
                    "totalTeamXp" to profile.totalXp.coerceAtLeast(0L),
                    "clubGamesPlayed" to 0L,
                    "publicVisible" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                teamRef.collection("members").document(uid),
                mapOf(
                    "teamId" to teamId,
                    "userId" to uid,
                    "nickname" to profile.nickname.ifBlank { profile.firstName },
                    "planTier" to planTier,
                    "totalXp" to profile.totalXp.coerceAtLeast(0L),
                    "clubPointsContributed" to 0L,
                    "role" to "OWNER",
                    "joinedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "teamId" to teamId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("leaderboard").document(uid),
                mapOf(
                    "teamId" to teamId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(inviteCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "teams/$teamId")
            Result.failure(e)
        }
    }

    suspend fun joinTeam(
        team: StudyTeamDoc,
        profile: UserProfileDoc
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Oturum açılmamış."))
        if (profile.teamId.isNotBlank()) {
            return Result.failure(IllegalStateException("Zaten bir kulüptesin. Başka kulübe geçmek için önce ayrıl."))
        }
        if (team.isFullForTier) {
            val msg = if (team.tier == PlanTier.PLUS) {
                "Plus kulüpler en fazla 10 üyeyle sınırlıdır. Premium Pro (₺119/ay) ile sınırsız üye açabilirsin!"
            } else {
                "Ücretsiz kulüpler en fazla 3 üyeyle sınırlıdır. Mağazadan Plus (₺59/ay) veya Premium Pro (₺119/ay) alarak kapasiteyi artırabilirsin!"
            }
            return Result.failure(IllegalStateException(msg))
        }

        val teamPath = "teams/${team.id}"
        return try {
            val teamRef = db.collection("teams").document(team.id)
            val batch = db.batch()
            batch.update(
                teamRef,
                mapOf(
                    "memberCount" to FieldValue.increment(1L),
                    "totalTeamXp" to FieldValue.increment(profile.totalXp.coerceAtLeast(0L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                teamRef.collection("members").document(uid),
                mapOf(
                    "teamId" to team.id,
                    "userId" to uid,
                    "nickname" to profile.nickname.ifBlank { profile.firstName },
                    "planTier" to PlanTier.fromRaw(profile.planTier).name,
                    "totalXp" to profile.totalXp.coerceAtLeast(0L),
                    "clubPointsContributed" to 0L,
                    "role" to "MEMBER",
                    "joinedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "teamId" to team.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("leaderboard").document(uid),
                mapOf(
                    "teamId" to team.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, teamPath)
            Result.failure(e)
        }
    }

    suspend fun joinTeamByInviteCode(
        inviteCode: String,
        profile: UserProfileDoc
    ): Result<Unit> {
        val cleanCode = inviteCode.trim().uppercase()
        if (cleanCode.length !in 4..12) {
            return Result.failure(IllegalArgumentException("Enter a valid 4–12 character invite code."))
        }
        return try {
            val snap = db.collection("teams")
                .whereEqualTo("publicVisible", true)
                .whereEqualTo("inviteCode", cleanCode)
                .limit(1)
                .get()
                .await()
            val team = snap.documents.firstOrNull()?.toObject(
                StudyTeamDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalStateException("No team found with code $cleanCode."))
            joinTeam(team, profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "teams")
            Result.failure(e)
        }
    }

    suspend fun leaveTeam(
        team: StudyTeamDoc,
        profile: UserProfileDoc
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val teamPath = "teams/${team.id}"
        return try {
            val teamRef = db.collection("teams").document(team.id)
            val batch = db.batch()
            if (team.memberCount <= 1L && team.ownerId == uid) {
                batch.delete(teamRef.collection("members").document(uid))
                batch.delete(teamRef)
            } else {
                batch.update(
                    teamRef,
                    mapOf(
                        "memberCount" to FieldValue.increment(-1L),
                        "totalTeamXp" to FieldValue.increment(-profile.totalXp.coerceAtLeast(0L)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.delete(teamRef.collection("members").document(uid))
            }
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "teamId" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("leaderboard").document(uid),
                mapOf(
                    "teamId" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, teamPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePersonality(
        bio: String,
        avatarPresetId: String,
        youtubeUrl: String,
        instagramHandle: String,
        websiteUrl: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Oturum açılmamış."))
        val path = "users/$uid"
        val cleanBio = bio.trim().take(160)
        val cleanAvatar = avatarPresetId.trim().ifBlank { ProfileAvatarPreset.HOPPY_CLASSIC.id }.take(40)
        val cleanYoutube = SocialLinkHelper.normalizeYoutubeUrl(youtubeUrl).take(160)
        val cleanInsta = instagramHandle.trim().take(80)
        val cleanWeb = SocialLinkHelper.normalizeWebsiteUrl(websiteUrl).take(160)
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "bio" to cleanBio,
                    "avatarPresetId" to cleanAvatar,
                    "youtubeUrl" to cleanYoutube,
                    "instagramHandle" to cleanInsta,
                    "websiteUrl" to cleanWeb,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val lbSnap = db.collection("leaderboard").document(uid).get().await()
            if (lbSnap.exists()) {
                batch.update(
                    db.collection("leaderboard").document(uid),
                    mapOf(
                        "avatarPresetId" to cleanAvatar,
                        "youtubeUrl" to cleanYoutube,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeForumPosts(limitCount: Long = 80L): Flow<List<ForumPostDoc>> = flow {
        val uid = requireUserId()
        val path = "forumPosts"
        emitAll(
            db.collection(path)
                .whereIn("category", listOf("SUGGESTION", "BUG", "GENERAL"))
                .limit(limitCount)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ForumPostDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createForumPost(
        authorNickname: String,
        authorAvatarId: String,
        authorYoutubeUrl: String,
        category: ForumCategory,
        title: String,
        body: String,
        deviceInfo: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Gönderi paylaşmak için Google ile giriş yapmalısın."))
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.length !in 3..90) {
            return Result.failure(IllegalArgumentException("Başlık 3 ile 90 karakter arasında olmalıdır."))
        }
        if (cleanBody.length !in 5..600) {
            return Result.failure(IllegalArgumentException("Açıklama 5 ile 600 karakter arasında olmalıdır."))
        }

        val ref = db.collection("forumPosts").document()
        val postId = ref.id
        val cleanNick = authorNickname.trim().ifBlank { "LingoHopper" }.take(30).let {
            if (it.length < 2) "${it}_1" else it
        }
        val cleanAvatar = authorAvatarId.trim().ifBlank { ProfileAvatarPreset.HOPPY_CLASSIC.id }.take(40)
        val cleanYoutube = SocialLinkHelper.normalizeYoutubeUrl(authorYoutubeUrl).take(160)
        val cleanDevice = deviceInfo.trim().take(80)

        return try {
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "authorNickname" to cleanNick,
                "authorAvatarId" to cleanAvatar,
                "category" to category.name,
                "title" to cleanTitle,
                "body" to cleanBody,
                "status" to ForumPostStatus.OPEN.name,
                "upvoteCount" to 0L,
                "upvotedBy" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanYoutube.isNotBlank()) {
                payload["authorYoutubeUrl"] = cleanYoutube
            }
            if (cleanDevice.isNotBlank()) {
                payload["deviceInfo"] = cleanDevice
            }
            ref.set(payload).await()
            Result.success(postId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "forumPosts/$postId")
            Result.failure(e)
        }
    }

    suspend fun toggleForumUpvote(postId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Oy vermek için giriş yapmalısın."))
        val path = "forumPosts/$postId"
        return try {
            val docRef = db.collection("forumPosts").document(postId)
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val currentList = (snap.get("upvotedBy") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.toMutableList() ?: mutableListOf()
                if (uid in currentList) {
                    currentList.removeAll { it == uid }
                } else {
                    currentList.add(uid)
                }
                tx.update(
                    docRef,
                    mapOf(
                        "upvotedBy" to currentList,
                        "upvoteCount" to currentList.size.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteForumPost(postId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Oturum açılmamış."))
        val path = "forumPosts/$postId"
        return try {
            val docRef = db.collection("forumPosts").document(postId)
            val snap = docRef.get().await()
            if (snap.exists() && snap.getString("userId") == uid) {
                docRef.delete().await()
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Yalnızca kendi gönderini silebilirsin."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    /**
     * Permanently deletes the signed-in user's owned cloud records (profile, leaderboard,
     * team membership, and authored forum posts) in compliance with Google Play account deletion policy.
     */
    suspend fun deleteUserAccountData(teamId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Oturum açılmamış."))
        return try {
            // 1. Delete user's authored forum posts (owner-only rule allows delete)
            runCatching {
                val posts = db.collection("forumPosts")
                    .whereEqualTo("userId", uid)
                    .get()
                    .await()
                for (doc in posts.documents) {
                    doc.reference.delete().await()
                }
            }

            // 2. Clean up team membership / owned team cleanly
            val cleanTeamId = teamId.trim()
            if (cleanTeamId.isNotEmpty()) {
                runCatching {
                    val teamRef = db.collection("teams").document(cleanTeamId)
                    val teamSnap = teamRef.get().await()
                    val memberRef = teamRef.collection("members").document(uid)
                    if (teamSnap.exists()) {
                        val ownerId = teamSnap.getString("ownerId")
                        val memberCount = teamSnap.getLong("memberCount") ?: 1L
                        if (ownerId == uid && memberCount <= 1L) {
                            memberRef.delete().await()
                            teamRef.delete().await()
                        } else {
                            db.runTransaction { tx ->
                                val fresh = tx.get(teamRef)
                                val count = fresh.getLong("memberCount") ?: 1L
                                val memberXp = tx.get(memberRef).getLong("totalXp") ?: 0L
                                val teamXp = fresh.getLong("totalTeamXp") ?: 0L
                                tx.delete(memberRef)
                                if (count > 1L) {
                                    tx.update(
                                        teamRef,
                                        mapOf(
                                            "memberCount" to (count - 1L),
                                            "totalTeamXp" to (teamXp - memberXp).coerceAtLeast(0L),
                                            "updatedAt" to FieldValue.serverTimestamp()
                                        )
                                    )
                                }
                            }.await()
                        }
                    } else {
                        memberRef.delete().await()
                    }
                }
            }

            // 3. Delete public leaderboard entry and private user profile
            runCatching { db.collection("leaderboard").document(uid).delete().await() }
            runCatching { db.collection("users").document(uid).delete().await() }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }

    private fun hashSaltedPasscode(uid: String, rawPassword: String): String {
        val saltBytes = ByteArray(8)
        SecureRandom().nextBytes(saltBytes)
        val saltHex = saltBytes.joinToString("") { "%02x".format(it) }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$saltHex:$uid:$rawPassword".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return "$saltHex:$digest"
    }

    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rnd = SecureRandom()
        return buildString {
            repeat(6) {
                append(chars[rnd.nextInt(chars.length)])
            }
        }
    }

    companion object {
        const val PRIVATE_LESSONS_PRICE_TRY = 15L
        const val PLUS_PRICE_TRY = 59L
        const val PRO_PRICE_TRY = 119L
    }
}
