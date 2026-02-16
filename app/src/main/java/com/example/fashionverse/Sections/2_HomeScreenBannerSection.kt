package com.example.fashionverse.Sections

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.fashionverse.R

@Composable
fun HomeScreenBanner(modifier:Modifier=Modifier,onBannerClick: () -> Unit = {}){
    Image(
        painter = painterResource(R.drawable.onboardingbanner),
        contentDescription = "HomeScreenBanner",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxSize()
            .clickable { onBannerClick() }
    )
}