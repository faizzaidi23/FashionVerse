package com.example.fashionverse.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.auth.FirebaseAuth

class AuthViewModelFactory: ViewModelProvider.Factory{

    override fun<T: ViewModel>create(modelClass:Class<T>):T{
        if(modelClass.isAssignableFrom(AuthViewModel::class.java)){
            val firebaseAuth= FirebaseAuth.getInstance()
            val authRepository: AuthRepository= AuthRepositoryImplementation(firebaseAuth = firebaseAuth)

            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(authRepository = authRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}