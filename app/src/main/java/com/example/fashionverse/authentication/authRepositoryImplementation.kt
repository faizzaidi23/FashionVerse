package com.example.fashionverse.authentication

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

/*
This class talks  to the firebaseAuth
convert the firebase callbacks-->stateFlow<AuthState>


what we do here is-->
update authState whenever the firebase changes
*/

class AuthRepositoryImplementation(
    private val firebaseAuth:FirebaseAuth
): AuthRepository{
    private val _authState=MutableStateFlow<AuthState>(AuthState.loading)
    override val authState:StateFlow<AuthState> =_authState

    init{
        val currentUser=firebaseAuth.currentUser
        _authState.value = if(currentUser!=null){
            AuthState.Authenticated(currentUser.uid)
        }else{
            AuthState.Unauthenticated
        }
    }

    override suspend fun login(email: String, password: String){
        _authState.value= AuthState.loading
        try{
            val result=firebaseAuth.signInWithEmailAndPassword(email,password).await()

            _authState.value= AuthState.Authenticated(result.user!!.uid)
        }catch(e: Exception)
        {
            _authState.value= AuthState.Error(e.message?:"Login Failed")
        }
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String
    ){
        _authState.value= AuthState.loading
        try{
            val result=firebaseAuth.createUserWithEmailAndPassword(email,password).await()

            _authState.value= AuthState.Authenticated(result.user!!.uid)
        }catch(e: Exception){
            _authState.value= AuthState.Error(e.message?:"Registration Failed")
        }
    }

    override suspend fun logout(){
        firebaseAuth.signOut()
        _authState.value= AuthState.Unauthenticated
    }
}