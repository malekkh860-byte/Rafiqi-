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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("publicProfiles").doc(ALICE_UID).get());
  await assertFails(
    unauth.collection("friendRequests").where("memberUids", "array-contains", ALICE_UID).limit(20).get()
  );
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Alice",
      friendCode: "RFQ1234",
      totalTasbeeh: 0,
      homeSaved: false,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("User account and prayerLogs: owner read/write allowed, cross-user and future timestamps rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const future = new Date(Date.now() + 60000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "أحمد الدمشقي",
      friendCode: "SYR1001",
      totalTasbeeh: 33,
      homeLat: 33.5138,
      homeLng: 36.2765,
      homeSaved: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update allowed (tasbeeh increment), createdAt untouched
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalTasbeeh: 99,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt tamper or future timestamp or negative tasbeeh
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalTasbeeh: -1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalTasbeeh: 100,
      updatedAt: future,
    })
  );

  // Cross-user isolation & top-level list denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").limit(10).get());

  // Prayer logs
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayerLogs").doc("2026-12-18").set({
      uid: ALICE_UID,
      dateKey: "2026-12-18",
      duha: "INDIVIDUAL",
      fajr: "MASJID",
      dhuhr: "JAMAAT",
      asr: "NONE",
      maghrib: "QADA",
      isha: "NONE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayerLogs").limit(30).get()
  );

  // Invalid prayer status fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayerLogs").doc("2026-12-19").set({
      uid: ALICE_UID,
      dateKey: "2026-12-19",
      duha: "INVALID",
      fajr: "NONE",
      dhuhr: "NONE",
      asr: "NONE",
      maghrib: "NONE",
      isha: "NONE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("prayerLogs").doc("2026-12-18").get());
});

test("Public profiles: owner write, signed-in bounded query by friendCode, unbounded list rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "أحمد الدمشقي",
      friendCode: "SYR1001",
      photoUrl: "",
      updatedAt: past,
    })
  );

  // Bob cannot overwrite Alice's public profile
  await assertFails(
    bobDb.collection("publicProfiles").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Hacked",
      friendCode: "SYR1001",
      updatedAt: past,
    })
  );

  // Bounded query succeeds
  await assertSucceeds(
    bobDb.collection("publicProfiles").where("friendCode", "==", "SYR1001").limit(5).get()
  );
  // Unbounded list rejected
  await assertFails(bobDb.collection("publicProfiles").get());
});

