package com.example.ucp2.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.example.ucp2.ui.theme.NavyAccent
import com.example.ucp2.ui.theme.NavyPrimary
import com.example.ucp2.ui.theme.StatusSoldBg
import com.example.ucp2.ui.theme.SurfaceWhite
import com.example.ucp2.ui.theme.TextOnDark
import com.example.ucp2.ui.theme.TextOnDarkMuted
import com.example.ucp2.ui.theme.TextPrimary
import com.example.ucp2.ui.theme.TextSecondary

/**
 * Layar Login TernakKU (mengadaptasi layout floating card dari Referensi_SoundVault 01B).
 * Menerima input email & password, lalu memicu AuthViewModel untuk mendapatkan JWT token.
 */
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // Navigasi otomatis ke Katalog setelah JWT berhasil disimpan di SessionManager
    LaunchedEffect(uiState.loginSuccess) {
        if (uiState.loginSuccess) {
            viewModel.consumeNavigationEvents()
            onLoginSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IceBackground)
            .imePadding()
    ) {
        // Latar header biru tua gradasi di bagian atas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(TernakHeaderGradient)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Ikon brand TernakKU
            Surface(
                modifier = Modifier.size(68.dp),
                shape = RoundedCornerShape(20.dp),
                color = NavyAccent.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Pets,
                        contentDescription = "Logo TernakKU",
                        tint = TextOnDark,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "TernakKU",
                style = MaterialTheme.typography.headlineMedium,
                color = TextOnDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ekosistem Manajemen Peternakan",
                style = MaterialTheme.typography.bodyMedium,
                color = TextOnDarkMuted
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Pill highlight kategori ternak
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
            ) {
                Text(
                    text = "Sapi • Kambing • Domba • Unggas",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextOnDarkMuted,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Kartu form login putih melayang di atas perbatasan header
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
                        text = "Selamat Datang Kembali",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Masuk untuk mengelola katalog dan stok hewan ternak Anda.",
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
                        text = "Masuk ke TernakKU",
                        isLoading = uiState.isLoading,
                        onClick = { viewModel.login(email, password) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            TextButton(
                onClick = {
                    viewModel.clearMessages()
                    onNavigateToRegister()
                },
                enabled = !uiState.isLoading
            ) {
                Text(
                    text = "Belum punya akun? Daftar sekarang",
                    color = NavyPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
