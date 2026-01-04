package com.yousful.eachdrop.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.yousful.eachdrop.data.model.Message
import java.util.UUID

class ChatRepository {

    private val firestore = FirebaseFirestore.getInstance()



    fun createRoomWithExpiry(
        durationMinutes: Int,
        userId: String,
        onSuccess: (roomId: String, expiresAt: Long) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val roomId = UUID.randomUUID().toString()
        val createdAt = System.currentTimeMillis()
        val expiresAt = createdAt + durationMinutes * 60 * 1000

        val room = mapOf(
            "roomId" to roomId,
            "createdAt" to createdAt,
            "expiresAt" to expiresAt,
            "durationMinutes" to durationMinutes,
            "createdBy" to userId,
            "active" to true
        )

        firestore.collection("rooms")
            .document(roomId)
            .set(room)
            .addOnSuccessListener {
                onSuccess(roomId, expiresAt)
            }
            .addOnFailureListener(onError)
    }


    fun getOrCreateRoomByDuration(
        durationMinutes: Int,
        userId: String,
        onSuccess: (roomId: String, expiresAt: Long) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val now = System.currentTimeMillis()

        firestore.collection("rooms")
            .whereEqualTo("durationMinutes", durationMinutes)
            .whereEqualTo("active", true)
            .limit(1)
            .get()
            .addOnSuccessListener { snapshot ->

                if (!snapshot.isEmpty) {
                    val doc = snapshot.documents.first()
                    val expiresAt = doc.getLong("expiresAt") ?: 0L


                    if (expiresAt > now) {
                        onSuccess(doc.id, expiresAt)
                        return@addOnSuccessListener
                    }
                }


                createRoomWithExpiry(
                    durationMinutes = durationMinutes,
                    userId = userId,
                    onSuccess = onSuccess,
                    onError = onError
                )
            }
            .addOnFailureListener(onError)
    }

    fun markRoomInactive(roomId: String) {
        firestore.collection("rooms")
            .document(roomId)
            .update("active", false)
    }



    fun sendMessage(
        roomId: String,
        messageText: String,
        senderId: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val messageId = UUID.randomUUID().toString()

        val message = mapOf(
            "messageId" to messageId,
            "text" to messageText,
            "senderId" to senderId,
            "timestamp" to System.currentTimeMillis()
        )

        firestore.collection("rooms")
            .document(roomId)
            .collection("messages")
            .document(messageId)
            .set(message)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener(onError)
    }

    fun listenMessages(
        roomId: String,
        onUpdate: (List<Message>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        firestore.collection("rooms")
            .document(roomId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val messages = snapshot.documents.mapNotNull {
                        it.toObject(Message::class.java)
                    }
                    onUpdate(messages)
                }
            }
    }

    fun clearRoomMessages(
        roomId: String,
        onComplete: () -> Unit = {},
        onError: (Exception) -> Unit = {}
    ) {
        val messagesRef = firestore
            .collection("rooms")
            .document(roomId)
            .collection("messages")

        messagesRef.get()
            .addOnSuccessListener { snapshot ->
                val batch = firestore.batch()
                snapshot.documents.forEach { batch.delete(it.reference) }

                batch.commit()
                    .addOnSuccessListener { onComplete() }
                    .addOnFailureListener(onError)
            }
            .addOnFailureListener(onError)
    }



    fun addUserPresence(roomId: String, userId: String) {
        firestore.collection("rooms")
            .document(roomId)
            .collection("presence")
            .document(userId)
            .set(
                mapOf(
                    "joinedAt" to System.currentTimeMillis()
                )
            )
    }

    fun removeUserPresence(roomId: String, userId: String) {
        firestore.collection("rooms")
            .document(roomId)
            .collection("presence")
            .document(userId)
            .delete()
    }

    fun listenOnlineCount(roomId: String, onUpdate: (Int) -> Unit) {
        firestore.collection("rooms")
            .document(roomId)
            .collection("presence")
            .addSnapshotListener { snapshot, _ ->
                onUpdate(snapshot?.size() ?: 0)
            }
    }
}
