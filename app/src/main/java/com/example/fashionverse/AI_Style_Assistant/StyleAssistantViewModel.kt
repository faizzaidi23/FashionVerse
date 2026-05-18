package com.example.fashionverse.styleAssistant

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashionverse.data.Product
import kotlinx.coroutines.launch

class StyleAssistantViewModel(
    private val repository: StyleAssistantRepository = StyleAssistantRepository()
) : ViewModel() {

    var recommendations by mutableStateOf<List<Recommendation>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var hasSearched by mutableStateOf(false)
        private set

    private var allProducts: List<Product> = emptyList()

    fun getRecommendations(userMessage: String) {
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                hasSearched = true

                if (allProducts.isEmpty()) {
                    allProducts = repository.getAllProducts()
                }

                val enrichedMessage = "I am looking for fashion products. $userMessage. Please suggest from the available products only."
                recommendations = repository.getRecommendations(enrichedMessage, allProducts)
            } catch (e: Exception) {
                errorMessage = e.message ?: "Something went wrong. Try again."
            } finally {
                isLoading = false
            }
        }
    }
}