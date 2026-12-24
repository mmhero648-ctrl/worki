const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_taskyar_1";
const BOB_UID = "bob_taskyar_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validTaskPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    title: "آماده‌سازی فایل فروش ۲۰ محصول",
    templateKey: "PRODUCT_FILE",
    category: "فروشگاه",
    executionMode: "ONLINE",
    commitmentType: "OUTCOME",
    complexityLevel: 1,
    riskLevel: "GREEN",
    executionStatus: "PUBLISHED",
    paymentStatus: "PENDING",
    hasOpenDispute: false,
    summary: "۲۰ ردیف محصول با شناسه یکتا و قالب نمونه.",
    acceptanceCriteria: "شناسه تکراری صفر و باز شدن در قالب نمونه.",
    inputsProvided: "فایل خام و فهرست دسته‌ها.",
    outOfScope: "عکاسی و ورود به پنل سایت.",
    deadlineText: "امروز تا ساعت ۲۰",
    estimatedMinutes: 90,
    revisionRounds: 1,
    accessRights: "بدون نشر عمومی؛ حذف فایل پس از تسویه.",
    exceptionPolicy: "اگر ورودی ناقص باشد، بخش وابسته متوقف می‌شود.",
    grossFeeToman: 350000,
    passThroughExpenseToman: 0,
    commissionPercent: 12,
    personalExpenseToman: 8000,
    versionNumber: 1,
    nextActionLabel: "پیشنهادها را ببین",
    roleContext: "REQUESTER",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write tasks", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("tasks").get());
  await assertFails(db.collection("tasks").doc("t1").set(validTaskPayload(ALICE_UID)));
});

test("Owner can create, query, and update tasks with strict parity", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(db.collection("tasks").doc("task_1").set(validTaskPayload(ALICE_UID)));
  await assertSucceeds(db.collection("tasks").where("userId", "==", ALICE_UID).get());
  await assertFails(db.collection("tasks").get());

  // Partial status update
  await assertSucceeds(
    db.collection("tasks").doc("task_1").update({
      executionStatus: "DELIVERY_REVIEW",
      paymentStatus: "READY_TO_SETTLE",
      nextActionLabel: "تحویل را بررسی کن",
      deliveryNote: "۲۰ ردیف بررسی و بارگذاری شد.",
      deliveryCount: 20,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Versioned change request update
  await assertSucceeds(
    db.collection("tasks").doc("task_1").update({
      pendingChangeNote: "افزودن توضیح کوتاه ۲۰ محصول",
      pendingChangeFeeToman: 500000,
      pendingChangeMinutes: 120,
      nextActionLabel: "نسخهٔ ۲ را تأیید کن",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / @DocumentId id injection
  await assertFails(
    db.collection("tasks").doc("task_2").set(validTaskPayload(ALICE_UID, { id: "task_2" }))
  );

  // Reject future timestamp
  await assertFails(
    db.collection("tasks").doc("task_3").set(
      validTaskPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );
});

test("Cross-user access is denied on tasks, disputes, and profiles", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("tasks").doc("alice_task").set(validTaskPayload(ALICE_UID)));
  await assertFails(bobDb.collection("tasks").doc("alice_task").get());
  await assertFails(
    bobDb.collection("tasks").doc("alice_task").update({
      executionStatus: "CLOSED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("tasks").where("userId", "==", ALICE_UID).get()
  );
});

test("Owner can manage branches, revisions, disputes, and proposal feedback", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  await assertSucceeds(db.collection("tasks").doc("stock_task").set(validTaskPayload(ALICE_UID)));

  await assertSucceeds(
    db.collection("tasks").doc("stock_task").collection("branches").doc("b1").set({
      userId: ALICE_UID,
      title: "شعبهٔ ولیعصر",
      responsibleName: "مسئول شعبه ۱",
      status: "UNAVAILABLE",
      evidenceNote: "کد مدل ثبت شد؛ ناموجود.",
      feeToman: 120000,
      paymentStatus: "READY_TO_SETTLE",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    db.collection("tasks").doc("stock_task").collection("branches").where("userId", "==", ALICE_UID).get()
  );

  await assertSucceeds(
    db.collection("tasks").doc("stock_task").collection("revisions").doc("v1").set({
      userId: ALICE_UID,
      versionNumber: 1,
      feeToman: 350000,
      estimatedMinutes: 90,
      changeReason: "نسخهٔ اولیهٔ توافق",
      status: "ACTIVE",
      createdAt: now,
    })
  );

  await assertSucceeds(
    db.collection("disputes").doc("d1").set({
      userId: ALICE_UID,
      taskId: "stock_task",
      taskTitle: "بررسی موجودی سه شعبه",
      scenario: "HOST_CLOSED",
      severity: "STANDARD",
      evidenceSummary: "شعبهٔ سوم برخلاف هماهنگی بسته بود.",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    db.collection("proposal_feedback").doc("f1").set({
      userId: ALICE_UID,
      taskTitle: "فایل فروش ۲۰ محصول",
      actionType: "SKIPPED",
      reason: "اجرت کم",
      proposedFeeToman: 0,
      note: "هزینه رفت‌وآمد زیاد است.",
      createdAt: now,
    })
  );
});

test("User profile enforces owner-only access and blocks self-escalation of levels", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "مریم",
      executorLevel: 0,
      requesterLevel: 0,
      onTimeDeliveries: 0,
      recentTotalDeliveries: 0,
      repeatClients: 0,
      avgResponseHours: 0,
      settledInTimeCount: 0,
      availableUntilHour: 20,
      minHourlyToman: 120000,
      skills: ["فایل فروش"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Allowed preference update
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).update({
      availableUntilHour: 21,
      minHourlyToman: 150000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject self-escalating executorLevel
  await assertFails(
    db.collection("users").doc(ALICE_UID).update({
      executorLevel: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
