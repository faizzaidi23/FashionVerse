package com.example.fashionverse.authentication

import android.R.attr.tag
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RegisterScreen(){
    var name by remember{ mutableStateOf("") }
    var email by remember{mutableStateOf("")}
    var password by remember { mutableStateOf("")}
    var confirmPassword by remember{mutableStateOf("")}
    Column(
        modifier=Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
      Text("Create a new Account", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
      Spacer(Modifier.height(15.dp))
        OutlinedTextField(
            value = name,
            onValueChange = {name=it},
            label = {Text("Name")}
        )
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value=email,
            onValueChange = {email=it},
            label={Text("Email")}
        )
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value=password,
            onValueChange = {password=it},
            label={Text("password")}
        )
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value=confirmPassword,
            onValueChange = {confirmPassword=it},
            label={Text("Confirm Password")}
        )
        Spacer(Modifier.height(5.dp))
        Button(
            onClick = {}
        ){
            Text("Create Account", fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
                        println("Login Clicked")
                    }
                )
            )
            append("Login")
        }

        Text(text=annotatedString)
    }
}
