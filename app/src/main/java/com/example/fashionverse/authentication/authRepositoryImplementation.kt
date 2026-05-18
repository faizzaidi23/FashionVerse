package com.example.fashionverse.authentication

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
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
    private val _authState=MutableStateFlow<AuthState>(AuthState.Loading)
    override val authState:StateFlow<AuthState> =_authState

    init{
        val currentUser=firebaseAuth.currentUser
        _authState.value = if(currentUser!=null){
            AuthState.Authenticated(
                userId=currentUser.uid,
                email=currentUser.email,
                displayName=currentUser.displayName
            )
        }else{
            AuthState.Unauthenticated
        }
    }

    override suspend fun login(email: String, password: String){
        _authState.value= AuthState.Loading
        try{
            val result=firebaseAuth.signInWithEmailAndPassword(email,password).await()
            val user=result.user!!

            _authState.value= AuthState.Authenticated(
                userId=user.uid,
                email=user.email,
                displayName=user.displayName
            )
        }catch(e: Exception)
        {
            val errorMessage=when(e){
                is FirebaseAuthInvalidUserException->"No account fount with this email"
                is FirebaseAuthInvalidCredentialsException->"Invalid email or password"
                else ->e.message?:"Login Failed"
            }
            _authState.value=AuthState.Error(errorMessage)
        }
    }
    override suspend fun loginWithGoogle(idToken:String){
        _authState.value= AuthState.Loading
        try{
            val credential= GoogleAuthProvider.getCredential(idToken,null)
            val result=firebaseAuth.signInWithCredential(credential).await()
            val user=result.user!!
            _authState.value=AuthState.Authenticated(
                userId=user.uid,
                email=user.email,
                displayName=user.displayName
            )
        }catch(e: Exception){
            _authState.value=AuthState.Error(e.message?:"Google login Failed")
        }
    }
    override suspend fun register(
        name: String,
        email: String,
        password: String
    ){
        _authState.value= AuthState.Loading
        try{
            val result=firebaseAuth.createUserWithEmailAndPassword(email,password).await()
            val user=result.user!!

            //saving the user's display name to the firebase
            val profileUpdates= userProfileChangeRequest{
                displayName=name
            }
            user.updateProfile(profileUpdates).await()
            //updating the auth state with user data-- by this the authState value will be changed to authenticated
            _authState.value=AuthState.Authenticated(
                userId=user.uid,
                email=user.email,
                displayName = name
            )
        }catch(e: Exception){
            val errorMessage=when(e){
                is FirebaseAuthWeakPasswordException->"Password is too weak.Use at least 6 characters"
                is FirebaseAuthUserCollisionException->"An account with this email already exists"
                is FirebaseAuthInvalidCredentialsException->"Invalid email format"

                else->e.message?:"Registration failed"
            }
            _authState.value=AuthState.Error(errorMessage)
        }
    }

    override suspend fun logout(){
        firebaseAuth.signOut()
        _authState.value= AuthState.Unauthenticated
    }

    //for future features like profile editing
    override suspend fun updateUserProfile(name: String?, photoUrl: String?) {
        try{
            val user=firebaseAuth.currentUser?:throw Exception("No user logged in")

            val profileUpdates=userProfileChangeRequest {
                displayName?.let{this.displayName=it}
                photoUrl?.let{this.photoUri=android.net.Uri.parse(it)}
            }

            user.updateProfile(profileUpdates).await()

            _authState.value=AuthState.Authenticated(
                userId=user.uid,
                email=user.email,
                displayName = user.displayName
            )
        }catch(e:Exception){
            _authState.value= AuthState.Error(e.message?:"Failed to update profile")
        }
    }
}