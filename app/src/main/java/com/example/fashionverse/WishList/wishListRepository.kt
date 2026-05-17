package com.example.fashionverse.WishList

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class WishListRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun getWishListItems(): List<WishListItem> {

        val userId = auth.currentUser?.uid

        // user not logged in — return empty list
        if (userId == null) return emptyList<WishListItem>()

        val snapshot = firestore
            .collection("users")
            .document(userId)
            .collection("wishlist")
            .get()
            .await()

        val wishListItems = mutableListOf<WishListItem>()

        for (doc in snapshot.documents) {
            val item = WishListItem(
                id = doc.id,
                productId = doc.getString("productId") ?: "",
                title = doc.getString("title") ?: "",
                price = (doc.getLong("price") ?: 0).toInt(),
                photo = doc.getString("photo") ?: "",
                brand = doc.getString("brand") ?: ""
            )
            wishListItems.add(item)
        }

        val productSnapshot=firestore.collection("products").get().await()
        val validProducts=productSnapshot.documents.map{it.id}.toSet()

        val staleItems=wishListItems.filter{it.productId !in validProducts}
        for(staleItem in staleItems){
            firestore.collection("users")
                .document(userId)
                .collection("wishlist")
                .document(staleItem.productId)
                .delete()
                .await()
        }

        return wishListItems.filter{it.productId in validProducts}
    }

    suspend fun addToWishList(item: WishListItem) {
        val userId = auth.currentUser?.uid ?: return

        val itemMap = hashMapOf(
            "productId" to item.productId,
            "title" to item.title,
            "price" to item.price,
            "photo" to item.photo,
            "brand" to item.brand
        )

        firestore
            .collection("users")
            .document(userId)
            .collection("wishlist")
            .document(item.productId)
            .set(itemMap)
            .await()
    }

    suspend fun removeFromWishList(item: WishListItem) {
        val userId = auth.currentUser?.uid ?: return

        firestore
            .collection("users")
            .document(userId)
            .collection("wishlist")
            .document(item.productId)
            .delete()
            .await()
    }
}