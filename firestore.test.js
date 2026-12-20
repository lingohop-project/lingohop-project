const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const CAROL_UID = "carol_789";
const DAVE_UID = "dave_012";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function buildUserProfilePayload(uid, nickname, now) {
  return {
    userId: uid,
    email: `${nickname.toLowerCase()}@example.com`,
    firstName: nickname,
    surname: "Learner",
    nickname,
    phoneNumber: "+15550199",
    passcodeHash: "a1b2c3d4",
    planTier: "FREE",
    totalXp: 0,
    goldCoins: 0,
    dailyStreak: 1,
    energy: 5,
    completedLessonIds: [],
    teamId: "",
    onboardingDone: true,
    tutorialDone: true,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users cannot read or write users, leaderboard, or teams", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("leaderboard").where("totalXp", ">=", 0).get());
  await assertFails(unauth.collection("teams").where("publicVisible", "==", true).get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set(buildUserProfilePayload(ALICE_UID, "Alice", now))
  );
});

test("User profile PII isolation: owner can create/read/update, other users denied", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildUserProfilePayload(ALICE_UID, "Alice", now))
  );

  // Bob cannot read or overwrite Alice's private profile (PII)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ nickname: "Hacked", updatedAt: now }));

  // Alice can update allowed fields while preserving createdAt (including Google Play token)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 45,
      goldCoins: 30,
      planTier: "PRO",
      privateLessonsActive: true,
      subscriptionPriceTry: 119,
      playPurchaseToken: "play_tok_abc123",
      playOrderId: "GPA.1234-5678-9012",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation or ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Public non-PII leaderboard allows owner writes and signed-in list queries", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      nickname: "Alice",
      planTier: "FREE",
      totalXp: 120,
      dailyStreak: 3,
      teamId: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("leaderboard").where("totalXp", ">=", 0).orderBy("totalXp", "desc").limit(50).get()
  );

  // Bob cannot spoof Alice's leaderboard score
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      totalXp: 9999,
      updatedAt: now,
    })
  );
});

