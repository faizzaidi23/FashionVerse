package com.example.fashionverse.repositories

import androidx.compose.animation.core.snap
import com.example.fashionverse.data.Product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ProductRepository{
    private val fireStore= FirebaseFirestore.getInstance()
    private val productsCollection=fireStore.collection("products")

    //fetching all the products
    suspend fun getAllProducts(): List<Product> {
        val snapshot = productsCollection.get().await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toObject(Product::class.java)?.copy(id = doc.id)
        }
    }

suspend fun getProductById(productId: String):Product?{
    val doc=productsCollection.document(productId).get().await()
    return doc.toObject(Product::class.java)?.copy(id=doc.id)
}

    /*

    // Add a product (for seller dashboard later)
    suspend fun addProduct(product: Product): String {
        val docRef = productsCollection.add(product).await()
        return docRef.id
    }

    // Get product by ID (for product detail screen later)
    suspend fun getProductById(productId: String): Product? {
        val doc = productsCollection.document(productId).get().await()
        return doc.toObject(Product::class.java)?.copy(id = doc.id)
    }


    // Update product
    suspend fun updateProduct(productId: String, product: Product) {
        productsCollection.document(productId)
            .set(product)
            .await()
    }

    // Delete product
    suspend fun deleteProduct(productId: String) {
        productsCollection.document(productId).delete().await()
    }
}
*/
}