const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_001";
const OWNER_EMAIL = "ronaldjoshualnd@gmail.com";
const ADMIN_UID = "admin_002";
const MANAGER_UID = "manager_003";
const STAFF_ALICE_UID = "alice_123";
const STAFF_BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ownerDb() {
  return testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();
}

function staffPayload(userId, role = "STAFF", email = "staff@resto.id") {
  const now = new Date(Date.now() - 5000);
  return {
    userId,
    displayName: "Budi Santoso",
    email,
    role,
    outletId: "outlet_pusat",
    department: "Kitchen",
    positionTitle: role === "OWNER" ? "Owner Super Admin" : "Cook Helper",
    activeLevelId: "cook_helper",
    passingScore: 80,
    xpPoints: 50,
    trainerModeEnabled: role === "OWNER",
    accountStatus: "ACTIVE",
    createdAt: now,
    updatedAt: now,
  };
}

async function seedRolesAndUsers() {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const now = new Date(Date.now() - 10000);
    await db.collection("users").doc(OWNER_UID).set(staffPayload(OWNER_UID, "OWNER", OWNER_EMAIL));
    await db.collection("users").doc(ADMIN_UID).set(staffPayload(ADMIN_UID, "ADMIN", "admin@resto.id"));
    await db.collection("users").doc(MANAGER_UID).set(staffPayload(MANAGER_UID, "MANAGER", "mgr@resto.id"));
    await db.collection("users").doc(STAFF_ALICE_UID).set(staffPayload(STAFF_ALICE_UID, "STAFF", "alice@resto.id"));

    await db.collection("permissions").doc("ADMIN").set({
      roleKey: "ADMIN",
      usersCrud: true,
      outletsCrud: true,
      modulesCrud: true,
      quizzesCrud: true,
      designConfig: false,
      rolesCrud: false,
      permissionsConfig: false,
      reportsView: true,
      backupRestore: false,
      systemSettings: false,
      auditLogView: true,
      updatedAt: now,
    });

    await db.collection("permissions").doc("MANAGER").set({
      roleKey: "MANAGER",
      usersCrud: false,
      outletsCrud: false,
      modulesCrud: true,
      quizzesCrud: true,
      designConfig: false,
      rolesCrud: false,
      permissionsConfig: false,
      reportsView: true,
      backupRestore: false,
      systemSettings: false,
      auditLogView: false,
      updatedAt: now,
    });

    await db.collection("permissions").doc("STAFF").set({
      roleKey: "STAFF",
      usersCrud: false,
      outletsCrud: false,
      modulesCrud: false,
      quizzesCrud: false,
      designConfig: false,
      rolesCrud: false,
      permissionsConfig: false,
      reportsView: false,
      backupRestore: false,
      systemSettings: false,
      auditLogView: false,
      updatedAt: now,
    });
  });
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(STAFF_ALICE_UID).get());
  await assertFails(unauthDb.collection("outlets").get());
  await assertFails(unauthDb.collection("modules").get());
  await assertFails(unauthDb.collection("system_settings").doc("theme_config").get());
  await assertFails(unauthDb.collection("users").doc(STAFF_ALICE_UID).set(staffPayload(STAFF_ALICE_UID)));
});

test("Bootstrapped OWNER can initialize self as OWNER, while normal user cannot self-register as OWNER or ADMIN", async () => {
  const oDb = ownerDb();
  await assertSucceeds(oDb.collection("users").doc(OWNER_UID).set(staffPayload(OWNER_UID, "OWNER", OWNER_EMAIL)));

  const aliceDb = testEnv.authenticatedContext(STAFF_ALICE_UID, { email: "alice@resto.id", email_verified: true }).firestore();
  await assertFails(aliceDb.collection("users").doc(STAFF_ALICE_UID).set(staffPayload(STAFF_ALICE_UID, "OWNER", "alice@resto.id")));
  await assertFails(aliceDb.collection("users").doc(STAFF_ALICE_UID).set(staffPayload(STAFF_ALICE_UID, "ADMIN", "alice@resto.id")));
  await assertSucceeds(aliceDb.collection("users").doc(STAFF_ALICE_UID).set(staffPayload(STAFF_ALICE_UID, "STAFF", "alice@resto.id")));
});

