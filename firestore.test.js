const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const PARENT_A = "parent_a_uid";
const PARENT_B = "parent_b_uid";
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

function validParentAccount(uid, now) {
  return {
    userId: uid,
    parentName: "Ananth",
    parentEmail: "parent@example.com",
    consentGranted: true,
    consentMethod: "GOOGLE_ACCOUNT_VERIFICATION",
    consentTimestampMillis: Date.now(),
    dailyLearningLimitMinutes: 60,
    micEnabled: true,
    cameraEnabled: true,
    voicePlaybackEnabled: true,
    floatingAssistantEnabled: false,
    demoModeAcknowledged: true,
    parentPinHash: "hash1234",
    activeStudentId: "student_1",
    createdAt: now,
    updatedAt: now,
  };
}

function validStudent(uid, now) {
  return {
    userId: uid,
    studentName: "Kavin",
    gradeBand: "GRADE_3_5",
    gradeLabel: "Grade 4",
    board: "TN_STATE_BOARD",
    preferredLanguage: "TAMIL",
    learningLevel: "INTERMEDIATE",
    subjectsOfInterest: ["Mathematics", "Science", "Tamil"],
    totalXp: 120,
    streakDays: 3,
    lessonsCompleted: 5,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user cannot read or write any EduMitra collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(PARENT_A).collection("private").doc("account").get());
  await assertFails(unauthDb.collection("users").doc(PARENT_A).collection("students").get());
  await assertFails(unauthDb.collection("users").doc(PARENT_A).collection("students").doc("s1").set(validStudent(PARENT_A, now)));
});

test("Authenticated parent can create, update, list, and delete own records", async () => {
  const dbA = testEnv.authenticatedContext(PARENT_A).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(dbA.collection("users").doc(PARENT_A).collection("private").doc("account").set(validParentAccount(PARENT_A, now)));
  await assertSucceeds(dbA.collection("users").doc(PARENT_A).collection("students").doc("student_1").set(validStudent(PARENT_A, now)));
  await assertSucceeds(dbA.collection("users").doc(PARENT_A).collection("students").get());
  await assertSucceeds(
    dbA.collection("users").doc(PARENT_A).collection("students").doc("student_1").update({
      totalXp: 200,
      lessonsCompleted: 6,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    dbA.collection("users").doc(PARENT_A).collection("learning_records").doc("rec_1").set({
      userId: PARENT_A,
      studentId: "student_1",
      recordType: "QUIZ",
      subject: "Science",
      topic: "Photosynthesis",
      score: 90,
      maxScore: 100,
      durationSeconds: 180,
      masteryLevel: "MASTERED",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    dbA.collection("users").doc(PARENT_A).collection("tutor_messages").doc("msg_1").set({
      userId: PARENT_A,
      studentId: "student_1",
      sessionMode: "VOICE",
      role: "STUDENT",
      languageCode: "ta",
      content: "அம்மா, photosynthesis என்றால் என்ன?",
      providerLabel: "Curriculum Demo Engine",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(dbA.collection("users").doc(PARENT_A).collection("learning_records").doc("rec_1").delete());
});

test("Cross-user isolation: Parent B cannot read or modify Parent A data", async () => {
  const dbA = testEnv.authenticatedContext(PARENT_A).firestore();
  const dbB = testEnv.authenticatedContext(PARENT_B).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(dbA.collection("users").doc(PARENT_A).collection("private").doc("account").set(validParentAccount(PARENT_A, now)));
  await assertSucceeds(dbA.collection("users").doc(PARENT_A).collection("students").doc("student_1").set(validStudent(PARENT_A, now)));

  await assertFails(dbB.collection("users").doc(PARENT_A).collection("private").doc("account").get());
  await assertFails(dbB.collection("users").doc(PARENT_A).collection("students").get());
  await assertFails(dbB.collection("users").doc(PARENT_A).collection("students").doc("student_1").update({ totalXp: 999 }));
  await assertFails(dbB.collection("users").doc(PARENT_A).collection("students").doc("student_1").delete());
});

test("Schema validation rejects ghost fields, future timestamps, and @DocumentId id fields", async () => {
  const dbA = testEnv.authenticatedContext(PARENT_A).firestore();
  const now = new Date(Date.now() - 5000);

  // Reject ghost field
  await assertFails(
    dbA.collection("users").doc(PARENT_A).collection("students").doc("s_bad").set({
      ...validStudent(PARENT_A, now),
      isAdmin: true,
    })
  );

  // Reject @DocumentId "id" key in body
  await assertFails(
    dbA.collection("users").doc(PARENT_A).collection("students").doc("s_bad2").set({
      id: "s_bad2",
      ...validStudent(PARENT_A, now),
    })
  );

  // Reject future timestamp
  await assertFails(
    dbA.collection("users").doc(PARENT_A).collection("students").doc("s_bad3").set(
      validStudent(PARENT_A, new Date(Date.now() + 60000))
    )
  );
});
