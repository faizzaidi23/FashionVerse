package com.example.fashionverse.ViewModels

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashionverse.data.Product
import com.example.fashionverse.repositories.ProductRepository
import kotlinx.coroutines.launch


class HomeViewModel(
    private val repository: ProductRepository=ProductRepository()// The productRepository() on the right side is a constructor call that creates a new instance of the ProductRepository class
):ViewModel(){

    private val _products=mutableStateOf<List<Product>>(emptyList())
    val products: State<List<Product>> = _products

    private val _isLoading=mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage:State<String?> = _errorMessage

    init{
        fetchProducts()
    }

    private fun fetchProducts(){
        viewModelScope.launch {
            try{
                _isLoading.value=true
                _errorMessage.value=null

                val productList=repository.getAllProducts()
                _products.value=productList
            }catch(e: Exception){
                _errorMessage.value=e.message?:"Unknown error occurred"
            }finally{
                _isLoading.value=false
            }
        }
    }
    fun retry(){
        fetchProducts()
    }
    fun refresh(){
        fetchProducts()
    }

    //To fetch a single product
}