test("STAFF cannot escalate own role or accountStatus, nor read other users or audit logs or backups", async () => {
  await seedRolesAndUsers();
  const aliceDb = testEnv.authenticatedContext(STAFF_ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Allowed learning field update
  await assertSucceeds(
    aliceDb.collection("users").doc(STAFF_ALICE_UID).update({
      activeLevelId: "cook",
      xpPoints: 200,
      updatedAt: now,
    })
  );

  // Blocked privilege escalation
  await assertFails(
    aliceDb.collection("users").doc(STAFF_ALICE_UID).update({
      role: "OWNER",
      updatedAt: now,
    })
  );

  // Blocked ghost field
  await assertFails(
    aliceDb.collection("users").doc(STAFF_ALICE_UID).update({
      isAdmin: true,
      updatedAt: now,
    })
  );

  // Blocked reading other user, audit logs, backups
  await assertFails(aliceDb.collection("users").doc(ADMIN_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("audit_logs").get());
  await assertFails(aliceDb.collection("backups").get());
});

test("OWNER account CANNOT be deleted by Admin or Owner, and Admin cannot promote self or modify OWNER", async () => {
  await seedRolesAndUsers();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const oDb = ownerDb();
  const now = new Date(Date.now() - 1000);

  // Admin cannot delete OWNER
  await assertFails(adminDb.collection("users").doc(OWNER_UID).delete());
  // Owner cannot even delete OWNER
  await assertFails(oDb.collection("users").doc(OWNER_UID).delete());

  // Admin cannot modify OWNER
  await assertFails(
    adminDb.collection("users").doc(OWNER_UID).update({
      displayName: "Hacked",
      updatedAt: now,
    })
  );

  // Admin cannot create an OWNER user
  await assertFails(adminDb.collection("users").doc("new_owner").set(staffPayload("new_owner", "OWNER", "x@resto.id")));

  // Admin CAN delete STAFF
  await assertSucceeds(adminDb.collection("users").doc(STAFF_ALICE_UID).delete());
});

test("Owner Control Center CRUD works for Owner and respects granular RolePermissions for Admin/Manager", async () => {
  await seedRolesAndUsers();
  const oDb = ownerDb();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const mgrDb = testEnv.authenticatedContext(MANAGER_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Outlet CRUD: Owner & Admin succeed, Manager fails
  const outletData = {
    code: "JKS-02",
    name: "Outlet Kemang",
    city: "Jakarta Selatan",
    region: "Jabodetabek",
    managerTitle: "Store Manager",
    status: "ACTIVE",
    createdAt: now,
    updatedAt: now,
  };
  await assertSucceeds(oDb.collection("outlets").doc("outlet_kemang").set(outletData));
  await assertFails(mgrDb.collection("outlets").doc("outlet_mgr").set(outletData));
  await assertSucceeds(adminDb.collection("outlets").doc("outlet_admin").set(outletData));

  // Modules & Lessons CRUD: Manager has modulesCrud=true
  const modData = {
    levelId: "cook_helper",
    department: "Kitchen",
    moduleCode: "MOD-A1",
    title: "Cuci Tangan 6 Langkah",
    summary: "Prosedur sanitasi tangan staf dapur",
    whyItMatters: "Mencegah kontaminasi bakteri",
    howToDoIt: ["Basahi tangan", "Sabun 20 detik"],
    riskIfWrong: "Keracunan pangan",
    bpomOrSkkniRef: "BPOM CPPOB",
    status: "PUBLISHED",
    orderIndex: 1,
    createdAt: now,
    updatedAt: now,
  };
  await assertSucceeds(mgrDb.collection("modules").doc("mod_a1").set(modData));

  // Design & System Settings: Owner succeeds, Admin fails
  await assertFails(
    adminDb.collection("system_settings").doc("theme_config").set({
      settingType: "THEME_CONFIG",
      primaryPalette: "OCEAN",
      updatedBy: "Admin",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    oDb.collection("system_settings").doc("theme_config").set({
      settingType: "THEME_CONFIG",
      brandName: "RESTO LEARNING CENTER",
      primaryPalette: "OCEAN",
      cardRadiusDp: 24,
      darkModeDefault: false,
      updatedBy: "Owner",
      updatedAt: now,
    })
  );

  // Roles & Permissions: Owner can create custom role, Admin cannot
  const customRole = {
    roleKey: "AUDITOR",
    name: "Internal QA Auditor",
    description: "Audit keamanan pangan outlet",
    systemProtected: false,
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(adminDb.collection("roles").doc("AUDITOR").set(customRole));
  await assertSucceeds(oDb.collection("roles").doc("AUDITOR").set(customRole));
  await assertSucceeds(
    oDb.collection("permissions").doc("AUDITOR").set({
      roleKey: "AUDITOR",
      usersCrud: false,
      outletsCrud: false,
      modulesCrud: false,
      quizzesCrud: false,
      designConfig: false,
      rolesCrud: false,
      permissionsConfig: false,
      reportsView: true,
      backupRestore: false,
      systemSettings: false,
      auditLogView: true,
      updatedAt: now,
    })
  );

  // Immutable Audit Logs: Owner can create & read; nobody can update or delete
  await assertSucceeds(
    oDb.collection("audit_logs").doc("log_1").set({
      actorUid: OWNER_UID,
      actorName: "Ronald Owner",
      actorRole: "OWNER",
      actionType: "CREATE_ROLE",
      targetCollection: "roles",
      targetId: "AUDITOR",
      targetLabel: "Internal QA Auditor",
      riskLevel: "HIGH",
      details: "Membuat role AUDITOR",
      createdAt: now,
    })
  );
  await assertFails(oDb.collection("audit_logs").doc("log_1").update({ riskLevel: "LOW" }));
  await assertFails(oDb.collection("audit_logs").doc("log_1").delete());

  // Backups: Owner succeeds, Admin fails
  const backupPayload = {
    createdByUid: OWNER_UID,
    createdByName: "Ronald Owner",
    reason: "Pre-launch snapshot",
    summaryCounts: "outlets:1, modules:1",
    payloadJson: "{\"outlets\":[]}",
    createdAt: now,
  };
  await assertFails(adminDb.collection("backups").doc("bkp_1").set(backupPayload));
  await assertSucceeds(oDb.collection("backups").doc("bkp_1").set(backupPayload));
});

test("Staff subcollections & analytics mirrors (quiz_results, learning_progress) pass for owner and are readable by reportsView", async () => {
  await seedRolesAndUsers();
  const aliceDb = testEnv.authenticatedContext(STAFF_ALICE_UID).firestore();
  const mgrDb = testEnv.authenticatedContext(MANAGER_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(STAFF_ALICE_UID).collection("level_progress").doc("cook_helper").set({
      userId: STAFF_ALICE_UID,
      levelId: "cook_helper",
      preTestScore: 70,
      postTestScore: 90,
      hazardScore: 88,
      decisionScore: 92,
      simulationScore: 85,
      foodSafetyScore: 90,
      haccpScore: 80,
      fatTomScore: 85,
      completedModules: ["mod1"],
      completedSimulations: ["sim1"],
      weakCompetencies: [],
      certificateIssued: false,
      readinessStatus: "SIAP_OBSERVASI",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("quiz_results").doc("qr_1").set({
      userId: STAFF_ALICE_UID,
      userName: "Alice",
      outletId: "outlet_pusat",
      department: "Kitchen",
      levelId: "cook_helper",
      testType: "POST_TEST",
      scorePercent: 90,
      correctCount: 14,
      totalQuestions: 15,
      passed: true,
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("learning_progress").doc(`${STAFF_ALICE_UID}_cook_helper`).set({
      userId: STAFF_ALICE_UID,
      userName: "Alice",
      outletId: "outlet_pusat",
      department: "Kitchen",
      levelId: "cook_helper",
      completedModulesCount: 1,
      completedSimulationsCount: 1,
      preTestScore: 70,
      postTestScore: 90,
      readinessStatus: "SIAP_OBSERVASI",
      updatedAt: now,
    })
  );

  // Manager with reportsView can list analytics
  await assertSucceeds(mgrDb.collection("quiz_results").get());
  await assertSucceeds(mgrDb.collection("learning_progress").get());
});
