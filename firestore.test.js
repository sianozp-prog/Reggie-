const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const FAN_ALICE = "alice_123";
const FAN_BOB = "bob_456";
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: "sianozp@gmail.com",
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_000", {
    email: "sianozp@gmail.com",
    email_verified: false,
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

test("Unauthenticated guests can read PUBLIC/ACTIVE editorial & community feeds, but cannot read private data or write anything", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const past = new Date(Date.now() - 10000);
    await db.collection("articles").doc("art_pub").set({
      title: "Matchday Preview",
      summary: "Chelsea face rivals at Stamford Bridge.",
      body: "Full tactical preview ahead of kickoff.",
      category: "NEWS",
      featured: true,
      demoData: false,
      visibility: "PUBLIC",
      authorId: ADMIN_UID,
      authorName: "ONLYCFC Desk",
      publishedAt: past,
      updatedAt: past,
    });
    await db.collection("communityPosts").doc("post_pub").set({
      authorId: FAN_ALICE,
      authorName: "Alice",
      title: "Matchday Lineup",
      body: "What midfield three starts tonight?",
      topicTag: "Tactics",
      likeCount: 0,
      commentCount: 0,
      status: "ACTIVE",
      demoData: false,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("communityPosts").doc("post_hidden").set({
      authorId: FAN_ALICE,
      authorName: "Alice",
      title: "Hidden Thread",
      body: "Moderated post",
      topicTag: "General",
      likeCount: 0,
      commentCount: 0,
      status: "HIDDEN",
      demoData: false,
      createdAt: past,
      updatedAt: past,
    });
  });

  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauth.collection("articles").where("visibility", "==", "PUBLIC").get());
  await assertSucceeds(unauth.collection("transfers").where("visibility", "==", "PUBLIC").get());
  await assertSucceeds(unauth.collection("polls").where("visibility", "==", "PUBLIC").get());
  await assertSucceeds(unauth.collection("communityPosts").where("status", "==", "ACTIVE").get());
  await assertSucceeds(unauth.collection("communityPosts").doc("post_pub").get());

  // Hidden / private collections and unfiltered lists are denied to guests
  await assertFails(unauth.collection("communityPosts").doc("post_hidden").get());
  await assertFails(unauth.collection("communityPosts").get());
  await assertFails(unauth.collection("users").doc(FAN_ALICE).get());
  await assertFails(unauth.collection("users").doc(FAN_ALICE).collection("bookmarks").get());
  await assertFails(unauth.collection("reports").get());
  await assertFails(unauth.collection("admins").doc(ADMIN_UID).get());
  await assertFails(unauth.collection("polls").doc("poll_1").collection("votes").get());

  // All guest writes are denied
  const now = new Date(Date.now() - 1000);
  await assertFails(
    unauth.collection("communityPosts").doc("guest_post").set({
      authorId: "guest",
      authorName: "Guest",
      title: "Blocked",
      body: "Should fail",
      topicTag: "General",
      likeCount: 0,
      commentCount: 0,
      status: "ACTIVE",
      demoData: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauth.collection("matchPredictions").doc("m1_guest").set({
      matchId: "m1",
      userId: "guest",
      userName: "Guest",
      homeGoals: 2,
      awayGoals: 0,
      visibility: "PUBLIC",
      updatedAt: now,
    })
  );
});

