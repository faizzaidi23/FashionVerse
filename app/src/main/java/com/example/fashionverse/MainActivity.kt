package com.example.fashionverse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.fashionverse.Navigation.AuthNavigation
import com.example.fashionverse.ui.theme.FashionVerseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FashionVerseTheme {
                AuthNavigation()
            }
        }
    }
}