test("Free team enforces 3-member cap while Pro team allows 4+ unlimited members", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext(CAROL_UID).firestore();
  const daveDb = testEnv.authenticatedContext(DAVE_UID).firestore();

  // 1. Alice creates a FREE team via atomic batch
  const freeBatch = aliceDb.batch();
  const freeTeamRef = aliceDb.collection("teams").doc("team_free_1");
  freeBatch.set(freeTeamRef, {
    name: "Blue Jays",
    inviteCode: "BLUE01",
    ownerId: ALICE_UID,
    planTier: "FREE",
    memberCount: 1,
    totalTeamXp: 50,
    publicVisible: true,
    createdAt: now,
    updatedAt: now,
  });
  freeBatch.set(freeTeamRef.collection("members").doc(ALICE_UID), {
    teamId: "team_free_1",
    userId: ALICE_UID,
    nickname: "Alice",
    planTier: "FREE",
    totalXp: 50,
    role: "OWNER",
    joinedAt: now,
    updatedAt: now,
  });
  await assertSucceeds(freeBatch.commit());

  // 2. Bob joins (memberCount -> 2)
  const bobJoin = bobDb.batch();
  bobJoin.update(bobDb.collection("teams").doc("team_free_1"), {
    memberCount: 2,
    totalTeamXp: 80,
    updatedAt: now,
  });
  bobJoin.set(bobDb.collection("teams").doc("team_free_1").collection("members").doc(BOB_UID), {
    teamId: "team_free_1",
    userId: BOB_UID,
    nickname: "Bob",
    planTier: "FREE",
    totalXp: 30,
    role: "MEMBER",
    joinedAt: now,
    updatedAt: now,
  });
  await assertSucceeds(bobJoin.commit());

  // 3. Carol joins (memberCount -> 3, max for FREE)
  const carolJoin = carolDb.batch();
  carolJoin.update(carolDb.collection("teams").doc("team_free_1"), {
    memberCount: 3,
    totalTeamXp: 100,
    updatedAt: now,
  });
  carolJoin.set(carolDb.collection("teams").doc("team_free_1").collection("members").doc(CAROL_UID), {
    teamId: "team_free_1",
    userId: CAROL_UID,
    nickname: "Carol",
    planTier: "FREE",
    totalXp: 20,
    role: "MEMBER",
    joinedAt: now,
    updatedAt: now,
  });
  await assertSucceeds(carolJoin.commit());

  // 4. Dave tries to join FREE team as 4th member -> MUST BE REJECTED by rules!
  const daveJoinFail = daveDb.batch();
  daveJoinFail.update(daveDb.collection("teams").doc("team_free_1"), {
    memberCount: 4,
    totalTeamXp: 110,
    updatedAt: now,
  });
  daveJoinFail.set(daveDb.collection("teams").doc("team_free_1").collection("members").doc(DAVE_UID), {
    teamId: "team_free_1",
    userId: DAVE_UID,
    nickname: "Dave",
    planTier: "FREE",
    totalXp: 10,
    role: "MEMBER",
    joinedAt: now,
    updatedAt: now,
  });
  await assertFails(daveJoinFail.commit());

  // 5. Alice upgrades the team to PRO, then Dave joins successfully as 4th member!
  await assertSucceeds(
    aliceDb.collection("teams").doc("team_free_1").update({
      planTier: "PRO",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const daveJoinPro = daveDb.batch();
  daveJoinPro.update(daveDb.collection("teams").doc("team_free_1"), {
    memberCount: 4,
    totalTeamXp: 110,
    updatedAt: new Date(Date.now() - 400),
  });
  daveJoinPro.set(daveDb.collection("teams").doc("team_free_1").collection("members").doc(DAVE_UID), {
    teamId: "team_free_1",
    userId: DAVE_UID,
    nickname: "Dave",
    planTier: "FREE",
    totalXp: 10,
    role: "MEMBER",
    joinedAt: new Date(Date.now() - 400),
    updatedAt: new Date(Date.now() - 400),
  });
  await assertSucceeds(daveJoinPro.commit());

  // Query alignment tests
  await assertSucceeds(
    aliceDb.collection("teams").where("publicVisible", "==", true).get()
  );
  await assertSucceeds(
    aliceDb.collection("teams").doc("team_free_1").collection("members").where("teamId", "==", "team_free_1").get()
  );

  // Team member earns Club Game points for their club on the leaderboard
  await assertSucceeds(
    bobDb.collection("teams").doc("team_free_1").update({
      totalTeamXp: 155,
      clubGamesPlayed: 1,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    bobDb.collection("teams").doc("team_free_1").collection("members").doc(BOB_UID).update({
      totalXp: 75,
      clubPointsContributed: 45,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Non-member cannot inject fake points into a club
  const intruderDb = testEnv.authenticatedContext("intruder_999").firestore();
  await assertFails(
    intruderDb.collection("teams").doc("team_free_1").update({
      totalTeamXp: 99999,
      clubGamesPlayed: 50,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("User can save profile personality (avatar, bio, YouTube/social links) and sync public leaderboard avatar", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildUserProfilePayload(ALICE_UID, "Alice", now))
  );
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      nickname: "Alice",
      planTier: "FREE",
      totalXp: 100,
      dailyStreak: 2,
      teamId: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "İngilizce öğrenip YouTube kanalımda paylaşıyorum!",
      avatarPresetId: "hoppy_crown",
      youtubeUrl: "https://youtube.com/@AliceLearns",
      instagramHandle: "@alice.lingo",
      websiteUrl: "https://alice.dev",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      avatarPresetId: "hoppy_crown",
      youtubeUrl: "https://youtube.com/@AliceLearns",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Oversized bio (> 160 chars) must fail validation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "x".repeat(161),
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Community forum enforces signed-in reads, author ownership, and atomic single-user upvotes", async () => {
  const now = new Date(Date.now() - 3000);
  const unauth = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const postRefAlice = aliceDb.collection("forumPosts").doc("post_1");
  await assertSucceeds(
    postRefAlice.set({
      userId: ALICE_UID,
      authorNickname: "Alice",
      authorAvatarId: "hoppy_crown",
      authorYoutubeUrl: "https://youtube.com/@AliceLearns",
      category: "SUGGESTION",
      title: "Karanlık mod seçeneği eklensin",
      body: "Gece çalışırken göz yormayan tam koyu tema harika olur.",
      deviceInfo: "Pixel 8 • Android 15",
      status: "OPEN",
      upvoteCount: 0,
      upvotedBy: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Unauthenticated reads/writes blocked
  await assertFails(unauth.collection("forumPosts").where("category", "in", ["SUGGESTION", "BUG", "GENERAL"]).get());
  await assertFails(
    unauth.collection("forumPosts").doc("post_unauth").set({
      userId: "anon",
      authorNickname: "Anon",
      authorAvatarId: "hoppy_classic",
      category: "BUG",
      title: "Test bug",
      body: "Test body content",
      status: "OPEN",
      upvoteCount: 0,
      upvotedBy: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Signed-in Bob can list posts & upvote atomically
  await assertSucceeds(
    bobDb.collection("forumPosts").where("category", "in", ["SUGGESTION", "BUG", "GENERAL"]).get()
  );
  await assertSucceeds(
    bobDb.collection("forumPosts").doc("post_1").update({
      upvotedBy: [BOB_UID],
      upvoteCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot spoof Alice's upvote or inflate count without array match
  await assertFails(
    bobDb.collection("forumPosts").doc("post_1").update({
      upvotedBy: [BOB_UID, "fake_uid"],
      upvoteCount: 2,
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertFails(
    bobDb.collection("forumPosts").doc("post_1").update({
      upvotedBy: [BOB_UID],
      upvoteCount: 99,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Bob cannot edit or delete Alice's post
  await assertFails(
    bobDb.collection("forumPosts").doc("post_1").update({
      title: "Hijacked title",
      updatedAt: new Date(Date.now() - 700),
    })
  );
  await assertFails(bobDb.collection("forumPosts").doc("post_1").delete());

  // Bob can remove his own upvote, and Alice can delete her own post
  await assertSucceeds(
    bobDb.collection("forumPosts").doc("post_1").update({
      upvotedBy: [],
      upvoteCount: 0,
      updatedAt: new Date(Date.now() - 600),
    })
  );
  await assertSucceeds(postRefAlice.delete());
});


