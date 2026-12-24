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

test("Unauthenticated user: cannot read or write any Nexus collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").set({
      userId: ALICE_UID,
      workspaceId: "ws1",
      title: "Unauthorized",
      skillTag: "Kotlin",
      status: "TODO",
      assigneeName: "Aarav",
      assigneeAvatarKey: "aarav",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated user: can create and update own profile, rejects cross-user and ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Aarav Sharma",
      college: "CHARUSAT",
      batchYear: "2027",
      degree: "B.Tech CSE '27",
      headline: "Aspiring Android & ML Engineer",
      level: 5,
      levelTitle: "Builder",
      streakDays: 9,
      contributions90d: 48,
      avatarKey: "aarav",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update preserves createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      headline: "Android & Compose Lead",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow update with ghost field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or modify Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated user: tasks CRUD, status updates, and ID rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set({
      userId: ALICE_UID,
      workspaceId: "krishimitra_ai",
      title: "Offline Room cache sync",
      skillTag: "Kotlin",
      status: "TODO",
      assigneeName: "Aarav",
      assigneeAvatarKey: "aarav",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Status update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      status: "DONE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId `id` field in payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_2").set({
      id: "task_2",
      userId: ALICE_UID,
      workspaceId: "krishimitra_ai",
      title: "Bad payload",
      skillTag: "Kotlin",
      status: "TODO",
      assigneeName: "Aarav",
      assigneeAvatarKey: "aarav",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Empty or unfiltered subcollection list succeeds for owner, fails for other user
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );
});

test("Authenticated user: explore projects, mentors, chat messages, peer ratings, and workspace lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Explore project create & join request update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("explore_projects").doc("proj_1").set({
      userId: ALICE_UID,
      title: "SwasthyaSync",
      category: "Hackathon",
      eventLabel: "Smart India Hackathon '26",
      filledSlots: 2,
      totalSlots: 4,
      openRoles: ["Android Dev", "UI/UX Designer"],
      matchedSkills: ["Kotlin", "UI Design"],
      aiPick: true,
      summary: "Rural clinic offline triage app.",
      joinStatus: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("explore_projects").doc("proj_1").update({
      joinStatus: "REQUESTED",
      requestedRole: "Android Dev",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Team message create succeeds, update fails (immutable messages)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("team_messages").doc("msg_1").set({
      userId: ALICE_UID,
      workspaceId: "krishimitra_ai",
      senderName: "Aarav",
      senderAvatarKey: "aarav",
      outgoing: true,
      body: "Nice work shipping that!",
      timeLabel: "10:16 AM",
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("team_messages").doc("msg_1").update({
      body: "Edited",
    })
  );

  // Peer rating validation bounds (1..5 and anonymousConfirmed == true)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("peer_ratings").doc("rate_1").set({
      userId: ALICE_UID,
      workspaceId: "krishimitra_ai",
      teammateName: "Priya",
      skillUtilization: 4,
      teamwork: 5,
      performance: 4,
      anonymousConfirmed: true,
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("peer_ratings").doc("rate_bad").set({
      userId: ALICE_UID,
      workspaceId: "krishimitra_ai",
      teammateName: "Priya",
      skillUtilization: 6,
      teamwork: 5,
      performance: 4,
      anonymousConfirmed: true,
      createdAt: now,
    })
  );

  // Mentor request update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mentors").doc("mentor_1").set({
      userId: ALICE_UID,
      name: "Ananya Deshmukh",
      roleAndOrg: "Staff Android Engineer • Razorpay",
      avatarKey: "ananya",
      topics: ["Android Systems", "Jetpack Compose"],
      verified: true,
      requestStatus: "NONE",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mentors").doc("mentor_1").update({
      requestStatus: "PENDING",
      requestProjectName: "KrishiMitra AI",
      requestNote: "Need architecture review.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Workspace terminal state locking
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workspaces").doc("ws_1").set({
      userId: ALICE_UID,
      title: "KrishiMitra AI",
      statusLabel: "Team Formed (4/4)",
      brief: "Offline crop disease app.",
      filledSlots: 4,
      totalSlots: 4,
      wrappedUp: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workspaces").doc("ws_1").update({
      wrappedUp: true,
      statusLabel: "Completed (4/4)",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("workspaces").doc("ws_1").update({
      brief: "Should fail after wrap-up",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Authenticated user: team join_requests review, immutability, validation, and isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("join_requests").doc("req_1").set({
      userId: ALICE_UID,
      projectId: "proj_swasthyasync",
      projectTitle: "SwasthyaSync",
      applicantName: "Priya Patel",
      applicantDegree: "B.Tech IT '27 • CHARUSAT",
      applicantAvatarKey: "priya",
      requestedRole: "UI/UX Designer",
      matchedSkills: ["Figma", "UI Systems"],
      pitchNote: "Designed bilingual clinic flows.",
      verified: true,
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner list & status update succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("join_requests").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("join_requests").doc("req_1").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid status fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("join_requests").doc("req_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Mutating immutable projectId fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("join_requests").doc("req_1").update({
      projectId: "other_project",
      status: "DECLINED",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Reject @DocumentId `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("join_requests").doc("req_bad").set({
      id: "req_bad",
      userId: ALICE_UID,
      projectId: "proj_swasthyasync",
      projectTitle: "SwasthyaSync",
      applicantName: "Priya Patel",
      applicantDegree: "B.Tech IT '27 • CHARUSAT",
      applicantAvatarKey: "priya",
      requestedRole: "UI/UX Designer",
      matchedSkills: ["Figma"],
      verified: true,
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user and unauthenticated access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("join_requests").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("join_requests").doc("req_1").update({
      status: "DECLINED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("join_requests").get());
});

test("Authenticated user: mentor role profile fields and mentor_review_requests rules", async () => {
  const mentorUid = "mentor_ananya";
  const mentorDb = testEnv.authenticatedContext(mentorUid).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  // Mentor profile create succeeds with role-specific optional fields
  await assertSucceeds(
    mentorDb.collection("users").doc(mentorUid).set({
      userId: mentorUid,
      fullName: "Ananya Deshmukh",
      college: "Razorpay",
      batchYear: "2026",
      degree: "Mentor • Razorpay",
      headline: "Staff Android Engineer • Razorpay",
      accountRole: "MENTOR",
      mentorRoleTitle: "Staff Android Engineer",
      mentorOrganization: "Razorpay",
      mentorTopics: ["Android Systems", "Jetpack Compose"],
      level: 8,
      levelTitle: "Mentor",
      streakDays: 14,
      contributions90d: 62,
      avatarKey: "ananya",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid accountRole fails
  await assertFails(
    mentorDb.collection("users").doc(mentorUid).update({
      accountRole: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid mentor profile update succeeds
  await assertSucceeds(
    mentorDb.collection("users").doc(mentorUid).update({
      mentorRoleTitle: "Principal Android Engineer",
      mentorTopics: ["Android Systems", "Architecture", "Compose"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Create mentor review request
  await assertSucceeds(
    mentorDb.collection("users").doc(mentorUid).collection("mentor_review_requests").doc("mreq_1").set({
      userId: mentorUid,
      studentName: "Aarav Sharma",
      studentDegree: "B.Tech CSE '27 • CHARUSAT",
      studentAvatarKey: "aarav",
      projectTitle: "KrishiMitra AI",
      category: "Hackathon",
      requestNote: "Need feedback on offline sync & CameraX architecture.",
      focusAreas: ["Architecture", "Offline Sync"],
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner list & status/feedback update succeed
  await assertSucceeds(
    mentorDb.collection("users").doc(mentorUid).collection("mentor_review_requests").get()
  );
  await assertSucceeds(
    mentorDb.collection("users").doc(mentorUid).collection("mentor_review_requests").doc("mreq_1").update({
      status: "COMPLETED",
      mentorFeedback: "Great modular separation. Add retry backoff to sync queue.",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Invalid status fails
  await assertFails(
    mentorDb.collection("users").doc(mentorUid).collection("mentor_review_requests").doc("mreq_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Mutating immutable projectTitle or createdAt fails
  await assertFails(
    mentorDb.collection("users").doc(mentorUid).collection("mentor_review_requests").doc("mreq_1").update({
      projectTitle: "Changed Title",
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 250),
    })
  );
  await assertFails(
    mentorDb.collection("users").doc(mentorUid).collection("mentor_review_requests").doc("mreq_1").update({
      createdAt: new Date(Date.now() - 5000),
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 250),
    })
  );

  // Reject @DocumentId `id` field
  await assertFails(
    mentorDb.collection("users").doc(mentorUid).collection("mentor_review_requests").doc("mreq_bad").set({
      id: "mreq_bad",
      userId: mentorUid,
      studentName: "Aarav Sharma",
      studentDegree: "B.Tech CSE '27",
      studentAvatarKey: "aarav",
      projectTitle: "Test Project",
      category: "Academic",
      focusAreas: ["Architecture"],
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user and unauthenticated access denied
  await assertFails(bobDb.collection("users").doc(mentorUid).collection("mentor_review_requests").get());
  await assertFails(
    bobDb.collection("users").doc(mentorUid).collection("mentor_review_requests").doc("mreq_1").update({
      status: "DECLINED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(unauthDb.collection("users").doc(mentorUid).collection("mentor_review_requests").get());
});
