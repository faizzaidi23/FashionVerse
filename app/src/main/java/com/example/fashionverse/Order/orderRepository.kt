package com.example.fashionverse.Order

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class orderRepository{

    /*
    To get the instance of the Firebase and Authentication
    */
    private val firestore= FirebaseFirestore.getInstance()
    private val auth=FirebaseAuth.getInstance()

    suspend fun placeOrder(order: Order){
        val userId=auth.currentUser?.uid?:return

        // fetch buyer profile so seller can see name/phone/address
        val profileDoc = firestore.collection("users")
            .document(userId)
            .collection("profile")
            .document("data")
            .get()
            .await()

        val buyerName = profileDoc.getString("name") ?: order.buyerName
        val buyerPhone = profileDoc.getString("phone") ?: order.buyerPhone
        val buyerAddress = profileDoc.getString("address") ?: order.buyerAddress

        /*
        FireStore can automatically serialize a simple data class like CartItem because all its
        fields are primitive types--String,Int,Boolean

        FireStore sees CartItem and converts it to a map internally by itself

        But in placeOrder we can't directly pass order because

        val items:List<OrderItem>

        FireStore cannot automatically serialize a list of custom data classes. It does not know how to convert
        List<OrderItem> into FireStore format by itself
        */

        // generate single order ID used for both buyer and seller copies
        val orderDocRef = firestore.collection("orders").document()
        val orderId = orderDocRef.id

        val orderMap=hashMapOf(
            "orderId" to orderId,
            "userId" to userId,
            "buyerName" to buyerName,
            "buyerPhone" to buyerPhone,
            "buyerAddress" to buyerAddress,
            "items" to order.items.map{item->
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

        // writing to buyer's own subcollection with SAME orderId
        firestore.collection("users")
            .document(userId)
            .collection("orders")
            .document(orderId)
            .set(orderMap)
            .await()

        // writing to top-level orders collection with SAME orderId
        orderDocRef.set(orderMap).await()
    }


    suspend fun getOrders():List<Order>{
        //If no user is logged in we return an emptyList
        /*
        If currentUser is not null then access the uid
        if currentUser is null the return null immediately

        val currentUser=auth.currentUser
        if(currentUser==null){
            return emptyList()
        }

        val userId=currentUser.uid
        */
        val userId=auth.currentUser?.uid?: return emptyList()

        //fetch all the order documents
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
                buyerName=doc.getString("buyerName") ?: "",
                buyerPhone=doc.getString("buyerPhone") ?: "",
                buyerAddress=doc.getString("buyerAddress") ?: "",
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