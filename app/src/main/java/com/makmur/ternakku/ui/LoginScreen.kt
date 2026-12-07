package com.makmur.ternakku.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(sibuk: Boolean, masuk: (String, String) -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var sandi by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("TernakKu", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(),
            label = { Text("Email") }, singleLine = true)
        OutlinedTextField(sandi, { sandi = it }, Modifier.fillMaxWidth(),
            label = { Text("Kata sandi") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation())
        Button(onClick = { masuk(email.trim(), sandi) }, enabled = !sibuk && email.isNotBlank() && sandi.isNotEmpty()) {
            Text("Masuk")
        }
    }
}