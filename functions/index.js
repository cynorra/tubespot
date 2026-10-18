const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

const CHANNEL_ID = "tubespot_messages";

/**
 * Sends a push to the other chat participant when a new message is written to
 * chats/{chatId}/messages. The Android app stores each user's token in users/{uid}.fcmToken.
 */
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

    const [recipient, sender] = await Promise.all([
      db.collection("users").doc(recipientId).get(),
      db.collection("users").doc(message.senderId).get(),
    ]);
    const token = recipient.get("fcmToken");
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
        await recipient.ref.update({ fcmToken: FieldValue.delete() });
      } else {
        throw e;
      }
    }
  }
);
