package com.example.fashionverse.sellerPart

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashionverse.Order.Order
import com.example.fashionverse.data.Product
import kotlinx.coroutines.launch

class SellerViewModel(
    private val repository: SellerRepository=SellerRepository()
):ViewModel(){

    //true if the logged in user in user is the seller false otherwise
    private val _isSeller=mutableStateOf(false)
    val isSeller:State<Boolean> = _isSeller


    private val _products = mutableStateOf<List<Product>>(emptyList())
    val products:State<List<Product>> = _products

    private val _sellerOrders = mutableStateOf<List<Order>>(emptyList())
    val sellerOrders: State<List<Order>> = _sellerOrders

    private val _isLoading = mutableStateOf(false)
    val isLoading:State<Boolean> = _isLoading

    private val _successMessage = mutableStateOf<String?>(null)
    val successMessage : State<String?> = _successMessage

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage:State<String?> = _errorMessage

    private val _uploadingImages = mutableStateOf(false)
    val uploadingImages: State<Boolean> = _uploadingImages

    // call this when the app starts up or when the profile screen opens up
    //it checks if the current user is the seller or not

    fun checkIfSeller(){
        viewModelScope.launch {
            try{
                _isSeller.value=repository.isCurrentUserSeller()

            }catch(e:Exception){
                _isSeller.value=false
            }
        }
    }


    fun addProduct(product: Product){
        viewModelScope.launch{
            try{
                _isLoading.value=true
                _errorMessage.value=null
                repository.addProduct(product)
                _successMessage.value="Product added successfully"
            }catch(e: Exception){
                _errorMessage.value=e.message?:"Failed to add the product"
            }finally {
                _isLoading.value=false
            }
        }
    }

    //updating the product
    fun updateProduct(product:Product){
        viewModelScope.launch{
            try{
                _isLoading.value=true
                _errorMessage.value=null
                repository.updateProduct(product)
                _successMessage.value="Product updated successfully"
            }catch(e: Exception){
                _errorMessage.value=e.message?:"Failed to update product"
            }finally {
                _isLoading.value=false
            }
        }
    }

    //delete a product from the firestore using its id
    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            try {
                _errorMessage.value = null
                repository.deleteProduct(productId)
                // remove locally — no need to refetch entire list
                _products.value = _products.value.filter { it.id != productId }
                _successMessage.value = "Product deleted successfully"
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to delete product"
            }
        }
    }

    fun fetchProducts() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                _products.value = repository.fetchProducts()
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to fetch products"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchSellerOrders() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                _sellerOrders.value = repository.getSellerOrders()
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to fetch orders"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                repository.updateOrderStatus(orderId, newStatus)
                // refresh the orders list so UI shows updated status immediately
                _sellerOrders.value = repository.getSellerOrders()
                _successMessage.value = "Order status updated to $newStatus"
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to update order status"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun uploadImagesAndGetUrls(
        context: Context,
        uris: List<Uri>,
        onSuccess: (List<String>) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _uploadingImages.value = true
                _errorMessage.value = null

                val urls = uris.map { uri ->
                    repository.uploadProductImage(context, uri)
                }

                _uploadingImages.value = false
                onSuccess(urls)
            } catch (e: Exception) {
                _uploadingImages.value = false
                _errorMessage.value = e.message ?: "Failed to upload images"
                onError(_errorMessage.value!!)
            }
        }
    }

    fun clearMessages() {
        _successMessage.value = null
        _errorMessage.value = null
    }

    // keeping old name too so nothing else breaks
    fun clearMessage() {
        clearMessages()
    }
}