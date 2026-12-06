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
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

function validProfile(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Family Member",
    coinBalance: 500,
    totalWatchMinutes: 10,
    tier: "Karma-1.0",
    premiumUntilMillis: 0,
    lifetimePremium: false,
    loginStreak: 1,
    lastCheckInDay: "2026-12-05",
    referralCode: "VIXALICE",
    referralCount: 0,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauth.collection("leaderboard").where("coinBalance", ">=", 0).get()
  );
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
});

test("User profile: owner create, partial update, cross-user denial, ghost field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID))
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coinBalance: 1500,
      tier: "Karma-1.1 ultra",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt cannot be mutated
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Ghost field injection fails
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      ...validProfile(BOB_UID),
      isAdmin: true,
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      coinBalance: 99999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Private security & OTP state strictly isolated to owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("security").set({
      userId: ALICE_UID,
      phoneMasked: "+880 *** 4521",
      phoneVerified: true,
      mfaEnabled: true,
      otpAttempts: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").doc("security").get()
  );
});

test("Custom movies & watch state subcollections enforce ownership and schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_movies").doc("mov_1").set({
      userId: ALICE_UID,
      title: "Family Garden",
      lang: "Bangla",
      year: 2025,
      duration: "1h 45m",
      quality: "1080p HD",
      poster: "https://example.com/poster.jpg",
      videoUrl: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
      mediaType: "video",
      synopsis: "A heartwarming story.",
      newRelease: true,
      addedAt: 1700000000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid language rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_movies").doc("mov_bad").set({
      userId: ALICE_UID,
      title: "Invalid Lang",
      lang: "Martian",
      year: 2025,
      duration: "1h 45m",
      quality: "1080p HD",
      poster: "",
      videoUrl: "https://example.com/v.mp4",
      mediaType: "video",
      synopsis: "Test",
      newRelease: true,
      addedAt: 1700000000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Watch state create & partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("watch_state").doc("mov_1").set({
      userId: ALICE_UID,
      movieId: "mov_1",
      favorite: true,
      watchedSeconds: 600,
      lastWatchedAtMillis: 1700000000000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("watch_state").get()
  );
});

test("Global leaderboard: filtered query succeeds, unfiltered query denied, cross-user write denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      coinBalance: 9000,
      tier: "Karma-1.1 ultra",
      loginStreak: 4,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Aligned filtered query succeeds
  await assertSucceeds(
    bobDb.collection("leaderboard").where("coinBalance", ">=", 0).get()
  );

  // Unfiltered query denied
  await assertFails(bobDb.collection("leaderboard").get());

  // Bob cannot modify Alice's leaderboard doc
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      coinBalance: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("E2EE chat rooms & messages: participants allowed, non-participants blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const roomRef = aliceDb.collection("chat_rooms").doc("room_ab");
  await assertSucceeds(
    roomRef.set({
      participantUids: [ALICE_UID, BOB_UID],
      roomTitle: "Family Lounge",
      lastMessageCipher: "enc_hello",
      lastMessageType: "text",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice sends encrypted message
  await assertSucceeds(
    roomRef.collection("messages").doc("msg_1").set({
      senderId: ALICE_UID,
      senderName: "Alice",
      participantUids: [ALICE_UID, BOB_UID],
      messageType: "text",
      ciphertext: "AESGCM_CIPHERTEXT_BASE64",
      iv: "IV_BASE64",
      callDurationSec: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can query room and messages with array-contains
  await assertSucceeds(
    bobDb.collection("chat_rooms").where("participantUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("chat_rooms").doc("room_ab").collection("messages")
      .where("participantUids", "array-contains", BOB_UID).get()
  );

  // Charlie cannot read or write into Alice/Bob room
  await assertFails(charlieDb.collection("chat_rooms").doc("room_ab").get());
  await assertFails(
    charlieDb.collection("chat_rooms").doc("room_ab").collection("messages").doc("msg_2").set({
      senderId: CHARLIE_UID,
      senderName: "Charlie",
      participantUids: [ALICE_UID, BOB_UID],
      messageType: "text",
      ciphertext: "INTRUDER",
      iv: "IV",
      callDurationSec: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});
