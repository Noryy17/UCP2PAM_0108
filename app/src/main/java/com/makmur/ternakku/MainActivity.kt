package com.makmur.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.makmur.ternakku.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Scaffold { inset ->
                    Column(Modifier.fillMaxSize().padding(inset).padding(16.dp)) {
                        var info by remember { mutableStateOf("") }
                        LoginScreen(false) { email, _ -> info = "Form terbaca: $email" }
                        Text(info)
                    }
                }
            }
        }
    }
}