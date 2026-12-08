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
const ADMIN_EMAIL = "Smayaz14Nov@gmail.com";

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

function pastDate(msOffset = 1000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("leaderboard").where("publicProfile", "==", true).get());
  await assertFails(unauthDb.collection("custom_quizzes").where("published", "==", true).get());
  await assertFails(unauthDb.collection("challenge_rooms").where("joinable", "==", true).get());
  await assertFails(unauthDb.collection("categories").where("active", "==", true).get());
});

test("User profile creation, partial updates, and PII isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Alice",
      email: "alice@example.com",
      xp: 0,
      weeklyXp: 0,
      monthlyXp: 0,
      level: 1,
      totalQuizzes: 0,
      totalCorrect: 0,
      totalAnswered: 0,
      currentStreak: 0,
      longestStreak: 0,
      unlockedBadges: [],
      favoriteCategories: ["general_knowledge"],
      friendUids: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 250,
      weeklyXp: 250,
      monthlyXp: 250,
      level: 2,
      totalQuizzes: 1,
      totalCorrect: 8,
      totalAnswered: 10,
      currentStreak: 1,
      longestStreak: 1,
      unlockedBadges: ["first_victory"],
      updatedAt: pastDate(500),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );

  // Cross-user PII read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ xp: 99999, updatedAt: pastDate(100) }));
  await assertFails(bobDb.collection("users").get());
});

test("User quiz history subcollection ownership and validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_history").doc("attempt_1").set({
      userId: ALICE_UID,
      quizId: "quick_play",
      quizTitle: "Quick Play Mix",
      categoryId: "general_knowledge",
      gameMode: "QUICK_PLAY",
      difficulty: "Medium",
      score: 800,
      totalQuestions: 10,
      correctCount: 8,
      xpEarned: 180,
      timeTakenSec: 65,
      completed: true,
      createdAt: pastDate(1000),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("quiz_history").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quiz_history").get());
});

test("Leaderboard publicProfile query alignment and anti-spoofing", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Alice",
      xp: 500,
      weeklyXp: 200,
      monthlyXp: 500,
      level: 3,
      currentStreak: 2,
      totalQuizzes: 5,
      publicProfile: true,
      updatedAt: pastDate(1000),
    })
  );

  // Filtered query succeeds
  await assertSucceeds(bobDb.collection("leaderboard").where("publicProfile", "==", true).get());
  // Unfiltered list fails
  await assertFails(bobDb.collection("leaderboard").get());
  // Bob cannot overwrite Alice's leaderboard record
  await assertFails(bobDb.collection("leaderboard").doc(ALICE_UID).update({ xp: 10, updatedAt: pastDate(500) }));
});

