#!/usr/bin/env node
/**
 * ONE-TIME LOCAL BACKFILL SCRIPT (Spark Free Plan Compatible — $0)
 *
 * Populates `registered_emails/{sha256(lowercase email)}` from existing MedMate
 * Firestore profiles in `users` and `users_by_email` so old users who forgot
 * their password can use Forgot Password immediately without needing to sign in once.
 *
 * Intentionally does NOT read raw Firebase Auth users, so orphan Auth records
 * without a real MedMate Firestore profile stay blocked.
 *
 * Usage (Windows PowerShell):
 *   1. Download a Firebase Admin service account JSON from:
 *      Firebase Console -> Project Settings -> Service accounts -> Generate new private key
 *   2. Save it OUTSIDE the repo (or anywhere matching *-firebase-adminsdk-*.json)
 *   3. Install dependencies once:
 *        cd functions; npm install; cd ..
 *   4. Preview counts first (no writes):
 *        $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\path\to\key.json"
 *        node functions/scripts/backfill-registered-emails.js --dry-run
 *   5. Run the actual backfill:
 *        node functions/scripts/backfill-registered-emails.js
 *   6. Delete the downloaded service account JSON key file when finished.
 */

const crypto = require("crypto");
const fs = require("fs");
const path = require("path");

const REGISTERED_EMAILS_COLLECTION = "registered_emails";
const BATCH_LIMIT = 400;
const DRY_RUN = process.argv.includes("--dry-run");

function normalizeEmail(raw) {
  if (typeof raw !== "string") return null;
  const clean = raw.trim().toLowerCase();
  if (clean.length < 3 || clean.length > 254 || !clean.includes("@")) {
    return null;
  }
  return clean;
}

function hashEmailForIndex(email) {
  return crypto
    .createHash("sha256")
    .update(email, "utf8")
    .digest("hex")
    .toLowerCase();
}

function loadFirebaseAdmin() {
  try {
    return {
      app: require("firebase-admin/app"),
      firestore: require("firebase-admin/firestore"),
    };
  } catch (err) {
    console.error(
      "firebase-admin is not installed yet. Run:\n  cd functions; npm install; cd .."
    );
    process.exit(1);
  }
}

async function main() {
  const credPath = process.env.GOOGLE_APPLICATION_CREDENTIALS;
  if (!credPath) {
    console.error(
      "Missing GOOGLE_APPLICATION_CREDENTIALS environment variable.\n" +
        'Example (PowerShell):\n  $env:GOOGLE_APPLICATION_CREDENTIALS = "C:\\path\\to\\service-account.json"\n  node functions/scripts/backfill-registered-emails.js --dry-run'
    );
    process.exit(1);
  }

  const resolvedCredPath = path.resolve(credPath);
  if (!fs.existsSync(resolvedCredPath)) {
    console.error("Service account file not found at GOOGLE_APPLICATION_CREDENTIALS path.");
    process.exit(1);
  }

  const { app, firestore } = loadFirebaseAdmin();
  const serviceAccount = JSON.parse(fs.readFileSync(resolvedCredPath, "utf8"));
  app.initializeApp({
    credential: app.cert(serviceAccount),
  });

  const db = firestore.getFirestore();
  const uniqueEmails = new Set();

  const usersSnap = await db.collection("users").get();
  let usersWithEmail = 0;
  for (const doc of usersSnap.docs) {
    const email = normalizeEmail(doc.get("email"));
    if (email) {
      uniqueEmails.add(email);
      usersWithEmail += 1;
    }
  }

  const emailIndexSnap = await db.collection("users_by_email").get();
  let indexWithEmail = 0;
  for (const doc of emailIndexSnap.docs) {
    const email = normalizeEmail(doc.get("email")) || normalizeEmail(doc.id);
    if (email) {
      uniqueEmails.add(email);
      indexWithEmail += 1;
    }
  }

  console.log(`Scanned users docs with email: ${usersWithEmail} / ${usersSnap.size}`);
  console.log(`Scanned users_by_email docs with email: ${indexWithEmail} / ${emailIndexSnap.size}`);
  console.log(`Total unique valid emails to index: ${uniqueEmails.size}`);

  if (uniqueEmails.size === 0) {
    console.log("Nothing to write.");
    return;
  }

  if (DRY_RUN) {
    console.log("Dry run complete. No Firestore documents were written.");
    return;
  }

  const emails = Array.from(uniqueEmails);
  let written = 0;

  for (let i = 0; i < emails.length; i += BATCH_LIMIT) {
    const chunk = emails.slice(i, i + BATCH_LIMIT);
    const batch = db.batch();
    for (const email of chunk) {
      const hash = hashEmailForIndex(email);
      const ref = db.collection(REGISTERED_EMAILS_COLLECTION).doc(hash);
      batch.set(ref, {
        exists: true,
        updatedAt: firestore.FieldValue.serverTimestamp(),
      });
    }
    await batch.commit();
    written += chunk.length;
    console.log(`Indexed ${written} / ${emails.length} accounts...`);
  }

  console.log(
    `Done! Successfully indexed ${written} existing MedMate accounts in '${REGISTERED_EMAILS_COLLECTION}'.`
  );
  console.log("Reminder: Delete the downloaded service account JSON key file now.");
}

main().catch((err) => {
  console.error("Backfill failed:", err && err.message ? err.message : err);
  process.exit(1);
});
