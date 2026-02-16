package com.example.fashionverse.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionverse.Sections.HomeScreenBanner
import com.example.fashionverse.Sections.HomeScreenHeaderSection
import com.example.fashionverse.authentication.AuthState // NEW
import com.example.fashionverse.authentication.AuthViewModel // NEW

@Composable
fun HomeScreen(
    viewModel: AuthViewModel // NEW: Accept viewModel to handle logout
){
    val authState by viewModel.authState.collectAsState()

    Scaffold(
        modifier=Modifier.fillMaxSize().padding(top=30.dp),
        topBar = { HomeScreenHeaderSection() }
    ){internalPadding->
        Column(
            modifier=Modifier.padding(internalPadding).fillMaxSize()
        ){

                HomeScreenBanner(
                    modifier=Modifier.weight(1f)
                )


        }


    }
}