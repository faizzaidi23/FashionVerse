package com.example.fashionverse.styleAssistant

import com.example.fashionverse.data.Product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class Recommendation(
    val product: Product,
    val reason: String
)

class StyleAssistantRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun getAllProducts(): List<Product> {
        val snapshot = firestore.collection("products").get().await()
        return snapshot.documents.map { doc ->
            Product(
                id = doc.id,
                title = doc.getString("title") ?: "",
                price = (doc.getLong("price") ?: 0).toInt(),
                photos = doc.get("photos") as? List<String> ?: emptyList(),
                colors = doc.get("colors") as? List<String> ?: emptyList(),
                brand = doc.getString("brand") ?: "",
                category = doc.get("category") as? List<String> ?: emptyList(),
                inStock = doc.getBoolean("inStock") ?: true
            )
        }.filter { it.inStock }
    }

    suspend fun getRecommendations(
        userMessage: String,
        products: List<Product>
    ): List<Recommendation> = withContext(Dispatchers.IO) {

        val productContext = products.joinToString("\n") { p ->
            "ID:${p.id} | Title:${p.title} | Brand:${p.brand} | Price:₹${p.price} | Category:${p.category.joinToString(",")} | Colors:${p.colors.joinToString(",")}"
        }

        val prompt = """
        You are a fashion assistant for an Indian fashion app.
        Here are the available products:
        $productContext
        
        User request: $userMessage
        
        Recommend 1-3 most suitable products. Respond ONLY in this JSON format, no other text, no markdown:
        {"recommendations":[{"id":"product_id","reason":"brief reason"}]}
        If no products match, return: {"recommendations":[]}
    """.trimIndent()

        val requestBody = JSONObject().apply {
            put("model", "llama-3.3-70b-versatile")
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
        }.toString().toRequestBody("application/json".toMediaTypeOrNull())

        val request = Request.Builder()
            .url("https://api.groq.com/openai/v1/chat/completions")
            .addHeader("Authorization", "Bearer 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")
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: return@withContext emptyList()

        val jsonResponse = JSONObject(responseBody)
        if (jsonResponse.has("error")) {
            throw Exception(jsonResponse.getJSONObject("error").getString("message"))
        }
        val text = jsonResponse
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")

        val clean = text.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val recommendationsJson = JSONObject(clean).getJSONArray("recommendations")
        val result = mutableListOf<Recommendation>()

        for (i in 0 until recommendationsJson.length()) {
            val item = recommendationsJson.getJSONObject(i)
            val productId = item.getString("id")
            val reason = item.getString("reason")
            val product = products.find { it.id == productId }
            if (product != null) {
                result.add(Recommendation(product, reason))
            }
        }

        result
    }
}