package com.example.fashionverse.productDetailScreenSections

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionverse.data.Product
import com.example.fashionverse.ui.theme.productFont


@Composable
fun ProductInfoSection(
    product: Product
){
    Column(
        modifier=Modifier.fillMaxWidth()
            .padding(horizontal=20.dp,vertical=16.dp)
    ){
      Text(text=product.title,fontSize=20.sp,color= productFont, letterSpacing = 0.5.sp)
        Spacer(modifier=Modifier.height(4.dp))
        Text(text=product.brand,fontSize=14.sp,color=Color.Gray)
        Spacer(modifier=Modifier.height(8.dp))
        Text(text="$ ${product.price}",fontSize=24.sp,color=productFont)
        Spacer(modifier=Modifier.height(12.dp))
        Text(
            text = if (product.inStock) "In Stock" else "Out of Stock",
            fontSize = 14.sp,
            color = if (product.inStock) Color(0xFF22AA22) else Color(0xFFDD2222)
        )
    }
}