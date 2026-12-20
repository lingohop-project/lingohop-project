package com.example

import com.example.ai.GeminiAudioParser
import com.example.ai.PlacementQuickTestBank
import com.example.audio.SpeechLanguageProcessor
import com.example.data.AppVersionCatalog
import com.example.data.CourseRegistry
import com.example.data.EnglishPlacementLevel
import com.example.data.FillInBlankExercise
import com.example.data.HeartSystemLogic
import com.example.data.ListeningExercise
import com.example.data.ListeningMode
import com.example.data.MultipleChoiceExercise
import com.example.data.PlanTier
import com.example.data.SecretCodeEntry
import com.example.data.StoreCoinItemId
import com.example.data.StoreSubscriptionSku
import com.example.data.StudyTeamDoc
import com.example.data.TapMatchExercise
import com.example.data.UserProgress
import com.example.data.WordBankExercise
import com.example.ui.components.HoppyEmotion
import com.example.ui.components.hoppyEmotionFromMood
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun allCourses_haveAtLeast1200LevelsAndAtLeast12SectionsPerLevel() {
        val coreLanguages = setOf("en", "tr", "es", "fr", "de", "ar", "ja")
        val metas = CourseRegistry.allLanguageMetas
        assertEquals("Expected 7 core + 40 new languages = 47 total", 47, metas.size)
        assertTrue(coreLanguages.all { code -> metas.any { it.languageCode == code } })
        assertEquals("Duplicate language codes in catalog", metas.size, metas.map { it.languageCode }.toSet().size)

        val coreUnitIds = mutableSetOf<String>()
        val coreLessonIds = mutableSetOf<String>()

        metas.forEach { meta ->
            val course = CourseRegistry.buildCourseForInspection(meta.languageCode)
            val totalLessons = course.units.sumOf { it.lessons.size }
            assertTrue(
                "Course ${course.languageCode} only has $totalLessons lessons (< 1200)",
                totalLessons >= 1200
            )
            assertEquals(
                "Meta stage count mismatch for ${course.languageCode}",
                totalLessons,
                meta.estimatedStages
            )

            val seenExercises = mutableSetOf<String>()
            val validateDetails = meta.languageCode in coreLanguages || meta.languageCode in setOf("it", "ko", "hi", "sw", "ht")
            course.units.forEach { unit ->
                if (meta.languageCode in coreLanguages) {
                    assertTrue("Duplicate unit id ${unit.id}", coreUnitIds.add(unit.id))
                }
                assertTrue("${unit.id} missing flashcards", unit.flashcards.isNotEmpty())
                assertTrue("${unit.id} has no lessons", unit.lessons.isNotEmpty())

                unit.lessons.forEach { lesson ->
                    if (meta.languageCode in coreLanguages) {
                        assertTrue("Duplicate lesson id ${lesson.id}", coreLessonIds.add(lesson.id))
                    }
                    assertTrue(
                        "Lesson ${lesson.id} in ${course.languageCode} has only ${lesson.exercises.size} sections (< 12)",
                        lesson.exercises.size >= 12
                    )

                    if (validateDetails) {
                        lesson.exercises.forEach { ex ->
                            assertTrue("Duplicate exercise id ${ex.id}", seenExercises.add(ex.id))
                            when (ex) {
                                is MultipleChoiceExercise -> {
                                    assertTrue("${ex.id} bad correctIndex", ex.correctIndex in ex.options.indices)
                                }
                                is WordBankExercise -> {
                                    val bankCounts = ex.wordBank.groupingBy { it }.eachCount()
                                    val seqCounts = ex.correctSequence.groupingBy { it }.eachCount()
                                    seqCounts.forEach { (word, needed) ->
                                        assertTrue(
                                            "${ex.id} missing enough '$word' in wordBank",
                                            (bankCounts[word] ?: 0) >= needed
                                        )
                                    }
                                }
                                is FillInBlankExercise -> {
                                    assertTrue("${ex.id} empty acceptedAnswers", ex.acceptedAnswers.isNotEmpty())
                                }
                                is ListeningExercise -> {
                                    assertTrue("${ex.id} blank audioText", ex.audioText.isNotBlank())
                                    if (ex.mode == ListeningMode.CHOICE) {
                                        assertTrue("${ex.id} correctAnswer missing in options", ex.correctAnswer in ex.options)
                                    }
                                }
                                is TapMatchExercise -> {
                                    assertTrue("${ex.id} < 3 pairs", ex.pairs.size >= 3)
                                    assertEquals("${ex.id} duplicate pair ids", ex.pairs.size, ex.pairs.map { it.id }.toSet().size)
                                    assertTrue(ex.pairs.all { it.promptWord.isNotBlank() && it.matchMeaning.isNotBlank() })
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun englishCourseStructure_coversA1ThroughC2WithAllExerciseTypes() {
        val course = CourseRegistry.getCourse("en")
        assertEquals("en", course.languageCode)
        assertEquals(130, course.units.size)
        assertEquals(1258, course.units.sumOf { it.lessons.size })

        val allExercises = course.units.flatMap { it.lessons }.flatMap { it.exercises }
        assertTrue(allExercises.any { it is MultipleChoiceExercise })
        assertTrue(allExercises.any { it is WordBankExercise })
        assertTrue(allExercises.any { it is FillInBlankExercise })
        assertTrue(allExercises.any { it is ListeningExercise })
        assertTrue(allExercises.any { it is TapMatchExercise })
    }

    @Test
    fun placementLevels_unlockPriorUnitsCleanly() {
        val course = CourseRegistry.getCourse("en")
        assertTrue(EnglishPlacementLevel.preCompletedLessonIds(course, EnglishPlacementLevel.STARTER).isEmpty())
        assertTrue(EnglishPlacementLevel.preCompletedLessonIds(course, EnglishPlacementLevel.A1).isEmpty())
        assertEquals(33, EnglishPlacementLevel.preCompletedLessonIds(course, EnglishPlacementLevel.A2).size)
        assertEquals(66, EnglishPlacementLevel.preCompletedLessonIds(course, EnglishPlacementLevel.B1).size)
        assertEquals(99, EnglishPlacementLevel.preCompletedLessonIds(course, EnglishPlacementLevel.B2).size)
        assertEquals(132, EnglishPlacementLevel.preCompletedLessonIds(course, EnglishPlacementLevel.C1).size)
        assertEquals(155, EnglishPlacementLevel.preCompletedLessonIds(course, EnglishPlacementLevel.C2).size)
    }

    @Test
    fun heartSystemLogic_twoMistakesDeductOneHeartAndResetsDaily() {
        val (h1, m1, lost1) = HeartSystemLogic.applyWrongAttempt(currentHearts = 5, currentMissProgress = 0)
        assertEquals(5, h1)
        assertEquals(1, m1)
        assertFalse(lost1)

        val (h2, m2, lost2) = HeartSystemLogic.applyWrongAttempt(h1, m1)
        assertEquals(4, h2)
        assertEquals(0, m2)
        assertTrue(lost2)

        val (h0, m0, lost0) = HeartSystemLogic.applyWrongAttempt(currentHearts = 0, currentMissProgress = 0)
        assertEquals(0, h0)
        assertEquals(0, m0)
        assertFalse(lost0)

        val sameDay = HeartSystemLogic.resolveForToday(
            storedHearts = 2,
            storedMissProgress = 1,
            storedResetEpochDay = 100L,
            todayEpochDay = 100L
        )
        assertEquals(2, sameDay.hearts)
        assertEquals(1, sameDay.missProgress)

        val nextDay = HeartSystemLogic.resolveForToday(
            storedHearts = 1,
            storedMissProgress = 1,
            storedResetEpochDay = 100L,
            todayEpochDay = 101L
        )
        assertEquals(UserProgress.MAX_HEARTS, nextDay.hearts)
        assertEquals(0, nextDay.missProgress)
    }

    @Test
    fun storeCatalog_pricesAndPrivateLessonsMatchInflationAndSpec() {
        assertEquals(15L, StoreSubscriptionSku.PRIVATE_LESSONS.monthlyPriceTry)
        assertEquals("lingohop_private_lessons_monthly", StoreSubscriptionSku.PRIVATE_LESSONS.skuId)
        assertTrue(StoreSubscriptionSku.PLUS_GAMEPASS.monthlyPriceTry > 20L)
        assertEquals(59L, StoreSubscriptionSku.PLUS_GAMEPASS.monthlyPriceTry)
        assertEquals(119L, StoreSubscriptionSku.PRO_GAMEPASS.monthlyPriceTry)
        assertTrue(
            StoreSubscriptionSku.PRO_GAMEPASS.monthlyPriceTry >
                StoreSubscriptionSku.PLUS_GAMEPASS.monthlyPriceTry
        )
        assertTrue(StoreCoinItemId.entries.all { it.coinCost > 0 })
    }

    @Test
    fun studyTeam_tierCapacitiesEnforceFreePlusAndProLimits() {
        val freeTeam = StudyTeamDoc(id = "t1", memberCount = 3, planTier = PlanTier.FREE.name)
        assertTrue(freeTeam.isFullForTier)

        val plusTeamOpen = StudyTeamDoc(id = "t2", memberCount = 9, planTier = PlanTier.PLUS.name)
        assertFalse(plusTeamOpen.isFullForTier)
        val plusTeamFull = StudyTeamDoc(id = "t3", memberCount = 10, planTier = PlanTier.PLUS.name)
        assertTrue(plusTeamFull.isFullForTier)

        val proTeam = StudyTeamDoc(id = "t4", memberCount = 500, planTier = PlanTier.PRO.name)
        assertFalse(proTeam.isFullForTier)

        val freeProfile = com.example.data.UserProfileDoc(planTier = PlanTier.FREE.name, privateLessonsActive = false)
        assertFalse(freeProfile.hasPrivateLessonsAccess)
        val privatePassProfile = com.example.data.UserProfileDoc(planTier = PlanTier.FREE.name, privateLessonsActive = true)
        assertTrue(privatePassProfile.hasPrivateLessonsAccess)
        val proProfile = com.example.data.UserProfileDoc(planTier = PlanTier.PRO.name, privateLessonsActive = false)
        assertTrue(proProfile.hasPrivateLessonsAccess)
    }

    @Test
    fun turkishStrings_renameMascotHotbarToOzelDers() {
        val trStrings = com.example.data.AppStringsProvider.get("tr")
        assertEquals("Özel Ders", trStrings.navMascot)
        assertEquals("Forum", trStrings.navForum)
        assertTrue(trStrings.playClubGamesButton.contains("26"))
    }

    @Test
    fun profilePersonalityAndForumModels_normalizeLinksAndTrackUpvotes() {
        assertEquals(
            "https://www.youtube.com/@LingoCreator",
            com.example.data.SocialLinkHelper.normalizeYoutubeUrl("@LingoCreator")
        )
        assertEquals(
            "https://www.youtube.com/@Mustafa",
            com.example.data.SocialLinkHelper.normalizeYoutubeUrl("Mustafa")
        )
        assertEquals(
            "https://www.instagram.com/lingo.tr",
            com.example.data.SocialLinkHelper.normalizeInstagramUrl("@lingo.tr")
        )
        assertEquals(
            "https://lingohop.app",
            com.example.data.SocialLinkHelper.normalizeWebsiteUrl("lingohop.app")
        )

        assertEquals(8, com.example.data.ProfileAvatarPreset.entries.size)
        assertEquals(
            com.example.data.ProfileAvatarPreset.HOPPY_CROWN,
            com.example.data.ProfileAvatarPreset.fromId("hoppy_crown")
        )

        val post = com.example.data.ForumPostDoc(
            id = "p1",
            userId = "u1",
            category = "BUG",
            status = "PLANNED",
            upvoteCount = 2L,
            upvotedBy = listOf("u2", "u3")
        )
        assertEquals(com.example.data.ForumCategory.BUG, post.categoryEnum)
        assertEquals(com.example.data.ForumPostStatus.PLANNED, post.statusEnum)
        assertTrue(post.hasUserUpvoted("u2"))
        assertFalse(post.hasUserUpvoted("u99"))
    }

    @Test
    fun secretCodeRegistry_normalizesCodesAndRejectsInvalidInput() {
        val hoppy = SecretCodeEntry.findByRawInput(" hoppy-2026 ")
        assertNotNull(hoppy)
        assertEquals(SecretCodeEntry.HOPPY2026, hoppy)
        assertEquals(250, hoppy?.coinsReward)
        assertEquals(100, hoppy?.xpReward)
        assertTrue(hoppy?.refillHearts == true)

        assertEquals(SecretCodeEntry.GOLD500, SecretCodeEntry.findByRawInput("gold500"))
        assertEquals(SecretCodeEntry.KALPFULL, SecretCodeEntry.findByRawInput("kalp full"))
        assertEquals("crown", SecretCodeEntry.findByRawInput("HOPPYCROWN")?.unlockAccessoryKey)
        assertEquals(3, SecretCodeEntry.findByRawInput("lingopro")?.xpBoostChargesReward)

        val ttAirlinesDebug = SecretCodeEntry.findByRawInput("TT_AIRLINES", allowDebugCodes = true)
        assertNotNull(ttAirlinesDebug)
        assertEquals(SecretCodeEntry.TT_AIRLINES, ttAirlinesDebug)
        assertEquals(SecretCodeEntry.TT_AIRLINES, SecretCodeEntry.findByRawInput("tt airlines", allowDebugCodes = true))
        assertEquals(SecretCodeEntry.TT_AIRLINES, SecretCodeEntry.findByRawInput("TTAIRLINES", allowDebugCodes = true))
        assertTrue(ttAirlinesDebug?.isDebugOnly == true)
        assertTrue(ttAirlinesDebug?.unlockAllGamepasses == true)
        assertTrue(ttAirlinesDebug?.refillHearts == true)
        assertEquals(800, ttAirlinesDebug?.coinsReward)

        // Release builds (allowDebugCodes = false) MUST block free gamepass unlock codes
        assertNull(SecretCodeEntry.findByRawInput("TT_AIRLINES", allowDebugCodes = false))
        assertNull(SecretCodeEntry.findByRawInput("tt airlines", allowDebugCodes = false))

        assertNull(SecretCodeEntry.findByRawInput(""))
        assertNull(SecretCodeEntry.findByRawInput("UNKNOWN999"))
    }

    @Test
    fun placementQuickTestBank_coversA1ToC2WithValidOptionsAndUnknownChoice() {
        val questions = PlacementQuickTestBank.questions
        assertEquals(6, questions.size)
        assertEquals(listOf("A1", "A2", "B1", "B2", "C1", "C2"), questions.map { it.targetCefr })

        questions.forEach { q ->
            assertTrue("${q.id} should have at least 5 choices", q.options.size >= 5)
            assertTrue("${q.id} bad correctIndex", q.correctIndex in 0 until q.unknownOptionIndex)
            assertTrue(q.options[q.unknownOptionIndex].contains("Bilmiyorum"))
        }
    }

    @Test
    fun speechLanguageProcessor_cleansArtifactsAndSplitsBilingualClauses() {
        val raw = "**Harika!** 🎉🔥 Şimdi şunu söyle: \"I would like a coffee, please.\" ve sonra \"Thank you very much!\" #ders https://lingohop.app"
        val cleaned = SpeechLanguageProcessor.cleanForSpeech(raw)
        assertFalse(cleaned.contains("**"))
        assertFalse(cleaned.contains("#"))
        assertFalse(cleaned.contains("https://"))
        assertFalse(cleaned.contains("🎉"))
        assertFalse(cleaned.contains("🔥"))
        assertTrue(cleaned.contains("\"I would like a coffee, please.\""))
        assertTrue(cleaned.contains("\"Thank you very much!\""))

        val segments = SpeechLanguageProcessor.splitBilingualSegments(raw, targetLanguageCode = "en")
        assertTrue(segments.size >= 2)
        assertEquals("tr", segments.first().languageCode)
        assertTrue(segments.any { it.languageCode == "en" && it.text.contains("coffee", ignoreCase = true) })
        assertTrue(segments.any { it.languageCode == "en" && it.text.contains("Thank you", ignoreCase = true) })

        val trOnly = SpeechLanguageProcessor.splitBilingualSegments("Bugün pratik yapıyoruz. Süper gidiyorsun!", targetLanguageCode = "tr")
        assertEquals(1, trOnly.size)
        assertEquals("tr", trOnly.first().languageCode)

        assertTrue(SpeechLanguageProcessor.splitBilingualSegments("   🎉✨***   ", targetLanguageCode = "en").isEmpty())
    }

    @Test
    fun hoppyEmotionMapping_prioritizesLiveCallStatesOverIdleMood() {
        assertEquals(
            HoppyEmotion.SPEAKING,
            hoppyEmotionFromMood(mood = "happy", isSpeaking = true, isListening = true, isThinking = true)
        )
        assertEquals(
            HoppyEmotion.LISTENING,
            hoppyEmotionFromMood(mood = "happy", isSpeaking = false, isListening = true, isThinking = true)
        )
        assertEquals(
            HoppyEmotion.THINKING,
            hoppyEmotionFromMood(mood = "happy", isSpeaking = false, isListening = false, isThinking = true)
        )
        assertEquals(HoppyEmotion.LOVE, hoppyEmotionFromMood(mood = "love"))
        assertEquals(HoppyEmotion.EXCITED, hoppyEmotionFromMood(mood = "excited"))
        assertEquals(HoppyEmotion.SMART, hoppyEmotionFromMood(mood = "smart"))
        assertEquals(HoppyEmotion.HAPPY, hoppyEmotionFromMood(mood = "happy"))
    }

    @Test
    fun geminiAudioParser_handlesPcmWavAndEncodedPayloadsSafely() {
        assertNull(GeminiAudioParser.parse(ByteArray(0), "audio/L16;rate=24000"))

        val pcmParsed = GeminiAudioParser.parse(ByteArray(128) { 1 }, "audio/L16;codec=pcm;rate=24000")
        assertNotNull(pcmParsed)
        assertTrue(pcmParsed!!.isPcm)
        assertEquals(24_000, pcmParsed.sampleRateHz)
        assertEquals(128, pcmParsed.bytes.size)

        val mp3Parsed = GeminiAudioParser.parse(ByteArray(64) { 2 }, "audio/mpeg")
        assertNotNull(mp3Parsed)
        assertFalse(mp3Parsed!!.isPcm)

        // Minimal RIFF/WAVE header (44 bytes) + 8 bytes of PCM payload
        val wav = ByteArray(52)
        "RIFF".toByteArray(Charsets.US_ASCII).copyInto(wav, 0)
        "WAVE".toByteArray(Charsets.US_ASCII).copyInto(wav, 8)
        "fmt ".toByteArray(Charsets.US_ASCII).copyInto(wav, 12)
        wav[16] = 16 // chunkSize = 16
        wav[22] = 1  // mono
        // sampleRate = 24000 (0x00005DC0) little-endian
        wav[24] = 0xC0.toByte()
        wav[25] = 0x5D.toByte()
        "data".toByteArray(Charsets.US_ASCII).copyInto(wav, 36)
        wav[40] = 8 // data size = 8
        val wavParsed = GeminiAudioParser.parse(wav, "audio/wav")
        assertNotNull(wavParsed)
        assertTrue(wavParsed!!.isPcm)
        assertEquals(24_000, wavParsed.sampleRateHz)
        assertEquals(1, wavParsed.channelCount)
        assertEquals(8, wavParsed.bytes.size)
    }

    @Test
    fun appVersionCatalog_exposesReleasesAndSchemaCompatibilityChecks() {
        assertTrue(AppVersionCatalog.releases.isNotEmpty())
        assertTrue(AppVersionCatalog.releases.all { it.highlightsTr.isNotEmpty() && it.highlightsEn.isNotEmpty() })
        assertTrue(AppVersionCatalog.isCompatibleSchema(savedVersion = 0, currentSchemaVersion = 2))
        assertTrue(AppVersionCatalog.isCompatibleSchema(savedVersion = 2, currentSchemaVersion = 2))
        assertFalse(AppVersionCatalog.isCompatibleSchema(savedVersion = -1, currentSchemaVersion = 2))
        assertFalse(AppVersionCatalog.isCompatibleSchema(savedVersion = 99, currentSchemaVersion = 2))
    }
}

