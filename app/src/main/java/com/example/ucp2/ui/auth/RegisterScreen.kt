package com.example.ucp2.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ucp2.ui.components.TernakHeaderGradient
import com.example.ucp2.ui.components.TernakPrimaryButton
import com.example.ucp2.ui.components.TernakTextField
import com.example.ucp2.ui.theme.DangerRed
import com.example.ucp2.ui.theme.IceBackground
import com.example.ucp2.ui.theme.NavyPrimary
import com.example.ucp2.ui.theme.StatusAvailableBg
import com.example.ucp2.ui.theme.StatusAvailableText
import com.example.ucp2.ui.theme.StatusSoldBg
import com.example.ucp2.ui.theme.SurfaceWhite
import com.example.ucp2.ui.theme.TextOnDark
import com.example.ucp2.ui.theme.TextOnDarkMuted
import com.example.ucp2.ui.theme.TextPrimary
import com.example.ucp2.ui.theme.TextSecondary

/**
 * Layar Registrasi Akun Baru TernakKU (mengadaptasi gaya Referensi_SoundVault 02B).
 * Input divalidasi oleh AuthViewModel agar sesuai dengan auth.validation.js di backend.
 */
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // Setelah registrasi berhasil (HTTP 201), kembalikan user ke layar Login
    LaunchedEffect(uiState.registerSuccess) {
        if (uiState.registerSuccess) {
            viewModel.consumeNavigationEvents()
            onRegisterSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBackground)
            .imePadding()
    ) {
        // Header biru tua melengkung
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(TernakHeaderGradient)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bar atas berisi tombol kembali ke Login
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.size(40.dp)
                ) {
                    IconButton(
                        onClick = {
                            viewModel.clearMessages()
                            onNavigateBack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextOnDark
                        )
                    }
                }
                Spacer(modifier = Modifier.size(12.dp))
                Column {
                    Text(
                        text = "Buat Akun Baru",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextOnDark
                    )
                    Text(
                        text = "Daftar untuk mengelola katalog TernakKU",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextOnDarkMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Kartu form registrasi
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Informasi Akun",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Username minimal 3 karakter tanpa spasi dan sandi minimal 8 karakter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    if (!uiState.errorMessage.isNullOrBlank()) {
                        Surface(
                            color = StatusSoldBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.errorMessage ?: "",
                                color = DangerRed,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (!uiState.successMessage.isNullOrBlank()) {
                        Surface(
                            color = StatusAvailableBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.successMessage ?: "",
                                color = StatusAvailableText,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    TernakTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            if (uiState.errorMessage != null) viewModel.clearMessages()
                        },
                        label = "Username",
                        placeholder = "contoh: peternak01",
                        leadingIcon = Icons.Rounded.Person,
                        enabled = !uiState.isLoading,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    TernakTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            if (uiState.errorMessage != null) viewModel.clearMessages()
                        },
                        label = "Email",
                        placeholder = "peternak@ternakku.id",
                        leadingIcon = Icons.Rounded.Email,
                        enabled = !uiState.isLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )
                    )

                    TernakTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            if (uiState.errorMessage != null) viewModel.clearMessages()
                        },
                        label = "Kata Sandi",
                        placeholder = "Minimal 8 karakter",
                        leadingIcon = Icons.Rounded.Lock,
                        isPassword = true,
                        enabled = !uiState.isLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    TernakPrimaryButton(
                        text = "Daftar Sekarang",
                        isLoading = uiState.isLoading,
                        onClick = { viewModel.register(username, email, password) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = {
                    viewModel.clearMessages()
                    onNavigateBack()
                },
                enabled = !uiState.isLoading
            ) {
                Text(
                    text = "Sudah punya akun? Masuk di sini",
                    color = NavyPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
