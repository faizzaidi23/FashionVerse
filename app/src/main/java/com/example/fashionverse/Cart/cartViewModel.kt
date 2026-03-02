package com.example.fashionverse.Cart

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashionverse.Navigation.BottomNavItem
import com.example.fashionverse.data.Product
import kotlinx.coroutines.launch

class cartViewModel(
    private val repository: cartRepository
):ViewModel(){
    var cartItems by mutableStateOf<List<CartItem>>(emptyList())
        private set

    var isLoading by mutableStateOf<Boolean>(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    //var newQuantity by mutableStateOf<Int>(0)

    //adding a success message state in cartViewModel

    var successMessage by mutableStateOf<String?>(null)
        private set

    init{
        fetchProducts()
    }

     fun addToCart(cartItem: CartItem){
        viewModelScope.launch{
            try{
                repository.addToCart(cartItem)
                fetchProducts()
                successMessage="Added to cart successfully"
            }catch(e: Exception){
                errorMessage="Item not added.Try again"
            }
        }
    }

    fun removeFromCart(cartItem: CartItem){
        viewModelScope.launch{
            try{
                repository.removeFromCart(cartItem = cartItem)
                val newList=mutableListOf<CartItem>()
                for(item in cartItems){
                    if(item.id!=cartItem.id){
                        newList.add(item)
                    }
                }
                cartItems=newList
            }catch(e: Exception){
                errorMessage="Could not remove the item. Try again"
            }
        }
    }

    private fun fetchProducts(){
        viewModelScope.launch {
            isLoading=true
            try{
                cartItems=repository.getProducts()
            }catch(e: Exception){
                errorMessage="Failed to load cart.Please try again"
            }finally {
                isLoading=false
            }
        }
    }
    fun updateQuantity(cartItem: CartItem,newQuantity: Int){
        viewModelScope.launch{
            try{
                repository.updateQuantity(cartItem = cartItem, newQuantity =newQuantity)
                val newList=mutableListOf<CartItem>()
                for(item in cartItems){
                    if(item.id==cartItem.id){
                        val updatedItem=item.copy(quantity = newQuantity)
                        newList.add(updatedItem)
                    }else{
                        newList.add(item)
                    }
                }
                cartItems=newList
            }catch(e:Exception){
                errorMessage="Failed to update the quantity"
            }
        }
    }
    //we will not be using these two below functions since they will not react to the composition directly
//    fun totalPrice(): Int{
//        var sum=0
//        for(cartItem in cartItems){
//            sum+=cartItem.price*cartItem.quantity
//        }
//
//        return sum
//    }
//    fun totalQuantity(): Int{
//        var quantity=0
//        for(cartItem in cartItems){
//            quantity+=cartItem.quantity
//        }
//
//        return quantity
//    }

    val totalPrice:Int get()=cartItems.sumOf{it.price*it.quantity}
    val totalQuantity:Int get()=cartItems.sumOf { it.quantity }


    fun clearMessage(){
        successMessage=null
        errorMessage=null
    }
}