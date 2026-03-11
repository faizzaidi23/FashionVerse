package com.example.fashionverse.sellerPart

import com.example.fashionverse.Order.Order
import com.example.fashionverse.Order.OrderItem
import com.example.fashionverse.data.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SellerRepository{
    private val firestore=FirebaseFirestore.getInstance()
    private val auth= FirebaseAuth.getInstance()
    private val productsCollection=firestore.collection("products")

    suspend fun isCurrentUserSeller():Boolean{
        val currentUid=auth.currentUser?.uid?:return false

        val configDoc=firestore.collection("config")
            .document("seller")
            .get()
            .await()

        val sellerUid=configDoc.getString("sellerUid")?:return false

        return currentUid==sellerUid
    }


    //adding a new product to the products collection
    //returns the auto generated document id of the newly added product

    suspend fun addProduct(product: Product):String{
        val docRef=productsCollection.add(product).await()
        return docRef.id
    }

    //updates an existing product using the product's id field
    //.set() replaces the entire document with the new product data

    suspend fun updateProduct(product:Product){
        productsCollection.
                document(product.id)
            .set(product)
            .await()
    }

    //deleting a product document using its id
    suspend fun deleteProduct(productId: String){
        productsCollection
            .document(productId)
            .delete()
            .await()
    }

    // fetching all products from the products collection
    suspend fun fetchProducts(): List<Product> {
        val snapshot = productsCollection.get().await()

        val productList = mutableListOf<Product>()

        for (doc in snapshot.documents) {
            val product = Product(
                id = doc.id,
                title = doc.getString("title") ?: "",
                description = doc.getString("description") ?: "",
                price = (doc.getLong("price") ?: 0).toInt(),
                photos = doc.get("photos") as? List<String> ?: emptyList(),
                sizes = doc.get("sizes") as? List<String> ?: emptyList(),
                colors = doc.get("colors") as? List<String> ?: emptyList(),
                brand = doc.getString("brand") ?: "",
                category = doc.get("category") as? List<String> ?: emptyList(),
                inStock = doc.getBoolean("inStock") ?: true,
                dimensions = doc.getString("dimensions"),
                material = doc.getString("material"),
                careInstructions = doc.get("careInstructions") as? List<String>
            )
            productList.add(product)
        }

        return productList
    }

    //this is to get all the orders from the users

    suspend fun getSellerOrders(): List<Order> {
        val snapshot = firestore.collection("orders").get().await()

        val orderList = mutableListOf<Order>()

        for (doc in snapshot.documents) {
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
                status = doc.getString("status") ?: "pending",
                createdAt = doc.getLong("createdAt") ?: 0L
            )
            orderList.add(order)
        }

        return orderList
    }

    // orderId is the document id in the top-level orders collection
    // newStatus can be "pending", "approved", "shipped", "delivered"
    suspend fun updateOrderStatus(orderId: String, newStatus: String) {
        firestore.collection("orders")
            .document(orderId)
            .update("status", newStatus)
            .await()
    }
}