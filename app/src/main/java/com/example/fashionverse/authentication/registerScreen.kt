package com.example.fashionverse.authentication

import android.R.attr.onClick
import android.R.attr.tag
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel=viewModel(factory = AuthViewModelFactory()),
    onLoginClick:()-> Unit
){

    val authState by viewModel.authState.collectAsState()

    var name by remember{ mutableStateOf("") }
    var email by remember{mutableStateOf("")}
    var password by remember { mutableStateOf("")}
    var confirmPassword by remember{mutableStateOf("")}

    var errorMessage by remember{mutableStateOf("")}

    Column(
        modifier=Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
      Text("Create a new Account", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
      Spacer(Modifier.height(15.dp))
        OutlinedTextField(
            value = name,
            onValueChange = {name=it
                            errorMessage=""},
            label = {Text("Name")},
            singleLine = true,
            isError=errorMessage.isNotEmpty() || authState is AuthState.Error
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value=email,
            onValueChange = {email=it
                            errorMessage=""},
            label={Text("Email")},
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            isError=errorMessage.isNotEmpty() || authState is AuthState.Error
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value=password,
            onValueChange = {password=it
                            errorMessage=""},//it clears the error while typing
            label={Text("password")},
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            isError = errorMessage.isNotEmpty() || authState is AuthState.Error
        )
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value=confirmPassword,
            onValueChange = {confirmPassword=it
                            errorMessage=""},
            label={Text("Confirm Password")},
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions= KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine=true,
            isError=errorMessage.isNotEmpty() || authState is AuthState.Error
        )

        //displaying the validation errors
        if(errorMessage.isNotEmpty()){
            Spacer(Modifier.height(8.dp))
            Text(
                text=errorMessage,
                color=Color.Red,
                fontSize=14.sp
            )
        }

        //displaying the aut state errors
        if(authState is AuthState.Error){
            Spacer(Modifier.height(8.dp))
            Text(
                text=(authState as AuthState.Error).message,
                color=Color.Red,
                fontSize=14.sp
            )
        }
        Spacer(Modifier.height(5.dp))
        if(authState is AuthState.Loading){
            CircularProgressIndicator()
        }else{
                    Button(
                        onClick = {
                            when{
                                name.isBlank()->errorMessage="Name cannot be empty"
                                email.isBlank()->errorMessage="Email cannot be empty"
                                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()->
                                        errorMessage="Please enter a valid email"
                                password.isBlank()->errorMessage="Password can not be empty"
                                password.length<6->errorMessage="Password must be at least 6 digits long"
                                confirmPassword.isBlank()->errorMessage="Please confirm your password"
                                password!=confirmPassword->errorMessage="Passwords do not match"

                                else->{
                                    viewModel.register(name,email,password)
                                }
                            }

                        }
                    ){
                        Text("Create Account", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }




        val annotatedString=buildAnnotatedString {
            withStyle(style=SpanStyle(fontSize=18.sp)){
                append("Already have an account..")
            }
            pushLink (
                LinkAnnotation.Clickable(
                    tag="login",
                    styles = TextLinkStyles(style= SpanStyle(color=Color.Blue,fontSize=24.sp)),
                    linkInteractionListener = {
                        onLoginClick()
                    }
                )
            )
            append("Login")
        }

        Text(text=annotatedString)
    }
}
