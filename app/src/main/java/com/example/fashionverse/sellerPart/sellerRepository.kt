package com.example.fashionverse.sellerPart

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
}