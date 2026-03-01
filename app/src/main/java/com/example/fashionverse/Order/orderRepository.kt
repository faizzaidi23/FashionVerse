package com.example.fashionverse.Order

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class orderRepository{
    private val firestore= FirebaseFirestore.getInstance()
    private val auth=FirebaseAuth.getInstance()

    suspend fun placeOrder(order: Order){
        val userId=auth.currentUser?.uid?:return

        val orderMap=hashMapOf(
            "userId" to order.userId,
            "items" to order.items.map{item->
                hashMapOf(
                    "productId" to item.productId,
                    "title" to item.title,
                    "price" to item.price,
                    "photo" to item.photo,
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
            .add(orderMap)
            .await()
    }


    suspend fun getOrders():List<Order>{
        val userId=auth.currentUser?.uid?: return emptyList()

        val snapShot=firestore.collection("users")
            .document(userId)
            .collection("orders")
            .get()
            .await()


        val orderList=mutableListOf<Order>()

        for(doc in snapShot.documents){
            val rawItems=doc.get("items")as?List<Map<String,Any>>?:emptyList()

            val orderItems=mutableListOf<OrderItem>()


            for(item in rawItems){
                val orderItem=OrderItem(
                    productId = item["productId"] as? String ?:"",
                    title=item["title"] as? String ?:"",
                    price=(item["price"] as? Long ?:0).toInt(),
                    photo=item["photo"] as? String?:"",
                    brand=item["brand"] as? String?:"",
                    selectedSize=item["selectedSize"] as? String ?:"",
                    selectedColor = item["selectedColor"] as? String ?:"",
                    quantity = (item["quantity"] as? Long ?:1).toInt()
                )
                orderItems.add(orderItem)
            }

            val order=Order(
                id=doc.id,
                userId=doc.getString("userId") ?:"",
                items=orderItems,
                totalAmount = (doc.getLong("totalAmount") ?:0).toInt(),
                status=doc.getString("status")?:"Pending",
                createdAt = doc.getLong("createdAt") ?:0L
            )
            orderList.add(order)
        }

        return orderList
    }
}