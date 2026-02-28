package com.example.fashionverse.Cart

import com.example.fashionverse.data.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class cartRepository{

    private val firestore=FirebaseFirestore.getInstance()
    private val auth=FirebaseAuth.getInstance()

    suspend fun addToCart(cartItem: CartItem){
        val userId=auth.currentUser?.uid?:return

        firestore.collection("users")
            .document(userId)
            .collection("cart")
            .add(cartItem)
            .await()
    }

    suspend fun removeFromCart(cartItem: CartItem){
        val userId=auth.currentUser?.uid?:return
        firestore.collection("users")
            .document(userId)
            .collection("cart")
            .document(cartItem.id)
            .delete()
            .await()
    }

    suspend fun getProducts():List<CartItem>{

        val userId=auth.currentUser?.uid?:return emptyList()
        val snapShot=firestore
            .collection("users")
            .document(userId)
            .collection("cart")
            .get()
            .await()

        val cartItemList=mutableListOf<CartItem>()


        for(doc in snapShot.documents){
            val item=CartItem(
                id=doc.id,
                productId = doc.getString("productId")?:"",
                title=doc.getString("title")?:"",
                price=(doc.getLong("price")?:0).toInt(),
                photo = doc.getString("photo")?:"",
                brand=doc.getString("brand")?:"",
                selectedSize = doc.getString("selectedSize")?:"",
                selectedColor = doc.getString("selectedColor")?:"",
                quantity = (doc.getLong("quantity")?:1).toInt()
            )
            cartItemList.add(item)
        }
        return cartItemList
    }


    suspend fun updateQuantity(cartItem: CartItem,newQuantity: Int){
        val userId=auth.currentUser?.uid?:return
        firestore.collection("users")
            .document(userId)
            .collection("cart")
            .document(cartItem.id)
            .update("quantity",newQuantity)
            .await()
    }

}