test("Users can create own fan profile, cannot self-escalate role, and cannot read other users' PII", async () => {
  const aliceDb = testEnv.authenticatedContext(FAN_ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(FAN_BOB).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(FAN_ALICE).set({
      userId: FAN_ALICE,
      displayName: "Alice Blue",
      email: "alice@example.com",
      role: "fan",
      notificationsEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cannot escalate to admin on create or update
  await assertFails(
    bobDb.collection("users").doc(FAN_BOB).set({
      userId: FAN_BOB,
      displayName: "Bob Escalate",
      role: "admin",
      notificationsEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(FAN_ALICE).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user PII read rejected
  await assertFails(bobDb.collection("users").doc(FAN_ALICE).get());
});

test("Spoofed unverified admin email is rejected; verified admin can publish articles and transfers", async () => {
  const spoofDb = spoofedAdminContext().firestore();
  const realAdminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(FAN_ALICE).firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    spoofDb.collection("articles").doc("art_1").set({
      title: "Spoofed News",
      summary: "Attempt",
      body: "Body text",
      category: "NEWS",
      featured: true,
      demoData: false,
      visibility: "PUBLIC",
      authorId: "spoof_000",
      authorName: "Spoof",
      publishedAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    realAdminDb.collection("articles").doc("art_1").set({
      title: "Cole Palmer Brace",
      summary: "Matchday review at Stamford Bridge.",
      body: "Full tactical breakdown of Chelsea's dominant display.",
      category: "MATCH_REPORT",
      featured: true,
      demoData: true,
      visibility: "PUBLIC",
      authorId: ADMIN_UID,
      authorName: "ONLYCFC Desk",
      publishedAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    realAdminDb.collection("articles").doc("art_injury").set({
      title: "Cobham Medical Bulletin",
      summary: "Reece James rejoins full grass training ahead of weekend clash.",
      body: "Chelsea medical staff confirmed full pitch progression.",
      category: "INJURY_UPDATE",
      featured: false,
      demoData: false,
      visibility: "PUBLIC",
      authorId: ADMIN_UID,
      authorName: "ONLYCFC Desk",
      sourceName: "Chelsea FC Medical Update",
      sourceUrl: "https://www.chelseafc.com",
      publishedAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    realAdminDb.collection("transfers").doc("tr_contract").set({
      playerName: "Cole Palmer",
      position: "Attacking Midfield",
      clubFrom: "Chelsea FC",
      clubTo: "Chelsea FC",
      direction: "INCOMING",
      dealType: "CONTRACT_UPDATE",
      status: "CONFIRMED",
      feeText: "Contract until 2033",
      sourceName: "Chelsea FC",
      publishedDateText: "Club Statement",
      summary: "Long-term contract extension confirmed.",
      visibility: "PUBLIC",
      demoData: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    realAdminDb.collection("playerStatOverrides").doc("palmer_20").set({
      playerId: "palmer_20",
      playerName: "Cole Palmer",
      shirtNumber: 20,
      position: "Attacking Midfield",
      nationality: "England",
      age: 24,
      appearances: 28,
      goals: 16,
      assists: 9,
      cleanSheets: 0,
      minutesPlayed: 2380,
      averageRating: 8.4,
      heightCm: 185,
      preferredFoot: "Left",
      contractUntil: "2033",
      starts: 27,
      expectedGoals: 13.4,
      expectedAssists: 8.1,
      passAccuracy: 86,
      tackles: 21,
      visibility: "PUBLIC",
      demoData: false,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("articles").where("visibility", "==", "PUBLIC").get()
  );
  // Unfiltered list rejected
  await assertFails(aliceDb.collection("articles").get());

  // Fan cannot write transfer rumours
  await assertFails(
    aliceDb.collection("transfers").doc("tr_1").set({
      playerName: "Fake Transfer",
      position: "Forward",
      clubFrom: "Club A",
      clubTo: "Chelsea",
      direction: "INCOMING",
      dealType: "PERMANENT",
      status: "CONFIRMED",
      feeText: "£50m",
      sourceName: "Fan",
      publishedDateText: "Today",
      summary: "Speculation",
      visibility: "PUBLIC",
      demoData: false,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Community posts, atomic likes, comments, and reports enforce ownership and query filters", async () => {
  const aliceDb = testEnv.authenticatedContext(FAN_ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(FAN_BOB).firestore();
  const realAdminDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("communityPosts").doc("post_1").set({
      authorId: FAN_ALICE,
      authorName: "Alice",
      title: "Matchday Lineup Thoughts",
      body: "Start Palmer and Neto on the right flank.",
      topicTag: "Tactics",
      likeCount: 0,
      commentCount: 0,
      status: "ACTIVE",
      demoData: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered community query succeeds; unfiltered fails
  await assertSucceeds(
    bobDb.collection("communityPosts").where("status", "==", "ACTIVE").get()
  );
  await assertFails(bobDb.collection("communityPosts").get());

  // Atomic like batch succeeds; standalone likeCount tampering fails
  await assertFails(
    bobDb.collection("communityPosts").doc("post_1").update({
      likeCount: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const batch = bobDb.batch();
  batch.set(
    bobDb.collection("users").doc(FAN_BOB).collection("likedPosts").doc("post_1"),
    { userId: FAN_BOB, postId: "post_1", likedAt: new Date(Date.now() - 500) }
  );
  batch.update(bobDb.collection("communityPosts").doc("post_1"), {
    likeCount: 1,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(batch.commit());

  // Bob comments & Alice posts a threaded reply with replyToAuthor
  await assertSucceeds(
    bobDb.collection("communityPosts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      authorId: FAN_BOB,
      authorName: "Bob",
      body: "Agreed, high press from minute one.",
      status: "ACTIVE",
      createdAt: new Date(Date.now() - 400),
    })
  );

  await assertSucceeds(
    aliceDb.collection("communityPosts").doc("post_1").collection("comments").doc("c_2").set({
      postId: "post_1",
      authorId: FAN_ALICE,
      authorName: "Alice",
      replyToAuthor: "Bob",
      body: "@Bob Totally agree with the midfield pivot.",
      status: "ACTIVE",
      createdAt: new Date(Date.now() - 350),
    })
  );

  // Overlong replyToAuthor rejected
  await assertFails(
    aliceDb.collection("communityPosts").doc("post_1").collection("comments").doc("c_bad").set({
      postId: "post_1",
      authorId: FAN_ALICE,
      authorName: "Alice",
      replyToAuthor: "A".repeat(65),
      body: "Invalid reply target",
      status: "ACTIVE",
      createdAt: new Date(Date.now() - 340),
    })
  );

  // Fan cannot moderate comment status; verified admin can
  await assertFails(
    aliceDb.collection("communityPosts").doc("post_1").collection("comments").doc("c_1").update({
      status: "HIDDEN",
    })
  );
  await assertSucceeds(
    realAdminDb.collection("communityPosts").doc("post_1").collection("comments").doc("c_1").update({
      status: "HIDDEN",
    })
  );

  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      reporterId: FAN_ALICE,
      targetType: "COMMENT",
      targetId: "c_1",
      parentPostId: "post_1",
      targetSnippet: "Agreed, high press",
      reason: "Test moderation report",
      status: "OPEN",
      createdAt: new Date(Date.now() - 300),
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Bob cannot read Alice's report; admin can
  await assertFails(bobDb.collection("reports").doc("rep_1").get());
  await assertSucceeds(realAdminDb.collection("reports").doc("rep_1").get());
});

test("Polls enforce single vote per user atomically", async () => {
  const realAdminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(FAN_ALICE).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    realAdminDb.collection("polls").doc("poll_1").set({
      question: "MOTM vs Spurs?",
      options: ["Cole Palmer", "Moises Caicedo", "Enzo Fernandez"],
      optionCounts: [0, 0, 0],
      totalVotes: 0,
      active: true,
      demoData: true,
      visibility: "PUBLIC",
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  const voteBatch = aliceDb.batch();
  voteBatch.set(
    aliceDb.collection("polls").doc("poll_1").collection("votes").doc(FAN_ALICE),
    { userId: FAN_ALICE, pollId: "poll_1", selectedIndex: 0, votedAt: new Date(Date.now() - 500) }
  );
  voteBatch.update(aliceDb.collection("polls").doc("poll_1"), {
    optionCounts: [1, 0, 0],
    totalVotes: 1,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(voteBatch.commit());

  // Second vote by Alice fails
  const secondBatch = aliceDb.batch();
  secondBatch.set(
    aliceDb.collection("polls").doc("poll_1").collection("votes").doc(FAN_ALICE),
    { userId: FAN_ALICE, pollId: "poll_1", selectedIndex: 1, votedAt: new Date(Date.now() - 200) }
  );
  secondBatch.update(aliceDb.collection("polls").doc("poll_1"), {
    optionCounts: [1, 1, 0],
    totalVotes: 2,
    updatedAt: new Date(Date.now() - 200),
  });
  await assertFails(secondBatch.commit());
});