test("Friend requests: sender creates pending, recipient accepts, third party isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const past = new Date(Date.now() - 3000);

  // Cannot create directly as accepted
  await assertFails(
    aliceDb.collection("friendRequests").doc("alice_123_bob_456").set({
      fromUid: ALICE_UID,
      fromName: "أحمد",
      toUid: BOB_UID,
      toName: "باسل",
      memberUids: [ALICE_UID, BOB_UID],
      status: "accepted",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("friendRequests").doc("alice_123_bob_456").set({
      fromUid: ALICE_UID,
      fromName: "أحمد",
      toUid: BOB_UID,
      toName: "باسل",
      memberUids: [ALICE_UID, BOB_UID],
      status: "pending",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Sender cannot self-accept
  await assertFails(
    aliceDb.collection("friendRequests").doc("alice_123_bob_456").update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Third party cannot read or query
  await assertFails(charlieDb.collection("friendRequests").doc("alice_123_bob_456").get());
  await assertFails(aliceDb.collection("friendRequests").limit(20).get());

  // Member scoped query succeeds
  await assertSucceeds(
    bobDb.collection("friendRequests").where("memberUids", "array-contains", BOB_UID).limit(50).get()
  );

  // Recipient accepts
  await assertSucceeds(
    bobDb.collection("friendRequests").doc("alice_123_bob_456").update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Game matches (Chess & Dama): strict turn alternation, moveCount increment, and terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const past = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("gameMatches").doc("match_1").set({
      gameType: "chess",
      hostUid: ALICE_UID,
      hostName: "أحمد",
      guestUid: BOB_UID,
      guestName: "باسل",
      memberUids: [ALICE_UID, BOB_UID],
      boardState: "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR|w|KQkq",
      turnUid: ALICE_UID,
      moveCount: 0,
      status: "active",
      winnerUid: "",
      lastMoveNote: "بداية المباراة",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob cannot move when it's Alice's turn
  await assertFails(
    bobDb.collection("gameMatches").doc("match_1").update({
      boardState: "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR|b|KQkq",
      turnUid: ALICE_UID,
      moveCount: 1,
      status: "active",
      winnerUid: "",
      lastMoveNote: "e4",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Charlie cannot read match
  await assertFails(charlieDb.collection("gameMatches").doc("match_1").get());

  // Alice plays valid move 1
  await assertSucceeds(
    aliceDb.collection("gameMatches").doc("match_1").update({
      boardState: "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR|b|KQkq",
      turnUid: BOB_UID,
      moveCount: 1,
      status: "active",
      winnerUid: "",
      lastMoveNote: "e2 → e4",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice cannot skip moveCount or move again on Bob's turn
  await assertFails(
    aliceDb.collection("gameMatches").doc("match_1").update({
      boardState: "rnbqkbnr/pppppppp/8/8/3PP3/8/PPP2PPP/RNBQKBNR|b|KQkq",
      turnUid: BOB_UID,
      moveCount: 2,
      status: "active",
      winnerUid: "",
      lastMoveNote: "d4",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob finishes the game (checkmate)
  await assertSucceeds(
    bobDb.collection("gameMatches").doc("match_1").update({
      boardState: "finished_board_state",
      turnUid: ALICE_UID,
      moveCount: 2,
      status: "finished",
      winnerUid: BOB_UID,
      lastMoveNote: "كش ملك!",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Terminal state lock: finished match cannot be updated anymore
  await assertFails(
    aliceDb.collection("gameMatches").doc("match_1").update({
      boardState: "tampered",
      turnUid: BOB_UID,
      moveCount: 3,
      status: "active",
      winnerUid: "",
      lastMoveNote: "reopen",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Game matches support Mancala (including bonus turns) and Connect4, while rejecting unsupported gameType", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 4000);

  // Unsupported gameType rejected
  await assertFails(
    aliceDb.collection("gameMatches").doc("match_invalid").set({
      gameType: "poker",
      hostUid: ALICE_UID,
      hostName: "Alice",
      guestUid: BOB_UID,
      guestName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      boardState: "init",
      turnUid: ALICE_UID,
      moveCount: 0,
      status: "active",
      winnerUid: "",
      lastMoveNote: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Mancala match creation and bonus-turn keep same turnUid
  await assertSucceeds(
    aliceDb.collection("gameMatches").doc("match_mancala").set({
      gameType: "mancala",
      hostUid: ALICE_UID,
      hostName: "Alice",
      guestUid: BOB_UID,
      guestName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      boardState: "4,4,4,4,4,4,0,4,4,4,4,4,4,0|w",
      turnUid: ALICE_UID,
      moveCount: 0,
      status: "active",
      winnerUid: "",
      lastMoveNote: "Game started",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Alice sows pit 2 -> bonus turn keeps turnUid == ALICE_UID
  await assertSucceeds(
    aliceDb.collection("gameMatches").doc("match_mancala").update({
      boardState: "4,4,0,5,5,5,1,4,4,4,4,4,4,0|w",
      turnUid: ALICE_UID,
      moveCount: 1,
      status: "active",
      winnerUid: "",
      lastMoveNote: "Bonus turn in store!",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Connect4 match creation and valid guest turn handoff
  await assertSucceeds(
    aliceDb.collection("gameMatches").doc("match_connect4").set({
      gameType: "connect4",
      hostUid: ALICE_UID,
      hostName: "Alice",
      guestUid: BOB_UID,
      guestName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      boardState: "......./......./......./......./......./.......|w",
      turnUid: ALICE_UID,
      moveCount: 0,
      status: "active",
      winnerUid: "",
      lastMoveNote: "Game started",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("gameMatches").doc("match_connect4").update({
      boardState: "......./......./......./......./......./...w...|b",
      turnUid: BOB_UID,
      moveCount: 1,
      status: "active",
      winnerUid: "",
      lastMoveNote: "Column 4",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  await assertSucceeds(
    bobDb.collection("gameMatches").doc("match_connect4").update({
      boardState: "......./......./......./......./......./..bw...|w",
      turnUid: ALICE_UID,
      moveCount: 2,
      status: "active",
      winnerUid: "",
      lastMoveNote: "Column 3",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

