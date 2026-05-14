package com.example.fashionverse.profile

import UserProfile
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: profileRepository = profileRepository()
) : ViewModel() {

    var userProfile by mutableStateOf(UserProfile())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isUploadingPhoto by mutableStateOf(false)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadProfile(userId: String) {
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                userProfile = repository.getUserProfile(userId)
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to load profile"
            } finally {
                isLoading = false
            }
        }
    }

    fun saveProfile(name: String, phone: String, address: String) {
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null

                val updatedProfile = userProfile.copy(
                    name = name,
                    phone = phone,
                    address = address
                )

                repository.saveUserProfile(updatedProfile)
                userProfile = updatedProfile
                successMessage = "Profile saved successfully"
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to save profile"
            } finally {
                isLoading = false
            }
        }
    }

    // uploads photo to Cloudinary then saves URL to Firestore
    fun uploadAndSaveProfilePhoto(context: Context, imageUri: Uri) {
        viewModelScope.launch {
            try {
                isUploadingPhoto = true
                errorMessage = null

                val url = repository.uploadProfileImage(context, imageUri)

                val updatedProfile = userProfile.copy(profileImageUrl = url)
                repository.saveUserProfile(updatedProfile)
                userProfile = updatedProfile

                successMessage = "Profile photo updated"
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to upload photo"
            } finally {
                isUploadingPhoto = false
            }
        }
    }

    fun clearMessage() {
        successMessage = null
        errorMessage = null
    }
}