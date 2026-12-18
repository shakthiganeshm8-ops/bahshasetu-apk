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

function aliceProfilePayload(ts) {
  return {
    userId: ALICE_UID,
    displayName: "Ananya",
    email: "ananya@example.com",
    selectedLanguageId: "hindi",
    selectedDialectId: "hindi_standard",
    totalXp: 0,
    weeklyXp: 0,
    dailyXp: 0,
    dailyGoalXp: 50,
    currentStreak: 0,
    longestStreak: 0,
    lastActiveDay: "",
    league: "Bronze",
    avatarIndex: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function aliceLeaderboardPayload(ts) {
  return {
    userId: ALICE_UID,
    displayName: "Ananya",
    visibility: "PUBLIC",
    totalXp: 120,
    weeklyXp: 120,
    currentStreak: 2,
    league: "Bronze",
    activeLanguageName: "Hindi",
    avatarIndex: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(aliceProfilePayload(ts)));
  await assertFails(unauthDb.collection("leaderboard").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("leaderboard").doc(ALICE_UID).set(aliceLeaderboardPayload(ts)));
});

test("User profile: owner create, partial update, cross-user denial, and ghost field denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(aliceProfilePayload(created))
  );

  // Partial update on mutable fields succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 80,
      weeklyXp: 80,
      dailyXp: 80,
      currentStreak: 1,
      longestStreak: 1,
      lastActiveDay: "2026-12-17",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyXp: 90,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      totalXp: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User subcollections: lesson_progress and saved_phrases ownership and validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").doc("hi_greet_1").set({
      lessonId: "hi_greet_1",
      languageId: "hindi",
      dialectId: "hindi_standard",
      stars: 3,
      bestScore: 100,
      xpEarned: 35,
      completedCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_phrases").doc("phrase_1").set({
      sourceText: "How are you?",
      sourceLanguage: "English",
      targetLanguage: "Tamil",
      dialect: "Madurai Tamil",
      translatedText: "எப்படி இருக்கீங்க?",
      transliteration: "Eppadi irukkeenga?",
      pronunciationTip: "Soft 'd' in eppadi",
      culturalNote: "Warm everyday Madurai greeting.",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("lesson_progress").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved_phrases").get());
});

test("Leaderboard: filtered public query succeeds, unfiltered query fails, cross-user write fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set(aliceLeaderboardPayload(ts))
  );

  // Filtered query matching rule succeeds
  await assertSucceeds(
    bobDb.collection("leaderboard").where("visibility", "==", "PUBLIC").get()
  );

  // Unfiltered query fails
  await assertFails(bobDb.collection("leaderboard").get());

  // Bob cannot overwrite Alice's leaderboard entry
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      totalXp: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
