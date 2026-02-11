package com.example.fashionverse.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionverse.authentication.AuthState // NEW
import com.example.fashionverse.authentication.AuthViewModel // NEW

@Composable
fun HomeScreen(
    viewModel: AuthViewModel // NEW: Accept viewModel to handle logout
){
    val authState by viewModel.authState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp), // NEW
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
        Text(
            text = "Welcome to FashionVerse!",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        if(authState is AuthState.Authenticated) {
            Text(
                text = "User ID: ${(authState as AuthState.Authenticated).userId}",
                fontSize = 14.sp
            )

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    viewModel.logout()
                }
            ) {
                Text("Logout", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}