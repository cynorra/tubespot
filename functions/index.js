const { onDocumentCreated, onDocumentDeleted, onDocumentUpdated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

const CHANNEL_ID = "tubespot_messages";

/**
 * Sends a push to the other chat participant when a new message is written to
 * chats/{chatId}/messages. The Android app stores each user's token in users/{uid}.fcmToken.
 */
// The token is in users/{uid}/private/push; older app versions still write it on the user doc.
async function readPushToken(db, uid) {
  const user = db.collection("users").doc(uid);
  const [push, profile] = await Promise.all([user.collection("private").doc("push").get(), user.get()]);
  return (push.exists && push.get("fcmToken")) || (profile.exists && profile.get("fcmToken")) || null;
}

async function dropPushToken(db, uid) {
  const user = db.collection("users").doc(uid);
  await user.collection("private").doc("push").delete();
  await user.update({ fcmToken: FieldValue.delete() }).catch(() => {});
}

async function hasBlocked(db, uid, otherUid) {
  if (!otherUid) return false;
  return (await db.collection("users").doc(uid).collection("blocked").doc(otherUid).get()).exists;
}

exports.notifyNewMessage = onDocumentCreated(
  { document: "chats/{chatId}/messages/{messageId}", region: "europe-west1" },
  async (event) => {
    const message = event.data && event.data.data();
    if (!message || !message.senderId || !message.text) return;

    const db = getFirestore();
    const chat = await db.collection("chats").doc(event.params.chatId).get();
    const participants = (chat.exists && chat.get("participants")) || [];
    const recipientId = participants.find((uid) => uid !== message.senderId);
    if (!recipientId) return;

    if (await hasBlocked(db, recipientId, message.senderId)) return;
    const [token, sender] = await Promise.all([
      readPushToken(db, recipientId),
      db.collection("users").doc(message.senderId).get(),
    ]);
    if (!token) return;

    const senderName = sender.get("name") || "TubeSpot";
    const body = String(message.text).slice(0, 120);

    try {
      await getMessaging().send({
        token,
        notification: { title: senderName, body },
        data: { chatId: event.params.chatId, senderId: message.senderId },
        android: {
          priority: "high",
          notification: { channelId: CHANNEL_ID },
        },
      });
    } catch (e) {
      // Stale token (app uninstalled / token rotated): drop it so we stop retrying.
      if (e.code === "messaging/registration-token-not-registered" ||
          e.code === "messaging/invalid-registration-token") {
        await dropPushToken(db, recipientId);
      } else {
        throw e;
      }
    }
  }
);

// ---------------------------------------------------------------------------------------------
// Growth / social features
// ---------------------------------------------------------------------------------------------
const REGION = "europe-west1";
const REFERRAL_REWARD = 100;      // points for BOTH inviter and invitee
const REFERRAL_MAX_PER_INVITER = 20;

async function pushToUser(uid, title, body, data = {}, fromUid = null) {
  if (!uid) return;
  const db = getFirestore();
  if (await hasBlocked(db, uid, fromUid)) return;
  const token = await readPushToken(db, uid);
  if (!token) return;
  try {
    await getMessaging().send({
      token,
      notification: { title, body: String(body).slice(0, 120) },
      data,
      android: { priority: "high", notification: { channelId: CHANNEL_ID } },
    });
  } catch (e) {
    if (e.code === "messaging/registration-token-not-registered" ||
        e.code === "messaging/invalid-registration-token") {
      await dropPushToken(db, uid);
    }
  }
}

/** Friend invite reward: validated server-side, once per invitee, capped per inviter. */
exports.grantReferralReward = onDocumentCreated(
  { document: "referrals/{inviteeId}", region: REGION },
  async (event) => {
    const ref = event.data && event.data.ref;
    const d = event.data && event.data.data();
    if (!d || !d.inviterId || d.inviterId === event.params.inviteeId) return;
    const db = getFirestore();
    const inviterRef = db.collection("users").doc(d.inviterId);
    const inviteeRef = db.collection("users").doc(event.params.inviteeId);
    const granted = await db.runTransaction(async (tx) => {
      const paidRef = db.collection("referral_rewards").doc(event.params.inviteeId);
      const [inviter, invitee, paid] = await Promise.all([tx.get(inviterRef), tx.get(inviteeRef), tx.get(paidRef)]);
      if (!inviter.exists || !invitee.exists || paid.exists) return false;
      const count = inviter.get("referralCount") || 0;
      if (count >= REFERRAL_MAX_PER_INVITER) return false;
      tx.update(inviterRef, {
        points: (inviter.get("points") || 0) + REFERRAL_REWARD,
        referralCount: count + 1,
      });
      tx.update(inviteeRef, { points: (invitee.get("points") || 0) + REFERRAL_REWARD });
      tx.update(ref, { rewarded: true });
      tx.set(paidRef, { at: FieldValue.serverTimestamp() });
      return true;
    });
    if (granted) {
      await pushToUser(d.inviterId, "TubeSpot", `A friend joined with your invite! +${REFERRAL_REWARD} points`);
    }
  }
);

/** New song suggestion -> notify the playlist owner. */
exports.notifySongSuggestion = onDocumentCreated(
  { document: "song_submissions/{id}", region: REGION },
  async (event) => {
    const s = event.data && event.data.data();
    if (!s || !s.playlistOwnerId) return;
    await pushToUser(s.playlistOwnerId, s.applicantName || "TubeSpot",
      `${s.songTitle || "A song"} -> ${s.playlistTitle || "your playlist"}`, { type: "suggestion" }, s.applicantId);
  }
);

/** Accepted / rejected -> notify the applicant. */
exports.notifySuggestionDecision = onDocumentUpdated(
  { document: "song_submissions/{id}", region: REGION },
  async (event) => {
    const before = event.data.before.data();
    const after = event.data.after.data();
    if (!before || !after || before.status === after.status || !after.applicantId) return;
    const accepted = after.status === "ACCEPTED";
    await pushToUser(after.applicantId, "TubeSpot",
      `${after.songTitle || "Your song"}: ${accepted ? "accepted" : "not this time"} (${after.playlistTitle || ""})`,
      { type: "decision" });
  }
);

// Denormalised counters on shared_playlists (clients cannot write them, see firestore.rules).
function bump(collectionName, field, delta) {
  const handler = async (event) => {
    const d = (event.data && event.data.data()) || {};
    if (!d.playlistId) return;
    try {
      await getFirestore().collection("shared_playlists").doc(d.playlistId)
        .update({ [field]: FieldValue.increment(delta) });
    } catch (e) { /* playlist deleted */ }
    return d;
  };
  return handler;
}

exports.likeAdded = onDocumentCreated({ document: "playlist_likes/{id}", region: REGION }, bump("playlist_likes", "likeCount", 1));
exports.likeRemoved = onDocumentDeleted({ document: "playlist_likes/{id}", region: REGION }, bump("playlist_likes", "likeCount", -1));
exports.followAdded = onDocumentCreated({ document: "playlist_follows/{id}", region: REGION }, async (event) => {
  const d = await bump("playlist_follows", "followerCount", 1)(event);
  if (d && d.ownerId && d.ownerId !== d.userId) await pushToUser(d.ownerId, "TubeSpot", "Someone followed your playlist", { type: "follow" }, d.userId);
});
exports.followRemoved = onDocumentDeleted({ document: "playlist_follows/{id}", region: REGION }, bump("playlist_follows", "followerCount", -1));
exports.commentAdded = onDocumentCreated({ document: "playlist_comments/{id}", region: REGION }, async (event) => {
  const d = await bump("playlist_comments", "commentCount", 1)(event);
  if (d && d.ownerId && d.ownerId !== d.userId) await pushToUser(d.ownerId, d.userName || "TubeSpot", d.text || "", { type: "comment" }, d.userId);
});
exports.commentRemoved = onDocumentDeleted({ document: "playlist_comments/{id}", region: REGION }, bump("playlist_comments", "commentCount", -1));
