package com.example.fashionverse.Order

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class orderRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun placeOrder(order: Order) {
        val userId = auth.currentUser?.uid ?: return

        val profileDoc = firestore.collection("users")
            .document(userId)
            .collection("profile")
            .document("data")
            .get()
            .await()

        val buyerName = profileDoc.getString("name") ?: order.buyerName
        val buyerPhone = profileDoc.getString("phone") ?: order.buyerPhone
        val buyerAddress = profileDoc.getString("address") ?: order.buyerAddress

        val orderDocRef = firestore.collection("orders").document()
        val orderId = orderDocRef.id

        val orderMap = hashMapOf(
            "orderId" to orderId,
            "userId" to userId,
            "buyerName" to buyerName,
            "buyerPhone" to buyerPhone,
            "buyerAddress" to buyerAddress,
            "items" to order.items.map { item ->
                hashMapOf(
                    "productId" to item.productId,
                    "title" to item.title,
                    "price" to item.price,
                    "photo" to item.photo,
                    "brand" to item.brand,
                    "selectedSize" to item.selectedSize,
                    "selectedColor" to item.selectedColor,
                    "quantity" to item.quantity
                )
            },
            "totalAmount" to order.totalAmount,
            "status" to order.status,
            "createdAt" to order.createdAt
        )

        firestore.collection("users")
            .document(userId)
            .collection("orders")
            .document(orderId)
            .set(orderMap)
            .await()

        orderDocRef.set(orderMap).await()

        val configDoc=firestore.collection("config").document("seller")
            .get().await()

        val sellerUid=configDoc.getString("sellerUid")?:return

        val itemsSummary=order.items.joinToString(","){
            "${it.title} x ${it.quantity}"
        }


        val notification = hashMapOf(
            "userId" to sellerUid,
            "title" to "New Order Received",
            "message" to "New order from $buyerName • ₹${order.totalAmount} • $itemsSummary",
            "orderId" to orderId,
            "read" to false,
            "createdAt" to System.currentTimeMillis()
        )

        firestore.collection("notifications")
            .document(sellerUid)
            .collection("items")
            .add(notification)
            .await()
    }

    suspend fun getOrders(): List<Order> {
        val userId = auth.currentUser?.uid ?: return emptyList()

        val snapShot = firestore.collection("users")
            .document(userId)
            .collection("orders")
            .get()
            .await()

        val orderList = mutableListOf<Order>()

        for (doc in snapShot.documents) {
            val rawItems = doc.get("items") as? List<Map<String, Any>> ?: emptyList()
            val orderItems = mutableListOf<OrderItem>()

            for (item in rawItems) {
                val orderItem = OrderItem(
                    productId = item["productId"] as? String ?: "",
                    title = item["title"] as? String ?: "",
                    price = (item["price"] as? Long ?: 0).toInt(),
                    photo = item["photo"] as? String ?: "",
                    brand = item["brand"] as? String ?: "",
                    selectedSize = item["selectedSize"] as? String ?: "",
                    selectedColor = item["selectedColor"] as? String ?: "",
                    quantity = (item["quantity"] as? Long ?: 1).toInt()
                )
                orderItems.add(orderItem)
            }

            val order = Order(
                id = doc.id,
                userId = doc.getString("userId") ?: "",
                buyerName = doc.getString("buyerName") ?: "",
                buyerPhone = doc.getString("buyerPhone") ?: "",
                buyerAddress = doc.getString("buyerAddress") ?: "",
                items = orderItems,
                totalAmount = (doc.getLong("totalAmount") ?: 0).toInt(),
                status = doc.getString("status") ?: "Pending",
                createdAt = doc.getLong("createdAt") ?: 0L
            )
            orderList.add(order)
        }

        return orderList
    }

    suspend fun cancelOrder(order: Order) {
        val userId = auth.currentUser?.uid ?: return

        // update status to cancelled in buyer's subcollection
        firestore.collection("users")
            .document(userId)
            .collection("orders")
            .document(order.id)
            .update("status", "cancelled")
            .await()

        // update status to cancelled in top-level orders collection
        firestore.collection("orders")
            .document(order.id)
            .update("status", "cancelled")
            .await()

        // get seller uid from config
        val configDoc = firestore.collection("config")
            .document("seller")
            .get()
            .await()

        val sellerUid = configDoc.getString("sellerUid") ?: return

        // build items summary for notification message
        val itemsSummary = order.items.joinToString(", ") {
            "${it.title} x${it.quantity}"
        }

        val notificationMessage = "Cancelled by ${order.buyerName} • ₹${order.totalAmount} • $itemsSummary"

        // send notification to seller
        val notification = hashMapOf(
            "userId" to sellerUid,
            "title" to "Order Cancelled",
            "message" to notificationMessage,
            "orderId" to order.id,
            "read" to false,
            "createdAt" to System.currentTimeMillis()
        )

        firestore.collection("notifications")
            .document(sellerUid)
            .collection("items")
            .add(notification)
            .await()
    }
}