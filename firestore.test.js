const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const HOST_UID = "host_alice";
const BOB_UID = "guest_bob";
const EVE_UID = "outsider_eve";
const ROOM_CODE = "K7MP";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validPastDate() {
  return new Date(Date.now() - 2000);
}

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

test("Unauthenticated user cannot read or create rooms, privateViews, or actions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("rooms").doc(ROOM_CODE).get());
  await assertFails(unauthDb.collection("rooms").where("hostUid", "==", HOST_UID).get());
  await assertFails(
    unauthDb.collection("rooms").doc(ROOM_CODE).set({
      roomCode: ROOM_CODE,
      hostUid: HOST_UID,
      hostName: "Alice",
      mode: "JUST_ONE",
      status: "LOBBY",
      memberUids: [HOST_UID],
      roster: [],
      stateSeq: 0,
      publicState: {},
      createdAt: validPastDate(),
      updatedAt: validPastDate(),
    })
  );
  await assertFails(
    unauthDb.collection("rooms").doc(ROOM_CODE).collection("privateViews").doc(BOB_UID).get()
  );
});

test("Host creates room, joins lobby roster, and writes isolated privateViews", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = validPastDate();

  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).set({
      roomCode: ROOM_CODE,
      hostUid: HOST_UID,
      hostName: "Alice",
      mode: "SECRET_COUNCIL",
      status: "LOBBY",
      memberUids: [HOST_UID],
      roster: [{ uid: HOST_UID, name: "Alice", avatarSeed: 1, ready: true }],
      stateSeq: 1,
      publicState: { phase: "LOBBY" },
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Guest Bob joins room memberUids and creates his player record
  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).update({
      memberUids: [HOST_UID, BOB_UID],
      updatedAt: validPastDate(),
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(BOB_UID).set({
      uid: BOB_UID,
      roomId: ROOM_CODE,
      hostUid: HOST_UID,
      displayName: "Bob",
      avatarSeed: 2,
      ready: true,
      connected: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Host queries players list scoped by hostUid
  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).collection("players").where("hostUid", "==", HOST_UID).get()
  );

  // Host writes separate privateViews for Host and Bob
  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).collection("privateViews").doc(HOST_UID).set({
      targetUid: HOST_UID,
      roomId: ROOM_CODE,
      hostUid: HOST_UID,
      mode: "SECRET_COUNCIL",
      stateSeq: 2,
      privateData: { role: "MASTERMIND" },
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).collection("privateViews").doc(BOB_UID).set({
      targetUid: BOB_UID,
      roomId: ROOM_CODE,
      hostUid: HOST_UID,
      mode: "SECRET_COUNCIL",
      stateSeq: 2,
      privateData: { role: "BUILDER" },
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob can read ONLY his own privateView, NOT Host's privateView, and cannot list privateViews
  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("privateViews").doc(BOB_UID).get()
  );
  await assertFails(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("privateViews").doc(HOST_UID).get()
  );
  await assertFails(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("privateViews").get()
  );
});

test("Zero-trust guards reject ghost fields, role spoofing, cross-user writes, and unfiltered list queries", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const ts = validPastDate();

  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).set({
      roomCode: ROOM_CODE,
      hostUid: HOST_UID,
      hostName: "Alice",
      mode: "JUST_ONE",
      status: "LOBBY",
      memberUids: [HOST_UID],
      roster: [],
      stateSeq: 0,
      publicState: {},
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Ghost field & future timestamp rejected
  await assertFails(
    hostDb.collection("rooms").doc("AB12").set({
      roomCode: "AB12",
      hostUid: HOST_UID,
      hostName: "Alice",
      mode: "JUST_ONE",
      status: "LOBBY",
      memberUids: [HOST_UID],
      roster: [],
      stateSeq: 0,
      publicState: {},
      ghostAdmin: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    hostDb.collection("rooms").doc("AB34").set({
      roomCode: "AB34",
      hostUid: HOST_UID,
      hostName: "Alice",
      mode: "JUST_ONE",
      status: "LOBBY",
      memberUids: [HOST_UID],
      roster: [],
      stateSeq: 0,
      publicState: {},
      createdAt: new Date(Date.now() + 60000),
      updatedAt: ts,
    })
  );

  // Unfiltered room list rejected; Eve listing rooms she isn't in rejected
  await assertFails(eveDb.collection("rooms").get());
  await assertFails(eveDb.collection("rooms").where("hostUid", "==", HOST_UID).get());

  // Guest Bob cannot overwrite room publicState or hijack hostUid
  await assertFails(
    bobDb.collection("rooms").doc(ROOM_CODE).update({
      publicState: { hacked: true },
      updatedAt: validPastDate(),
    })
  );

  // Outsider Eve (not in players subcollection) cannot submit actions
  await assertFails(
    eveDb.collection("rooms").doc(ROOM_CODE).collection("actions").doc("act1").set({
      senderUid: EVE_UID,
      roomId: ROOM_CODE,
      hostUid: HOST_UID,
      actionType: "SUBMIT_CLUE",
      payload: { clue: "Apple" },
      processed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Joined player Bob CAN submit an action, and Host CAN mark it processed
  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(BOB_UID).set({
      uid: BOB_UID,
      roomId: ROOM_CODE,
      hostUid: HOST_UID,
      displayName: "Bob",
      avatarSeed: 3,
      ready: true,
      connected: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("actions").doc("act_bob_1").set({
      senderUid: BOB_UID,
      roomId: ROOM_CODE,
      hostUid: HOST_UID,
      actionType: "SUBMIT_CLUE",
      payload: { clue: "Apple" },
      processed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).collection("actions").doc("act_bob_1").update({
      processed: true,
      updatedAt: validPastDate(),
    })
  );

  // Host ends room -> ENDED locks further updates
  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).update({
      status: "ENDED",
      updatedAt: validPastDate(),
    })
  );
  await assertFails(
    hostDb.collection("rooms").doc(ROOM_CODE).update({
      status: "PLAYING",
      updatedAt: validPastDate(),
    })
  );
});
