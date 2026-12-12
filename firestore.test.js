const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_EMAIL = "aminibro88@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    displayName: "Alex Rivera",
    email: "alex@example.com",
    memberTier: "Gold Explorer",
    pointsBalance: 500,
    totalEarned: 500,
    totalRedeemed: 0,
    checkInStreak: 1,
    checkedInToday: false,
    referralCode: "CASH-ALEX-1234",
    referralBonusEarned: 0,
    completedSurveyIds: [],
    claimedTaskIds: [],
    wheelSpinsToday: 0,
    blitzBestScore: 0,
    luckyWinsCount: 0,
    darkThemeEnabled: true,
    hapticsEnabled: true,
    createdAt: past,
    updatedAt: past,
  };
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("surveys").get());
  await assertFails(unauth.collection("withdrawals").where("userId", "==", ALICE_UID).get());
  await assertFails(unauth.collection("appConfig").doc("rewards").get());
});

test("User profile isolation, schema bounds, and cross-user denial", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alex@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Cross-user read/write denied
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ pointsBalance: 99999 }));
  await assertFails(bob.collection("users").get()); // list denied for non-admin

  // Shadow update with ghost field rejected
  await assertFails(alice.collection("users").doc(ALICE_UID).update({
    isAdmin: true,
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Valid partial update succeeds
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).update({
    pointsBalance: 640,
    totalEarned: 640,
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("Transactions, referrals, and notifications scoped to user", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 3000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
    userId: ALICE_UID,
    title: "Daily Check-In",
    subtitle: "Day 1",
    pointsDelta: 25,
    txType: "CHECKIN",
    createdAt: past,
  }));

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("transactions").get());

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("notifications").doc("n_1").set({
    userId: ALICE_UID,
    title: "Welcome",
    message: "Account created",
    category: "System",
    read: false,
    createdAt: past,
    updatedAt: past,
  }));

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("notifications").doc("n_1").update({
    read: true,
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("Withdrawals: M-PESA/PayPal/Amazon/Visa requests, query alignment, and admin approval", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alex@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const spoofedAdmin = testEnv.authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const realAdmin = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const past = new Date(Date.now() - 4000);

  // User creates PENDING withdrawal
  await assertSucceeds(alice.collection("withdrawals").doc("wd_1").set({
    userId: ALICE_UID,
    userEmail: "alex@example.com",
    method: "MPESA_KENYA",
    destination: "+254712345678",
    pointsSpent: 500,
    amountLabel: "KES 650",
    status: "PENDING",
    voucherOrRefCode: "",
    adminNote: "",
    createdAt: past,
    updatedAt: past,
  }));

  // Filtered query succeeds for owner; unfiltered fails for non-admin
  await assertSucceeds(alice.collection("withdrawals").where("userId", "==", ALICE_UID).get());
  await assertFails(alice.collection("withdrawals").get());
  await assertFails(bob.collection("withdrawals").doc("wd_1").get());

  // User cannot self-approve withdrawal
  await assertFails(alice.collection("withdrawals").doc("wd_1").update({
    status: "APPROVED",
    voucherOrRefCode: "FAKE-123",
    adminNote: "Self approved",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Unverified email spoof cannot approve withdrawal
  await assertFails(spoofedAdmin.collection("withdrawals").doc("wd_1").update({
    status: "APPROVED",
    voucherOrRefCode: "SPOOF-123",
    adminNote: "Spoof",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Verified admin can approve PENDING withdrawal; subsequent updates locked (terminal state)
  await assertSucceeds(realAdmin.collection("withdrawals").doc("wd_1").update({
    status: "APPROVED",
    voucherOrRefCode: "MPESA-REF-9012",
    adminNote: "Processed by admin",
    updatedAt: new Date(Date.now() - 1000),
  }));

  await assertFails(realAdmin.collection("withdrawals").doc("wd_1").update({
    status: "REJECTED",
    voucherOrRefCode: "",
    adminNote: "Re-opened",
    updatedAt: new Date(Date.now() - 500),
  }));
});

test("Admin config & surveys: only verified admin can mutate", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alex@example.com", email_verified: true }).firestore();
  const realAdmin = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(alice.collection("appConfig").doc("rewards").set({
    referralCommissionPercent: 50,
    minWithdrawalPoints: 100,
    adsEnabled: false,
    updatedAt: past,
  }));

  await assertSucceeds(realAdmin.collection("appConfig").doc("rewards").set({
    referralCommissionPercent: 10,
    minWithdrawalPoints: 250,
    adsEnabled: false,
    updatedAt: past,
  }));

  await assertSucceeds(alice.collection("appConfig").doc("rewards").get());

  await assertSucceeds(realAdmin.collection("surveys").doc("srv_custom_1").set({
    title: "Kenya Mobile Commerce Study",
    category: "Tech",
    description: "Quick pulse on mobile payments.",
    durationMinutes: 2,
    pointsReward: 150,
    active: true,
    featured: true,
    createdAt: past,
    updatedAt: past,
  }));

  await assertFails(alice.collection("surveys").doc("srv_custom_2").set({
    title: "Hacked Survey",
    category: "Tech",
    description: "Unauthorized",
    durationMinutes: 1,
    pointsReward: 5000,
    active: true,
    featured: false,
    createdAt: past,
    updatedAt: past,
  }));
});
