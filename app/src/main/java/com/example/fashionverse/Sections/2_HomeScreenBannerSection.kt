package com.example.fashionverse.Sections

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionverse.R
import com.example.fashionverse.ui.theme.buttonColor

@Composable
fun HomeScreenBanner(modifier:Modifier=Modifier,onBannerClick: () -> Unit = {}){
    Box(modifier=Modifier.fillMaxSize()){
        Image(
            painter = painterResource(R.drawable.onboardingbanner),
            contentDescription = "HomeScreenBanner",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .fillMaxSize()
                .clickable { onBannerClick() }
        )

        Button(
            onClick = onBannerClick,
            colors= ButtonDefaults.buttonColors(
              containerColor = buttonColor,
                contentColor = Color.White
            ),
            modifier=Modifier.offset(x=102.dp,y=550.dp),
            shape= RoundedCornerShape(10.dp)
        ){
            Text("EXPLORE COLLECTION",fontSize=15.sp)

        }
    }
}