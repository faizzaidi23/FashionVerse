package com.example.fashionverse.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository): ViewModel()
{
    val authState:StateFlow<AuthState> = authRepository.authState

    fun login(email:String,password: String){
        viewModelScope.launch{
            authRepository.login(email,password)
        }
    }

    fun loginWithGoogle(idToken:String){
        viewModelScope.launch{
            authRepository.loginWithGoogle(idToken)
        }
    }

    fun register(
        name: String,
        email: String,
        password: String
    ){
        viewModelScope.launch{
            authRepository.register(
                name=name,
                email = email,
                password = password
            )
        }
    }

    fun logout(){
        viewModelScope.launch{
            authRepository.logout()
        }
    }

    //For future features
    fun updateProfile(displayName: String?=null, photoUrl: String?=null){
        viewModelScope.launch{
            authRepository.updateUserProfile(displayName,photoUrl)
        }
    }
}