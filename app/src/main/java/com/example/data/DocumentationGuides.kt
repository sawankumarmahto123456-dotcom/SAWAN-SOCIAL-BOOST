package com.example.data

object DocumentationGuides {
    val firestoreRulesTemplate = """
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} { allow read, write: if false; }

    function isSignedIn() { return request.auth != null; }
    function isOwner(uid) { return isSignedIn() && request.auth.uid == uid; }
    function isAdmin() {
      return isSignedIn() &&
        exists(/databases/${'$'}(database)/documents/admin_users/${'$'}(request.auth.uid));
    }

    match /users/{userId} {
      allow get: if isOwner(userId) || isAdmin();
      allow list: if isAdmin();
      allow create: if isOwner(userId) &&
        request.resource.data.role == 'CREATOR' &&
        request.resource.data.accountStatus == 'ACTIVE';
      allow update: if (isOwner(userId) &&
        !request.resource.data.diff(resource.data).affectedKeys().hasAny(['role', 'accountStatus', 'referralCode'])) || isAdmin();
    }

    match /special_referral_codes/{code} {
      allow get, list: if isSignedIn();
      allow write: if isAdmin();
    }

    match /referrals/{referralId} {
      allow get, list: if isSignedIn() &&
        (resource.data.referrerUid == request.auth.uid || isAdmin());
      allow write: if false; // Written exclusively by Cloud Functions
    }

    match /campaigns/{campaignId} {
      allow get, list: if isSignedIn() &&
        (resource.data.status in ['APPROVED', 'ACTIVE'] || resource.data.ownerUid == request.auth.uid || isAdmin());
      allow create: if isSignedIn() &&
        request.resource.data.ownerUid == request.auth.uid &&
        request.resource.data.status in ['DRAFT', 'PENDING_REVIEW'];
      allow update: if (isSignedIn() && resource.data.ownerUid == request.auth.uid &&
        !request.resource.data.diff(resource.data).affectedKeys().hasAny(['status', 'clicksCount'])) || isAdmin();
    }

    match /wallets/{userId} {
      allow get: if isOwner(userId) || isAdmin();
      allow write: if false; // Immutable from client SDK; mutated only via Cloud Functions
    }

    match /transactions/{txId} {
      allow get, list: if isSignedIn() &&
        (resource.data.userId == request.auth.uid || isAdmin());
      allow write: if false;
    }

    match /reward_rules/{ruleKey} {
      allow get, list: if isSignedIn();
      allow write: if isAdmin();
    }

    match /notifications/{notifId} {
      allow get, list: if isSignedIn() && resource.data.userId == request.auth.uid;
      allow update: if isSignedIn() && resource.data.userId == request.auth.uid &&
        request.resource.data.diff(resource.data).affectedKeys().hasOnly(['isRead']);
    }

    match /reports/{reportId} {
      allow create: if isSignedIn() && request.resource.data.reporterUid == request.auth.uid;
      allow get, list, update: if isAdmin();
    }
  }
}
    """.trimIndent()

    val cloudFunctionsTemplate = """
// Firebase Cloud Functions (TypeScript) - Server-side Reward Ledger & Anti-Abuse
import * as functions from "firebase-functions";
import * as admin from "firebase-admin";
admin.initializeApp();
const db = admin.firestore();

export const verifyReferralAndCredit = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Sign in required");
  const referralId = String(data.referralId || "");
  return db.runTransaction(async (tx) => {
    const refDoc = await tx.get(db.collection("referrals").doc(referralId));
    if (!refDoc.exists) throw new functions.https.HttpsError("not-found", "Referral missing");
    const refData = refDoc.data()!;
    if (refData.status !== "PENDING") return { alreadyProcessed: true };
    if (refData.referrerUid === refData.referredUid) {
      throw new functions.https.HttpsError("permission-denied", "Self-referral blocked");
    }
    const ruleSnap = await tx.get(db.collection("reward_rules").doc("VERIFIED_REFERRAL_BONUS"));
    const points = ruleSnap.data()?.pointsValue ?? 10;

    tx.update(refDoc.ref, { status: "VERIFIED", verifiedAt: admin.firestore.FieldValue.serverTimestamp(), rewardPoints: points });
    if (refData.referrerUid !== "SYSTEM_TEAM") {
      tx.set(db.collection("wallets").doc(refData.referrerUid), {
        totalPoints: admin.firestore.FieldValue.increment(points),
        availablePoints: admin.firestore.FieldValue.increment(points),
        earnedPoints: admin.firestore.FieldValue.increment(points),
        updatedAt: admin.firestore.FieldValue.serverTimestamp()
      }, { merge: true });
    }
    return { credited: points };
  });
});
    """.trimIndent()

    val androidBuildAndPlayGuide = """
ANDROID PACKAGING, APK/AAB & PLAY STORE GUIDE
1. Application ID: com.aistudio.sawansocialboost.xkpqzr
2. Build Debug APK:
   ./gradlew :app:assembleDebug
   Output: app/build/outputs/apk/debug/app-debug.apk
3. Build Signed Release App Bundle (.aab) for Google Play:
   ./gradlew :app:bundleRelease
   Output: app/build/outputs/bundle/release/app-release.aab
4. Firebase Cloud Setup (Optional Sync):
   - Create a project in Firebase Console -> Enable Firestore, Auth, Cloud Functions, FCM.
   - Download google-services.json into app/google-services.json.
   - Deploy firestore.rules & Cloud Functions from the included templates.
5. Google Play Compliance Checklist:
   - App title <= 30 chars ("Sawan Social Boost"), no buzzwords or ALL CAPS.
   - Zero broad storage permissions (uses Android Photo Picker for profile photos).
   - No fake followers/likes/bots or password collection for social platforms.
   - Clear Privacy Policy, Terms & Conditions, and Report/Abuse controls in-app.
    """.trimIndent()
}
