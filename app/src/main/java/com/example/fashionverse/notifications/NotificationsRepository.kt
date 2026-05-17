package com.example.fashionverse.notifications

import com.example.fashionverse.data.Notification
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class NotificationsRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun getUserId(): String? = auth.currentUser?.uid

    private fun getNotificationsCollection() =
        getUserId()?.let { firestore.collection("notifications").document(it).collection("items") }

    suspend fun getNotifications(): List<Notification> {
        val collection = getNotificationsCollection() ?: return emptyList()
        val snapshot = collection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        return snapshot.documents.map { doc ->
            Notification(
                id = doc.id,
                userId = doc.getString("userId") ?: "",
                title = doc.getString("title") ?: "",
                message = doc.getString("message") ?: "",
                orderId = doc.getString("orderId") ?: "",
                read = doc.getBoolean("read") ?: false,
                createdAt = doc.getLong("createdAt") ?: 0L
            )
        }
    }

    suspend fun getUnreadCount(): Int {
        val collection = getNotificationsCollection() ?: return 0
        val snapshot = collection
            .whereEqualTo("read", false)
            .get()
            .await()
        return snapshot.size()
    }

    suspend fun markAllAsRead() {
        val collection = getNotificationsCollection() ?: return
        val snapshot = collection
            .whereEqualTo("read", false)
            .get()
            .await()

        for (doc in snapshot.documents) {
            collection.document(doc.id).update("read", true).await()
        }
    }

    suspend fun deleteNotification(notificationId: String) {
        val collection = getNotificationsCollection() ?: return
        collection.document(notificationId).delete().await()
    }

    companion object {
        suspend fun createNotificationForUser(
            userId: String,
            title: String,
            message: String,
            orderId: String
        ) {
            val firestore = FirebaseFirestore.getInstance()
            val notification = hashMapOf(
                "userId" to userId,
                "title" to title,
                "message" to message,
                "orderId" to orderId,
                "read" to false,
                "createdAt" to System.currentTimeMillis()
            )
            firestore.collection("notifications")
                .document(userId)
                .collection("items")
                .add(notification)
                .await()
        }
    }
}
