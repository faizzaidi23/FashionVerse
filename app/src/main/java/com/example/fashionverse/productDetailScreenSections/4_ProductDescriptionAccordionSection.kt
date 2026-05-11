package com.example.fashionverse.productDetailScreenSections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionverse.data.Product

@Composable
fun ProductDescriptionAccordionSection(product: Product) {

    var showDescription by remember { mutableStateOf(false) }
    var showMaterial by remember { mutableStateOf(false) }
    var showCare by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        // Description
        HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
        AccordionItem(
            title = "DESCRIPTION",
            isExpanded = showDescription,
            onToggle = { showDescription = !showDescription }
        ) {
            Text(
                text = product.description,
                fontSize = 14.sp,
                color = Color(0xFF666666),
                lineHeight = 22.sp,
                modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)
            )
        }

        // Material & Fit
        if (!product.material.isNullOrEmpty()) {
            HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
            AccordionItem(
                title = "MATERIAL & FIT",
                isExpanded = showMaterial,
                onToggle = { showMaterial = !showMaterial }
            ) {
                Column(modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)) {
                    Text(
                        text = product.material,
                        fontSize = 14.sp,
                        color = Color(0xFF666666)
                    )
                    if (!product.dimensions.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Dimensions: ${product.dimensions}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        // Care Instructions
        if (!product.careInstructions.isNullOrEmpty()) {
            HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
            AccordionItem(
                title = "CARE INSTRUCTIONS",
                isExpanded = showCare,
                onToggle = { showCare = !showCare }
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    product.careInstructions.forEach { instruction ->
                        Row {
                            Text(
                                text = "•",
                                fontSize = 14.sp,
                                color = Color(0xFF666666),
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = instruction,
                                fontSize = 14.sp,
                                color = Color(0xFF666666)
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
    }
}

@Composable
private fun AccordionItem(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle() }
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                letterSpacing = 0.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Icon(
                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                modifier = Modifier.size(20.dp)
            )
        }
        AnimatedVisibility(visible = isExpanded) {
            content()
        }
    }
}
