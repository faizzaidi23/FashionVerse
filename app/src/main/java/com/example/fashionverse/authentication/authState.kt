package com.example.fashionverse.authentication

sealed class AuthState{
    object Loading: AuthState()
    data class Authenticated(
        val userId: String,
        val email:String?=null,
        val displayName:String?=null
    ): AuthState()
    object Unauthenticated: AuthState()
    data class Error(
        val message: String
    ): AuthState()
}