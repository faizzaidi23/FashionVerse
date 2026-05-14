package com.example.fashionverse.profile

import UserProfile
import android.content.Context
import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class profileRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun getUserProfile(userId: String): UserProfile {
        val document = firestore.collection("users")
            .document(userId)
            .collection("profile")
            .document("data")
            .get()
            .await()

        if (!document.exists()) {
            return UserProfile(userId = userId)
        }

        return UserProfile(
            userId = userId,
            name = document.getString("name") ?: "",
            phone = document.getString("phone") ?: "",
            address = document.getString("address") ?: "",
            profileImageUrl = document.getString("profileImageUrl") ?: ""
        )
    }

    suspend fun saveUserProfile(userProfile: UserProfile) {
        val profileMap = hashMapOf(
            "userId" to userProfile.userId,
            "name" to userProfile.name,
            "phone" to userProfile.phone,
            "address" to userProfile.address,
            "profileImageUrl" to userProfile.profileImageUrl
        )

        firestore.collection("users")
            .document(userProfile.userId)
            .collection("profile")
            .document("data")
            .set(profileMap)
            .await()
    }

    // uploads image to Cloudinary and returns the secure URL
    suspend fun uploadProfileImage(context: Context, imageUri: Uri): String = withContext(Dispatchers.IO) {
        val tempFile = File.createTempFile("profile_upload", ".jpg", context.cacheDir)
        context.contentResolver.openInputStream(imageUri)?.use { input ->
            tempFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: throw IllegalArgumentException("Could not read image")

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("upload_preset", "product_images_preset")
            .addFormDataPart(
                "file",
                tempFile.name,
                tempFile.asRequestBody("image/*".toMediaTypeOrNull())
            )
            .build()

        val request = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/dpf0r7gyz/image/upload")
            .post(requestBody)
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()
            ?: throw IllegalStateException("Empty response from Cloudinary")

        if (!response.isSuccessful) {
            throw IllegalStateException("Cloudinary upload failed: ${response.code}")
        }

        val json = JSONObject(responseBody)
        val secureUrl = json.getString("secure_url")

        tempFile.delete()

        secureUrl
    }
}