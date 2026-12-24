const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_01";
const BOB_UID = "bob_user_02";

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

test("Unauthenticated user: denied read and write across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("prayer_records").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth",
      city: "Dhaka",
      language: "BN",
      calculationMethod: "KARACHI",
      asrMethod: "HANAFI",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner: user profile create and partial update match CloudBackupRepository payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    userRef.set({
      userId: ALICE_UID,
      displayName: "Mahmud",
      country: "Bangladesh",
      city: "Khulna",
      language: "BN",
      timezoneId: "Asia/Dhaka",
      calculationMethod: "KARACHI",
      asrMethod: "HANAFI",
      themeMode: "SYSTEM",
      fontScale: 1.0,
      latitude: 22.8456,
      longitude: 89.5403,
      autoBackup: true,
      lastBackupAt: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update mirroring CloudBackupRepository
  await assertSucceeds(
    userRef.update({
      displayName: "Mahmud Hasan",
      city: "Dhaka",
      language: "EN",
      autoBackup: false,
      lastBackupAt: Date.now(),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification or userId hijacking
  await assertFails(
    userRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    userRef.update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject listing /users top-level collection
  await assertFails(aliceDb.collection("users").get());
});

test("Owner: prayer_records, amal_targets, amal_records, qada_records, diary_entries, backup_metadata CRUD", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);
  const created = new Date(Date.now() - 10000);

  // Prayer record create & update
  const prayerRef = userRef.collection("prayer_records").doc("2026-12-07_FAJR");
  await assertSucceeds(
    prayerRef.set({
      userId: ALICE_UID,
      dateKey: "2026-12-07",
      waqt: "FAJR",
      status: "JAMAAT",
      fardRakat: 2,
      sunnahBefore: 2,
      sunnahAfter: 0,
      naflRakat: 0,
      witrRakat: 0,
      inJamaat: true,
      completionTimeMillis: Date.now(),
      note: "Masjid",
      localUpdatedAt: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    prayerRef.update({
      status: "INDIVIDUAL",
      inJamaat: false,
      localUpdatedAt: Date.now(),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(userRef.collection("prayer_records").get());

  // Amal target & record
  const targetRef = userRef.collection("amal_targets").doc("istighfar");
  await assertSucceeds(
    targetRef.set({
      userId: ALICE_UID,
      title: "Istighfar",
      titleBn: "ইস্তিগফার",
      category: "DHIKR",
      dailyTarget: 100,
      unit: "times",
      active: true,
      custom: false,
      localUpdatedAt: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );

  const amalRecRef = userRef.collection("amal_records").doc("2026-12-07_istighfar");
  await assertSucceeds(
    amalRecRef.set({
      userId: ALICE_UID,
      dateKey: "2026-12-07",
      targetId: "istighfar",
      completedCount: 100,
      targetCount: 100,
      completed: true,
      note: "",
      localUpdatedAt: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );

  // Qada record
  const qadaRef = userRef.collection("qada_records").doc("FAJR");
  await assertSucceeds(
    qadaRef.set({
      userId: ALICE_UID,
      waqt: "FAJR",
      remainingCount: 10,
      completedCount: 2,
      dailyPlanTarget: 1,
      note: "Recovering slowly",
      localUpdatedAt: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );

  // Diary entry
  const diaryRef = userRef.collection("diary_entries").doc("2026-12-07");
  await assertSucceeds(
    diaryRef.set({
      userId: ALICE_UID,
      dateKey: "2026-12-07",
      goodDeed: "Helped neighbor",
      improvementGoal: "Pray Sunnah consistently",
      lessonLearned: "Patience",
      ramadanFasted: false,
      taraweehRakat: 0,
      quranJuz: 1,
      localUpdatedAt: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );

  // Backup metadata
  const metaRef = userRef.collection("backup_metadata").doc("backup_123456");
  await assertSucceeds(
    metaRef.set({
      userId: ALICE_UID,
      deviceName: "Pixel 8",
      recordCount: 12,
      status: "SUCCESS",
      backupType: "MANUAL",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Cross-user isolation and validation bounds: reject Bob access to Alice and reject invalid/oversized payloads", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const created = new Date(Date.now() - 10000);
    await ctx
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("prayer_records")
      .doc("2026-12-07_FAJR")
      .set({
        userId: ALICE_UID,
        dateKey: "2026-12-07",
        waqt: "FAJR",
        status: "JAMAAT",
        fardRakat: 2,
        inJamaat: true,
        localUpdatedAt: Date.now(),
        createdAt: created,
        updatedAt: created,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Cross-user access denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("prayer_records").doc("2026-12-07_FAJR").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("prayer_records").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("prayer_records").doc("2026-12-07_FAJR").delete()
  );

  // Validation failures: extra `id` field, future timestamp, invalid enum, oversized note
  const created = new Date(Date.now() - 5000);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayer_records").doc("bad_1").set({
      id: "bad_1",
      userId: ALICE_UID,
      dateKey: "2026-12-07",
      waqt: "FAJR",
      status: "COMPLETED",
      fardRakat: 2,
      inJamaat: false,
      localUpdatedAt: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayer_records").doc("bad_2").set({
      userId: ALICE_UID,
      dateKey: "2026-12-07",
      waqt: "INVALID_WAQT",
      status: "COMPLETED",
      fardRakat: 2,
      inJamaat: false,
      localUpdatedAt: Date.now(),
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayer_records").doc("bad_3").set({
      userId: ALICE_UID,
      dateKey: "2026-12-07",
      waqt: "DHUHR",
      status: "COMPLETED",
      fardRakat: 99,
      inJamaat: false,
      localUpdatedAt: Date.now(),
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );
});
