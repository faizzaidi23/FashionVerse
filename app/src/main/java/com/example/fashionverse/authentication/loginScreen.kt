package com.example.fashionverse.authentication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel=viewModel(factory= AuthViewModelFactory()),
    onRegisterClick:()-> Unit
){

    val authState by viewModel.authState.collectAsState()

    var email by remember{ mutableStateOf("") }
    var password by remember{mutableStateOf("")}

    Column(
        modifier=Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ){

        Text(
            text="Login",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(15.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {email=it},
            label={Text("Email")}
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value=password,
            onValueChange = {password=it},
            label={Text("Password")}
        )

        Spacer(modifier=Modifier.height(20.dp))
        Button(
            onClick = {
                viewModel.login(email,password)
            }
        ){
            Text("Login", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        val annotatedString= buildAnnotatedString {
            withStyle(style= SpanStyle(fontSize = 14.sp,color=Color.Black)){
                append("New user:")
            }
            pushLink(
                LinkAnnotation.Clickable(
                    tag="register",
                    styles= TextLinkStyles(style= SpanStyle(fontSize = 28.sp,color=Color.Blue)),
                    linkInteractionListener= {
                            onRegisterClick()
                    }
                )
            )
            append("Register")

        }

        Text(text=annotatedString)



    }
}