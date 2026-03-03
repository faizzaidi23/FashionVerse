package com.example.fashionverse.search

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.State
import androidx.lifecycle.viewModelScope
import com.example.fashionverse.data.Product
import com.example.fashionverse.repositories.ProductRepository
import kotlinx.coroutines.launch

class SearchViewModel(private val repository: ProductRepository= ProductRepository()
):ViewModel(){

    //Holds the full product list from the firebase
    private val _allProducts=mutableStateOf<List<Product>>(emptyList())


    private val _searchQuery=mutableStateOf("")
    val searchQuery: State<String> = _searchQuery


    private val _filteredProducts=mutableStateOf<List<Product>>(emptyList())
    val filteredProducts:State<List<Product>> = _filteredProducts


    private val _isLoading = mutableStateOf(false)
    val isLoading:State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage



    init{
        fetchProducts()
    }


    private fun fetchProducts(){
        viewModelScope.launch{
            try{
                _isLoading.value=true
                _errorMessage.value=null

                //fetch al the products from the firebase and store in _allProducts
                val productList = repository.getAllProducts()
                _allProducts.value=productList

                //also show all products by default before user types anything
                _filteredProducts.value=productList
            }catch(e: Exception){
                _errorMessage.value=e.message?:"Unknown error occured"
            }finally {
                _isLoading.value=false
            }
        }
    }

    fun onSearchQueryChange(query: String){

        //update the query state so the TextField shows the new text
        _searchQuery.value=query

        if(query.isEmpty()){
            _filteredProducts.value = _allProducts.value
        }else{
            //filter all products where title or brand contains the query
            //ignoreCase =true means capital and small letters are the same

            val result = mutableListOf<Product>()

            for(product in _allProducts.value){
                if(product.title.contains(query, ignoreCase = true)
                    || product.brand.contains(query, ignoreCase = true)){

                    result.add(product)
                }
            }
            _filteredProducts.value=result
        }
    }
}