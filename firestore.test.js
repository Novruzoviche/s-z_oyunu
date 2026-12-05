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
const ADMIN_UID = "admin_789";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user is denied on all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("leaderboard").limit(25).get());
  await assertFails(unauthDb.collection("race_rooms").doc("AZ1234").get());
  await assertFails(unauthDb.collection("question_submissions").where("status", "==", "approved").get());
});

test("Users collection: owner create/get/update succeed, cross-user and list fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aylin",
      coins: 1250,
      totalWordsSolved: 7,
      totalStagesCompleted: 1,
      currentStreak: 2,
      longestStreak: 2,
      badges: ["daily_solver"],
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 1350,
      totalWordsSolved: 14,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject cross-user read/write & list
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 99999, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("users").get());

  // Reject immutable createdAt or ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Leaderboard: owner create/update and bounded queries succeed; cross-user update and unbounded list fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aylin",
      totalScore: 520,
      weeklyScore: 220,
      weekKey: "2026-W49",
      wordsSolved: 45,
      streak: 3,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bounded queries match Kotlin repository
  await assertSucceeds(
    bobDb.collection("leaderboard").orderBy("totalScore", "desc").limit(25).get()
  );
  await assertSucceeds(
    bobDb.collection("leaderboard").where("weekKey", "==", "2026-W49").orderBy("weeklyScore", "desc").limit(25).get()
  );

  // Unbounded list without limit <= 50 must fail
  await assertFails(bobDb.collection("leaderboard").get());

  // Cross-user tamper must fail
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      totalScore: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Race rooms: create, guest join, progress, finish and terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Host creates waiting room (optional fields omitted)
  await assertSucceeds(
    aliceDb.collection("race_rooms").doc("AZ4829").set({
      hostUid: ALICE_UID,
      hostName: "Aylin",
      stageSeed: 4829,
      questionCount: 5,
      hostSolved: 0,
      guestSolved: 0,
      hostElapsedMs: 0,
      guestElapsedMs: 0,
      status: "waiting",
      participantUids: [ALICE_UID],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Host list filtered by participantUids
  await assertSucceeds(
    aliceDb.collection("race_rooms").where("participantUids", "array-contains", ALICE_UID).get()
  );
  // Unfiltered list must fail
  await assertFails(aliceDb.collection("race_rooms").get());

  // Guest joins room
  await assertSucceeds(
    bobDb.collection("race_rooms").doc("AZ4829").update({
      guestUid: BOB_UID,
      guestName: "Murad",
      status: "playing",
      participantUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Host updates progress and finishes
  await assertSucceeds(
    aliceDb.collection("race_rooms").doc("AZ4829").update({
      hostSolved: 5,
      hostElapsedMs: 24500,
      status: "finished",
      winnerUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: no further writes after finished
  await assertFails(
    bobDb.collection("race_rooms").doc("AZ4829").update({
      guestSolved: 5,
      guestElapsedMs: 24000,
      status: "finished",
      winnerUid: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Question submissions: user create pending, admin verify & approve, email spoofing rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "atmanganat@gmail.com",
    email_verified: false,
  }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "atmanganat@gmail.com",
    email_verified: true,
  }).firestore();

  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("question_submissions").doc("sub_1").set({
      authorId: ALICE_UID,
      authorName: "Aylin",
      questionType: "dialect",
      questionText: "Şəki mətbəxində qoz və ədviyyatlı şirniyyat",
      answer: "HALVA",
      wordInfo: "Şəki halvası düyü unu, qoz və zəfəran şərbətindən hazırlanır.",
      status: "pending",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Author cannot self-approve
  await assertFails(
    aliceDb.collection("question_submissions").doc("sub_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Spoofed admin with email_verified: false cannot approve
  await assertFails(
    spoofAdminDb.collection("question_submissions").doc("sub_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin approves
  await assertSucceeds(
    realAdminDb.collection("question_submissions").doc("sub_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Any signed-in player can list approved submissions
  await assertSucceeds(
    aliceDb.collection("question_submissions").where("status", "==", "approved").get()
  );

  // Author can list own submissions
  await assertSucceeds(
    aliceDb.collection("question_submissions").where("authorId", "==", ALICE_UID).get()
  );

  // Unfiltered list by non-admin fails
  await assertFails(aliceDb.collection("question_submissions").get());
});
