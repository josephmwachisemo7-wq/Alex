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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("quotes").get());
  await assertFails(unauthDb.collection("compliments").get());
  await assertFails(unauthDb.collection("conversation_tips").get());
  await assertFails(unauthDb.collection("daily_content").get());
  await assertFails(unauthDb.collection("app_settings").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("favourites").get());
  await assertFails(
    unauthDb.collection("user_history").doc("h1").set({
      userId: ALICE_UID,
      userMessage: "Hey",
      alexResponse: "Reply warmly.",
      style: "Sweet",
      mode: "offline",
      timestamp: past,
    })
  );
});

test("User profile enforces strict owner isolation, immutability, and schema bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Jordan",
      email: "jordan@example.com",
      preferences: {
        darkMode: true,
        dailyNotifications: false,
        preferredStyle: "Confident",
        useOnlineAi: true,
      },
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "Jordan K",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & update denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      username: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow update with ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Public content is read-only for authenticated users", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("quotes").doc("q_1").set({
      text: "Confidence is quiet.",
      category: "Confidence",
      author: "Alex",
      createdAt: new Date(Date.now() - 5000),
    });
    await db.collection("daily_content").doc("2026-12-29").set({
      date: "2026-12-29",
      dailyQuote: "Be present.",
      dailyCompliment: "Your laugh lights up a room.",
      dailyTip: "Ask one thoughtful follow-up question.",
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("quotes").get());
  await assertSucceeds(aliceDb.collection("daily_content").doc("2026-12-29").get());
  await assertFails(
    aliceDb.collection("quotes").doc("q_hack").set({
      text: "Tampered",
      category: "Love",
      author: "Attacker",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("Favourites enforce owner query filter, valid contentType, and no @DocumentId field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("favourites").doc("alice_123_quote_q1").set({
      userId: ALICE_UID,
      contentId: "q1",
      contentType: "quote",
      createdAt: created,
    })
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(
    aliceDb.collection("favourites").where("userId", "==", ALICE_UID).get()
  );

  // Unfiltered query denied
  await assertFails(aliceDb.collection("favourites").get());

  // Cross-user delete denied
  await assertFails(bobDb.collection("favourites").doc("alice_123_quote_q1").delete());

  // Invalid contentType denied
  await assertFails(
    aliceDb.collection("favourites").doc("bad_fav").set({
      userId: ALICE_UID,
      contentId: "x1",
      contentType: "video",
      createdAt: created,
    })
  );

  // Extra @DocumentId 'id' field rejected
  await assertFails(
    aliceDb.collection("favourites").doc("fav_with_id").set({
      id: "fav_with_id",
      userId: ALICE_UID,
      contentId: "q2",
      contentType: "quote",
      createdAt: created,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("favourites").doc("fav_future").set({
      userId: ALICE_UID,
      contentId: "q3",
      contentType: "quote",
      createdAt: new Date(Date.now() + 60000),
    })
  );
});

test("User history enforces immutable creates, owner queries, and mode allowlist", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("user_history").doc("hist_1").set({
      userId: ALICE_UID,
      userMessage: "She said Fine u?",
      alexResponse: "Try: Doing well, even better now that you texted.",
      style: "Sweet",
      mode: "offline",
      timestamp: ts,
    })
  );

  // Filtered query succeeds; unfiltered fails
  await assertSucceeds(
    aliceDb.collection("user_history").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("user_history").get());

  // Immutable update rejected
  await assertFails(
    aliceDb.collection("user_history").doc("hist_1").update({
      alexResponse: "Modified",
    })
  );

  // Cross-user read & delete denied
  await assertFails(bobDb.collection("user_history").doc("hist_1").get());
  await assertFails(bobDb.collection("user_history").doc("hist_1").delete());

  // Owner delete succeeds
  await assertSucceeds(aliceDb.collection("user_history").doc("hist_1").delete());
});
