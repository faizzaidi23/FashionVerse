package com.example.fashionverse.authentication

import kotlinx.coroutines.flow.StateFlow

/*
The interface says:
Any auth system must support these actions and states
and implementation says this is how the firebase does it

benefits-->
testing-->we can fake auth without firebase
replace firebase later-->when client asks: can we use Auth0--> we do not rewrite ViewModels
Decoupling-->ViewModel does not care about firebase

*/

interface AuthRepository{
    val authState:StateFlow<AuthState> // lets any screen observe login/logout/auto login
    suspend fun login(
        email:String,
        password: String
    )
    suspend fun loginWithGoogle(idToken:String)
    suspend fun register(
        name:String,
        email: String,
        password: String
    )
    suspend fun logout()

    suspend fun updateUserProfile(
        displayName:String?=null,
        photoUrl:String?=null
    )
}