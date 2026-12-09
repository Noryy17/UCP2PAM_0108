package com.makmur.ternakku.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun RegisterScreen(
    sibuk: Boolean,
    onDaftar: (String, String, String) -> Unit,
    onKembali: () -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var sandi by remember { mutableStateOf("") }

    val fokus = LocalFocusManager.current
    val siap = !sibuk && username.isNotBlank() && email.isNotBlank() && sandi.isNotBlank()
    val bentuk = RoundedCornerShape(16.dp)
    val biru = Color(0xFF116FA5)

    fun kirim() {
        if (siap) {
            fokus.clearFocus()
            onDaftar(username, email, sandi)
        }
    }

    BackHandler {
        if (!sibuk) onKembali()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        contentColor = Color(0xFF183546)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().imePadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Daftar akun",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    supportingText = { Text("Minimal 3 karakter, tanpa spasi") },
                    enabled = !sibuk,
                    singleLine = true,
                    shape = bentuk,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    enabled = !sibuk,
                    singleLine = true,
                    shape = bentuk,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                OutlinedTextField(
                    value = sandi,
                    onValueChange = { sandi = it },
                    label = { Text("Kata sandi") },
                    supportingText = { Text("Minimal 8 karakter") },
                    enabled = !sibuk,
                    singleLine = true,
                    shape = bentuk,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { kirim() })
                )

                Button(
                    onClick = { kirim() },
                    enabled = siap,
                    shape = bentuk,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = biru,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Text(if (sibuk) "Sedang mendaftar..." else "Daftar akun")
                }

                TextButton(
                    onClick = onKembali,
                    enabled = !sibuk,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Kembali ke login")
                }
            }
        }
    }
}