package com.example.fashionverse.profile

import UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.auth.User
import kotlinx.coroutines.tasks.await

class profileRepository{
    private val firestore= FirebaseFirestore.getInstance()


    suspend fun getUserProfile(userId: String):UserProfile{
        val document=firestore.collection("users")
            .document(userId)
            .collection("profile")
            .document("data") // single fixed document name
            .get()
            .await()

        if(!document.exists()){
            return UserProfile(userId = userId)
        }


        return UserProfile(
            userId=userId,
            name=document.getString("name")?:"",
            phone=document.getString("phone")?:"",
            address=document.getString("address")?:"",
            profileImageUrl = document.getString("profileImageUrl")?:""
        )
    }


    suspend fun saveUserProfile(userProfile: UserProfile){
        val profileMap=hashMapOf(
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
}