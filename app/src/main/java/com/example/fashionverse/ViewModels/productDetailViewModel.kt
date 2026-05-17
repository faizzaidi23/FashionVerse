package com.example.fashionverse.ViewModels

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashionverse.data.Product
import com.example.fashionverse.repositories.ProductRepository
import kotlinx.coroutines.launch

class ProductDetailViewModel(
    private val repository: ProductRepository= ProductRepository()
):ViewModel(){

    private val _product= mutableStateOf<Product?>(null)
    val product: State<Product?> = _product

    private val _isLoading = mutableStateOf(false)
    val isLoading :State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage:State<String?> = _errorMessage

    private val _relatedProducts=mutableStateOf<List<Product>>(emptyList())
    val relatedProducts:State<List<Product>> = _relatedProducts


    fun loadProduct(productId: String){
        viewModelScope.launch{
            try{
                _isLoading.value=true
                _errorMessage.value=null
                _product.value=repository.getProductById(productId)
                val currentProduct=_product.value
                if(currentProduct != null){
                    val allProducts=repository.getAllProducts()
                    _relatedProducts.value=allProducts.filter { it.id!=productId && it.category.any{cat-> currentProduct.category.contains(cat) } }
                        .take(6)
                }
            }catch(e: Exception){
                _errorMessage.value=e.message?:"Unknown error occurred"
            }finally {
                _isLoading.value=false
            }
        }
    }


}