package com.example.fashionverse

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.fashionverse.Navigation.AuthNavigation
import com.example.fashionverse.ui.theme.FashionVerseTheme
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        migrateProducts()
        enableEdgeToEdge()
        setContent {
            FashionVerseTheme {
                AuthNavigation()
            }
        }
    }

    private fun migrateProducts(){
        val db= FirebaseFirestore.getInstance()
        CoroutineScope(Dispatchers.IO).launch{
            try{
                val result=db.collection("products").get().await()

                for(document in result){
                    val  updates=mutableMapOf<String,Any>()

                    if(!document.contains("sizes")){
                        updates["sizes"]=emptyList<String>()
                    }
                    if(!document.contains("colors")){
                        updates["colors"]=emptyList<String>()
                    }
                    if(!document.contains("brand")){
                        updates["brand"] = ""
                    }
                    if(!document.contains("category")){
                        updates["category"]=emptyList<String>()
                    }
                    if(!document.contains("inStock")){
                        updates["inStock"]=true
                    }

                    if(updates.isNotEmpty()){
                        db.collection("products")
                            .document(document.id)
                            .update(updates)
                            .await()
                    }
                }
            }catch(e:Exception){
                Log.e("Migration","Migration failed:${e.message}")
            }
        }
    }
}
