package com.example.fashionverse.repositories

import androidx.compose.animation.core.snap
import com.example.fashionverse.data.Product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ProductRepository{
    private val fireStore= FirebaseFirestore.getInstance()
    private val productsCollection=fireStore.collection("products")

    //fetching all the products
    suspend fun getAllProducts():Result<List<Product>>{
        return try{
            val snapshot=productsCollection.get().await()
            val products= snapshot.documents.mapNotNull {
                doc->
                doc.toObject(Product::class.java)?.copy(id=doc.id)
            }
            Result.success(products)
        }catch(e: Exception){
            Result.failure(e)
        }
    }

    /*
    adding a product for the seller dashboard later, not right now

    suspend fun addProduct(product:Product):Result<String>{
        return try{
            val docRef=productsCollection.add(product).await()
            Result.success(docRef.id)
        }catch(e:Exception){
            Result.failure(e)
        }
    }
    */

    /*
    getting a product by id(for product detail screen later implemented)
    suspend fun getProductById(productId:String):Result<Product?>{
        return try{
            val doc=productsCollection.document(productId).get().await()
            val product=doc.toObject(Product::class.java)?.copy(id=doc.id)
            Result.success(product)
        }catch(e:Exception){
            Result.failure(e)
        }
    }
    */
}