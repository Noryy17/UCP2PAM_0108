package com.makmur.ternakku.ui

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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(
    sibuk: Boolean,
    onMasuk: (String, String) -> Unit,
    onBukaDaftar: () -> Unit,
    emailTerdaftar: String? = null
) {
    var email by rememberSaveable { mutableStateOf(emailTerdaftar.orEmpty()) }
    var sandi by remember { mutableStateOf("") }
    val fokus = LocalFocusManager.current
    val siapMasuk = email.isNotBlank() && sandi.isNotBlank() && !sibuk

    val biru = Color(0xFF116FA5)
    val tinta = Color(0xFF183546)
    val isiKolom = Color(0xFFF2F6F8)
    val bentuk = RoundedCornerShape(16.dp)

    fun kirim() {
        if (siapMasuk) {
            fokus.clearFocus()
            onMasuk(email.trim(), sandi)
        }
    }

    val warnaKolom = OutlinedTextFieldDefaults.colors(
        focusedTextColor = tinta,
        unfocusedTextColor = tinta,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = isiKolom,
        focusedBorderColor = biru,
        unfocusedBorderColor = Color(0xFFD5E1E7),
        focusedLabelColor = biru,
        unfocusedLabelColor = Color(0xFF526976),
        cursorColor = biru
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White,
        shape = RoundedCornerShape(24.dp)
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
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("Ternak")
                        withStyle(SpanStyle(color = biru)) { append("Ku") }
                    },
                    color = tinta,
                    fontSize = 40.sp,
                    lineHeight = 46.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.5).sp
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = if (emailTerdaftar != null && email == emailTerdaftar) {
                        "Akun berhasil dibuat. Masukkan kata sandi untuk masuk."
                    } else {
                        "Masuk untuk membuka katalog hewan."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF526976)
                )

                Spacer(Modifier.height(30.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    enabled = !sibuk,
                    shape = bentuk,
                    colors = warnaKolom,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = sandi,
                    onValueChange = { sandi = it },
                    label = { Text("Kata sandi") },
                    singleLine = true,
                    enabled = !sibuk,
                    shape = bentuk,
                    colors = warnaKolom,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { kirim() })
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = { kirim() },
                    enabled = siapMasuk,
                    shape = bentuk,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = biru,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFE0EDF4),
                        disabledContentColor = Color(0xFF4B6879)
                    ),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    if (sibuk) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = LocalContentColor.current
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(
                        text = if (sibuk) "Sedang masuk..." else "Masuk",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                TextButton(
                    onClick = onBukaDaftar,
                    enabled = !sibuk,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Belum punya akun? Daftar")
                }
            }
        }
    }
}