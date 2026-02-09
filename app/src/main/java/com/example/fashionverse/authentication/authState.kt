package com.example.fashionverse.authentication

sealed class AuthState{
    object loading: AuthState()
    data class Authenticated(
        val userId: String
    ): AuthState()
    object Unauthenticated: AuthState()
    data class Error(
        val message: String
    ): AuthState()
}