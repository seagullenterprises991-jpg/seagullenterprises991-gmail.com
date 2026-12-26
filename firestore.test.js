const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_EMAIL = "seagullenterprises991@gmail.com";
const ADMIN_UID = "admin_owner_1";
const EMP1_UID = "emp_field_1";
const EMP2_UID = "emp_field_2";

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

function adminCtx() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function empCtx(uid, email = "emp1@example.com") {
  return testEnv.authenticatedContext(uid, {
    email,
    email_verified: true,
  });
}

test("Unauthenticated users are denied everywhere", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("customers").get());
  await assertFails(db.collection("marketing_visits").get());
  await assertFails(db.collection("company_config").doc("main").get());
});

test("Email spoofing with email_verified=false is denied admin access", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofDb.collection("customers").get());
  await assertFails(spoofDb.collection("audit_logs").get());
});

test("Admin can configure company draft and read all collections", async () => {
  const db = adminCtx().firestore();
  const now = new Date(Date.now() - 1000);
  await assertSucceeds(db.collection("company_config").doc("main").set({
    companyName: "SEAGULL ENTERPRISES PRIVATE FINANCE",
    publicName: "SANTOSH . S. HARCHANDE",
    contact: "9867365562",
    setupCompleted: true,
    agreementDraftTitle: "Vehicle Agreement",
    agreementDraftBody: "Agreement between {CUSTOMER_NAME} ({MOBILE}) on {AGREEMENT_DATE} for {VEHICLE_NUMBER}.",
    updatedByUid: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  }));
  await assertSucceeds(db.collection("company_config").doc("main").update({
    agreementDraftBody: "Updated draft for {CUSTOMER_NAME}",
    updatedByUid: ADMIN_UID,
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertSucceeds(db.collection("customers").get());
});

test("Employee cannot edit master agreement draft or elevate role", async () => {
  const now = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("company_config").doc("main").set({
      companyName: "SEAGULL ENTERPRISES PRIVATE FINANCE",
      publicName: "SANTOSH . S. HARCHANDE",
      contact: "9867365562",
      setupCompleted: true,
      agreementDraftTitle: "Master Draft",
      agreementDraftBody: "Original text",
      updatedByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    });
  });

  const db = empCtx(EMP1_UID).firestore();
  await assertFails(db.collection("company_config").doc("main").update({
    agreementDraftBody: "Tampered text",
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertFails(db.collection("users").doc(EMP1_UID).set({
    userId: EMP1_UID,
    email: "emp1@example.com",
    fullName: "Self Admin",
    phone: "9999999999",
    role: "ADMIN_OWNER",
    designation: "Owner",
    active: true,
    canGenerateAgreement: true,
    canEditVisits: true,
    canViewAllCustomers: true,
    createdAt: now,
    updatedAt: now,
  }));
});

test("Customer isolation: employee sees only own, admin sees all", async () => {
  const now = new Date(Date.now() - 2000);
  const emp1Db = empCtx(EMP1_UID).firestore();
  const emp2Db = empCtx(EMP2_UID, "emp2@example.com").firestore();
  const adminDb = adminCtx().firestore();

  await assertSucceeds(emp1Db.collection("customers").doc("cust_1").set({
    fullName: "Rajesh Patil",
    mobile: "9876543210",
    address: "Thane",
    vehicleNumber: "MH04AB1234",
    vehicleDetails: "Honda Activa",
    financeCategory: "VEHICLE_MORTGAGE",
    notes: "KYC checked",
    createdByUid: EMP1_UID,
    createdByName: "Emp One",
    createdAt: now,
    updatedAt: now,
  }));

  await assertFails(emp1Db.collection("customers").get());
  await assertSucceeds(emp1Db.collection("customers").where("createdByUid", "==", EMP1_UID).get());
  await assertFails(emp2Db.collection("customers").doc("cust_1").get());
  await assertSucceeds(adminDb.collection("customers").doc("cust_1").get());
});

test("Marketing visit: employee can add own visit and admin sees all", async () => {
  const now = new Date(Date.now() - 2000);
  const emp1Db = empCtx(EMP1_UID).firestore();
  const emp2Db = empCtx(EMP2_UID, "emp2@example.com").firestore();
  const adminDb = adminCtx().firestore();

  await assertSucceeds(emp1Db.collection("marketing_visits").doc("visit_1").set({
    shopName: "Shree Auto Garage",
    contactPerson: "Suresh",
    mobile: "9811122233",
    mobileConsent: true,
    area: "Kalyan",
    address: "Station Road",
    visitDate: "2026-12-25",
    monthKey: "2026-12",
    visitTimeLabel: "10:30 AM",
    purpose: "Vehicle finance intro",
    discussionNotes: "Asked to follow up",
    followUpRequired: true,
    followUpDate: "2026-12-28",
    photoBase64: "",
    optionalLocation: "",
    employeeUid: EMP1_UID,
    employeeName: "Emp One",
    createdAt: now,
    updatedAt: now,
  }));

  await assertFails(emp2Db.collection("marketing_visits").doc("visit_1").get());
  await assertSucceeds(emp1Db.collection("marketing_visits").where("employeeUid", "==", EMP1_UID).get());
  await assertSucceeds(adminDb.collection("marketing_visits").get());
});

test("Attendance: duplicate/invalid status rejected; employee checks IN then OUT", async () => {
  const now = new Date(Date.now() - 2000);
  const emp1Db = empCtx(EMP1_UID).firestore();
  const docRef = emp1Db.collection("attendance").doc(`${EMP1_UID}_2026-12-25`);

  await assertSucceeds(docRef.set({
    employeeUid: EMP1_UID,
    employeeName: "Emp One",
    dateKey: "2026-12-25",
    monthKey: "2026-12",
    checkInTime: now,
    checkInLabel: "09:15 AM",
    checkOutLabel: "",
    workingMinutes: 0,
    lateArrival: false,
    status: "PRESENT",
    correctionNote: "",
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(docRef.update({
    checkOutTime: new Date(Date.now() - 500),
    checkOutLabel: "06:15 PM",
    workingMinutes: 540,
    status: "COMPLETED",
    updatedAt: new Date(Date.now() - 500),
  }));

  // Cannot check OUT a second time as employee
  await assertFails(docRef.update({
    checkOutLabel: "07:00 PM",
    workingMinutes: 585,
    status: "COMPLETED",
    updatedAt: new Date(Date.now() - 200),
  }));
});

test("Payment: employee creates PENDING only; admin verifies", async () => {
  const now = new Date(Date.now() - 2000);
  const emp1Db = empCtx(EMP1_UID).firestore();
  const adminDb = adminCtx().firestore();

  await assertFails(emp1Db.collection("payments").doc("pay_bad").set({
    customerId: "cust_1",
    customerName: "Rajesh",
    mobile: "9876543210",
    amountReceived: 5000,
    paymentDate: "2026-12-25",
    paymentMode: "CASH",
    referenceNumber: "R1",
    notes: "",
    verificationStatus: "VERIFIED",
    verifiedByUid: EMP1_UID,
    verifiedByName: "Emp One",
    createdByUid: EMP1_UID,
    createdByName: "Emp One",
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(emp1Db.collection("payments").doc("pay_1").set({
    customerId: "cust_1",
    customerName: "Rajesh",
    mobile: "9876543210",
    amountReceived: 5000,
    paymentDate: "2026-12-25",
    paymentMode: "UPI",
    referenceNumber: "UPI123",
    notes: "Receipt issued",
    verificationStatus: "PENDING",
    verifiedByUid: "",
    verifiedByName: "",
    createdByUid: EMP1_UID,
    createdByName: "Emp One",
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(adminDb.collection("payments").doc("pay_1").update({
    verificationStatus: "VERIFIED",
    verifiedByUid: ADMIN_UID,
    verifiedByName: "Owner Admin",
    updatedAt: new Date(Date.now() - 500),
  }));
});

test("Audit logs are strictly append-only", async () => {
  const now = new Date(Date.now() - 2000);
  const adminDb = adminCtx().firestore();
  await assertSucceeds(adminDb.collection("audit_logs").doc("log_1").set({
    action: "EDIT_CUSTOMER",
    entityType: "CUSTOMER",
    entityId: "cust_1",
    summary: "Updated mobile",
    performedByUid: ADMIN_UID,
    performedByName: "Owner",
    dateLabel: "2026-12-25",
    timeLabel: "11:00 AM",
    createdAt: now,
  }));
  await assertFails(adminDb.collection("audit_logs").doc("log_1").update({ summary: "Tampered" }));
  await assertFails(adminDb.collection("audit_logs").doc("log_1").delete());
});
