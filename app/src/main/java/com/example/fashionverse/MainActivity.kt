package com.example.fashionverse

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.fashionverse.Navigation.AuthNavigation
import com.example.fashionverse.ui.theme.FashionVerseTheme
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.initialize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("Permissions", "Internet permission granted")
        } else {
            Log.d("Permissions", "Internet permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request permissions for Android 6+
        requestPermissions()

        // Initialize Firebase
        try {
            Firebase.initialize(this)
            Log.d("Firebase", "Firebase initialized successfully")
        } catch (e: Exception) {
            Log.e("Firebase", "Firebase initialization failed: ${e.message}")
        }

        migrateProducts()
        enableEdgeToEdge()
        setContent {
            FashionVerseTheme {
                AuthNavigation()
            }
        }
    }

    private fun requestPermissions() {
        // For Android 6+ (API 23+), check runtime permissions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.INTERNET
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.INTERNET)
            }

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_NETWORK_STATE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_NETWORK_STATE)
            }
        }
    }

    private fun migrateProducts() {
        val db = FirebaseFirestore.getInstance()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val result = db.collection("products").get().await()

                for (document in result) {
                    val updates = mutableMapOf<String, Any>()

                    if (!document.contains("sizes")) {
                        updates["sizes"] = emptyList<String>()
                    }
                    if (!document.contains("colors")) {
                        updates["colors"] = emptyList<String>()
                    }
                    if (!document.contains("brand")) {
                        updates["brand"] = ""
                    }
                    if (!document.contains("category")) {
                        updates["category"] = emptyList<String>()
                    }
                    if (!document.contains("inStock")) {
                        updates["inStock"] = true
                    }

                    if (updates.isNotEmpty()) {
                        db.collection("products")
                            .document(document.id)
                            .update(updates)
                            .await()
                    }
                }
                Log.d("Migration", "Product migration completed successfully")
            } catch (e: Exception) {
                Log.e("Migration", "Migration failed:${e.message}")
            }
        }
    }
}