test("Custom quizzes: user AI quiz creation and admin-only official flag", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false }).firestore();

  const sampleQuestions = [
    {
      id: "q1",
      prompt: "What is H2O?",
      options: ["Water", "Helium", "Oxygen", "Hydrogen"],
      correctIndex: 0,
      explanation: "Water is H2O.",
      hint: "You drink it.",
      categoryId: "science_tech",
      difficulty: "Easy",
    },
  ];

  // Alice cannot create an official quiz
  await assertFails(
    aliceDb.collection("custom_quizzes").doc("quiz_spoof").set({
      creatorId: ALICE_UID,
      title: "Fake Official",
      description: "Desc",
      categoryId: "science_tech",
      difficulty: "Easy",
      official: true,
      published: true,
      questionCount: 1,
      questions: sampleQuestions,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Spoofed unverified admin email cannot create official quiz
  await assertFails(
    spoofAdminDb.collection("custom_quizzes").doc("quiz_spoof_2").set({
      creatorId: "spoof_1",
      title: "Spoof Official",
      description: "Desc",
      categoryId: "science_tech",
      difficulty: "Easy",
      official: true,
      published: true,
      questionCount: 1,
      questions: sampleQuestions,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Alice can create her own AI/custom quiz with official: false
  await assertSucceeds(
    aliceDb.collection("custom_quizzes").doc("quiz_alice_1").set({
      creatorId: ALICE_UID,
      title: "Space Exploration",
      description: "AI generated quiz",
      categoryId: "science_tech",
      difficulty: "Medium",
      official: false,
      published: true,
      questionCount: 1,
      questions: sampleQuestions,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Verified admin can create official quiz
  await assertSucceeds(
    adminDb.collection("custom_quizzes").doc("quiz_official_1").set({
      creatorId: "admin_1",
      title: "Official Science",
      description: "Curated",
      categoryId: "science_tech",
      difficulty: "Hard",
      official: true,
      published: true,
      questionCount: 1,
      questions: sampleQuestions,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  await assertSucceeds(aliceDb.collection("custom_quizzes").where("published", "==", true).get());
});

test("Challenge rooms: create, join, score update, and terminal state lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();

  const sampleQuestions = [
    {
      id: "q1",
      prompt: "Capital of France?",
      options: ["Paris", "London", "Rome", "Berlin"],
      correctIndex: 0,
      explanation: "Paris is the capital.",
      hint: "City of Light",
      categoryId: "geography",
      difficulty: "Easy",
    },
  ];

  // Host Alice creates waiting room
  await assertSucceeds(
    aliceDb.collection("challenge_rooms").doc("FK9X2A").set({
      hostId: ALICE_UID,
      hostName: "Alice",
      memberUids: [ALICE_UID],
      mode: "FRIEND_CHALLENGE",
      categoryId: "geography",
      difficulty: "Easy",
      status: "WAITING",
      hostScore: 0,
      guestScore: 0,
      hostFinished: false,
      guestFinished: false,
      joinable: true,
      questions: sampleQuestions,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  // Bob joins waiting room
  await assertSucceeds(
    bobDb.collection("challenge_rooms").doc("FK9X2A").update({
      guestId: BOB_UID,
      guestName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      status: "ACTIVE",
      joinable: false,
      updatedAt: pastDate(3000),
    })
  );

  // Non-member Charlie cannot read or update active room
  await assertFails(charlieDb.collection("challenge_rooms").doc("FK9X2A").get());
  await assertFails(
    charlieDb.collection("challenge_rooms").doc("FK9X2A").update({
      guestScore: 999,
      updatedAt: pastDate(1000),
    })
  );

  // Alice finishes and locks room as FINISHED
  await assertSucceeds(
    aliceDb.collection("challenge_rooms").doc("FK9X2A").update({
      hostScore: 500,
      hostFinished: true,
      status: "FINISHED",
      updatedAt: pastDate(1000),
    })
  );

  // Subsequent updates to FINISHED room are blocked (Terminal State Lock)
  await assertFails(
    bobDb.collection("challenge_rooms").doc("FK9X2A").update({
      guestScore: 600,
      updatedAt: pastDate(500),
    })
  );
});

test("Reported questions and Admin category management", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await assertSucceeds(
    aliceDb.collection("reported_questions").doc("rep_1").set({
      reporterId: ALICE_UID,
      reporterName: "Alice",
      questionId: "q_99",
      questionPrompt: "Unclear question?",
      quizTitle: "History Mix",
      reason: "Outdated answer key",
      status: "OPEN",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Non-admin cannot resolve report or create category
  await assertFails(
    aliceDb.collection("reported_questions").doc("rep_1").update({
      status: "RESOLVED",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("categories").doc("cat_custom").set({
      name: "Astronomy",
      description: "Stars and galaxies",
      iconKey: "star",
      accentHex: "#8B5CF6",
      active: true,
      updatedBy: ALICE_UID,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Admin can resolve report and manage categories
  await assertSucceeds(
    adminDb.collection("reported_questions").doc("rep_1").update({
      status: "RESOLVED",
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    adminDb.collection("categories").doc("cat_custom").set({
      name: "Astronomy",
      description: "Stars and galaxies",
      iconKey: "star",
      accentHex: "#7386B8",
      active: true,
      updatedBy: "admin_1",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );
});

test("Quiz Creator: drafts, ownership, private publish via share link, and analytics", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();

  const created = pastDate(5000);
  const sampleQuestions = [
    {
      id: "q1",
      prompt: "Select prime numbers",
      options: ["2", "3", "4", "6"],
      correctIndex: 0,
      correctIndices: [0, 1],
      questionType: "MULTIPLE_SELECT",
      points: 150,
      timerSec: 25,
      explanation: "2 and 3 are prime.",
      hint: "Divisible by 1 and itself.",
      categoryId: "mathematics",
      difficulty: "Medium",
    },
  ];

  // Alice saves a DRAFT quiz
  await assertSucceeds(
    aliceDb.collection("custom_quizzes").doc("qz_draft_1").set({
      creatorId: ALICE_UID,
      creatorName: "Alice",
      title: "Number Theory Draft",
      description: "Work in progress",
      categoryId: "mathematics",
      difficulty: "Medium",
      tags: ["math", "primes"],
      estimatedDurationMin: 5,
      status: "DRAFT",
      visibility: "PRIVATE",
      shareCode: "FKDRAFT1",
      language: "English",
      targetAudience: "Students",
      official: false,
      published: false,
      questionCount: 1,
      questions: sampleQuestions,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob cannot read or edit Alice's draft
  await assertFails(bobDb.collection("custom_quizzes").doc("qz_draft_1").get());
  await assertFails(
    bobDb.collection("custom_quizzes").doc("qz_draft_1").update({
      title: "Hijacked",
      updatedAt: pastDate(100),
    })
  );

  // Alice edits and publishes as PRIVATE (unlisted via link)
  await assertSucceeds(
    aliceDb.collection("custom_quizzes").doc("qz_draft_1").update({
      title: "Number Theory Live",
      status: "PUBLISHED",
      visibility: "PRIVATE",
      published: false,
      updatedAt: pastDate(1000),
    })
  );

  // Alice registers share link
  await assertSucceeds(
    aliceDb.collection("quiz_links").doc("FKDRAFT1").set({
      shareCode: "FKDRAFT1",
      quizId: "qz_draft_1",
      creatorId: ALICE_UID,
      title: "Number Theory Live",
      active: true,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Bob can resolve share link and get PRIVATE published quiz directly, but it won't show in public list
  await assertSucceeds(bobDb.collection("quiz_links").doc("FKDRAFT1").get());
  await assertSucceeds(bobDb.collection("custom_quizzes").doc("qz_draft_1").get());
  await assertFails(bobDb.collection("custom_quizzes").where("creatorId", "==", ALICE_UID).get());

  // Bob submits an analytics attempt for Alice's quiz
  await assertSucceeds(
    bobDb.collection("quiz_attempts").doc("qa_1").set({
      quizId: "qz_draft_1",
      quizCreatorId: ALICE_UID,
      userId: BOB_UID,
      username: "Bob",
      scorePercent: 100,
      scorePoints: 150,
      correctCount: 1,
      totalQuestions: 1,
      timeTakenSec: 12,
      questionResults: [{ questionId: "q1", prompt: "Select prime numbers", correct: true }],
      createdAt: pastDate(500),
    })
  );

  // Alice can read attempts on her quiz; Charlie cannot
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();
  await assertSucceeds(aliceDb.collection("quiz_attempts").where("quizCreatorId", "==", ALICE_UID).get());
  await assertFails(charlieDb.collection("quiz_attempts").where("quizCreatorId", "==", ALICE_UID).get());

  // Admin can edit or delete Alice's quiz
  await assertSucceeds(
    adminDb.collection("custom_quizzes").doc("qz_draft_1").update({
      status: "ARCHIVED",
      published: false,
      updatedAt: pastDate(200),
    })
  );
});

