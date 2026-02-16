package com.example.fashionverse.Sections

import android.R.attr.contentDescription
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.fashionverse.R
import com.example.fashionverse.ui.theme.homeScreenHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenHeaderSection(){
    Row(
        modifier=Modifier.fillMaxWidth().height(60.dp).background(color= homeScreenHeader).padding(10.dp),
        horizontalArrangement = Arrangement.Center
    ){
        Image(
            modifier = Modifier.height(40.dp).width(97.dp),
            painter = painterResource(R.drawable.logo),
            contentDescription = "App Logo"
        )

    }
}