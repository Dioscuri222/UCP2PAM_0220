package com.example.ucp2.ui.hewan

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.ucp2.ui.theme.BorderSoft
import com.example.ucp2.ui.theme.DangerRed
import com.example.ucp2.ui.theme.IceBackground
import com.example.ucp2.ui.theme.NavyPrimary
import com.example.ucp2.ui.theme.StatusAvailableBg
import com.example.ucp2.ui.theme.StatusAvailableText
import com.example.ucp2.ui.theme.StatusSoldBg
import com.example.ucp2.ui.theme.StatusSoldText
import com.example.ucp2.ui.theme.SurfaceWhite
import com.example.ucp2.ui.theme.TextOnDark
import com.example.ucp2.ui.theme.TextOnDarkMuted
import com.example.ucp2.ui.theme.TextPrimary
import com.example.ucp2.ui.theme.TextSecondary
import com.example.ucp2.ui.util.Formatters
import java.time.Instant
import java.time.ZoneOffset

/**
 * Layar Form reusable untuk Tambah Hewan (hewanId == null) dan Edit Hewan (hewanId != null).
 * Pendekatan "The Lazy Way": satu layar menangani POST /hewan maupun PUT /hewan/:id
 * dengan validasi tanggal ISO YYYY-MM-DD, DatePicker Material 3, dan preview harga Rupiah.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    hewanId: Int?,
    viewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onSessionExpired: () -> Unit
) {
    val isEditMode = hewanId != null
    val uiState by viewModel.uiState.collectAsState()

    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var tanggalLahir by rememberSaveable { mutableStateOf("") }
    var hargaText by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("tersedia") }
    var prefilled by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Jika mode Edit, pastikan detail hewan dimuat; jika mode Tambah, bersihkan state lama
    LaunchedEffect(hewanId) {
        viewModel.clearMessages()
        if (hewanId != null) {
            if (uiState.selectedHewan?.id != hewanId) {
                viewModel.loadHewanById(hewanId)
            }
        } else {
            viewModel.clearSelectedHewan()
        }
    }

    // Isi otomatis kolom form satu kali saat data mode Edit tersedia
    LaunchedEffect(uiState.selectedHewan, hewanId) {
        val current = uiState.selectedHewan
        if (isEditMode && current != null && current.id == hewanId && !prefilled) {
            nama = current.nama
            jenis = current.jenis
            tanggalLahir = current.tanggalLahir?.take(10).orEmpty()
            hargaText = current.harga.toString()
            status = current.status
            prefilled = true
        }
    }

    // Kembali ke layar sebelumnya setelah create/update sukses
    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess) {
            viewModel.consumeActionSuccess()
            onNavigateBack()
        }
    }

    // Arahkan ke Login apabila token ditolak backend (401/403)
    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) {
            viewModel.consumeSessionExpired()
            onSessionExpired()
        }
    }

    // Dialog pemilih tanggal Material 3 yang menghasilkan format YYYY-MM-DD (sesuai Sequelize DATEONLY)
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            tanggalLahir = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = NavyPrimary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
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
                .height(190.dp)
                .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                .background(TernakHeaderGradient)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.size(40.dp)
                ) {
                    IconButton(onClick = onNavigateBack) {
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
                        text = if (isEditMode) "Edit Hewan Ternak" else "Tambah Hewan Ternak",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextOnDark
                    )
                    Text(
                        text = if (isEditMode) {
                            "Perbarui informasi stok di database"
                        } else {
                            "Lengkapi data hewan baru untuk katalog"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextOnDarkMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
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
                        value = nama,
                        onValueChange = {
                            nama = it
                            if (uiState.errorMessage != null) viewModel.clearMessages()
                        },
                        label = "Nama Hewan",
                        placeholder = "Contoh: Sapi Limousin Super",
                        leadingIcon = Icons.Rounded.Pets,
                        enabled = !uiState.isSubmitting,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    // Preset cepat jenis hewan + input bebas jika jenis lain (mis. Kerbau/Bebek)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Pilih Jenis Cepat",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(HewanViewModel.JENIS_PRESET) { preset ->
                                val selected = jenis.equals(preset, ignoreCase = true)
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        jenis = preset
                                        if (uiState.errorMessage != null) viewModel.clearMessages()
                                    },
                                    label = { Text(preset) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NavyPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    TernakTextField(
                        value = jenis,
                        onValueChange = {
                            jenis = it
                            if (uiState.errorMessage != null) viewModel.clearMessages()
                        },
                        label = "Jenis Hewan",
                        placeholder = "Sapi, Kambing, Domba, Ayam...",
                        leadingIcon = Icons.Rounded.Category,
                        enabled = !uiState.isSubmitting,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    TernakTextField(
                        value = tanggalLahir,
                        onValueChange = {
                            tanggalLahir = it
                            if (uiState.errorMessage != null) viewModel.clearMessages()
                        },
                        label = "Tanggal Lahir (YYYY-MM-DD)",
                        placeholder = "2023-05-20 (opsional)",
                        leadingIcon = Icons.Rounded.CalendarMonth,
                        enabled = !uiState.isSubmitting,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        trailingContent = {
                            IconButton(
                                onClick = { showDatePicker = true },
                                enabled = !uiState.isSubmitting
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = "Pilih tanggal lahir",
                                    tint = NavyPrimary
                                )
                            }
                        }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TernakTextField(
                            value = hargaText,
                            onValueChange = { input ->
                                // Terima hanya digit angka agar sesuai kolom INTEGER di MySQL
                                hargaText = input.filter { it.isDigit() }
                                if (uiState.errorMessage != null) viewModel.clearMessages()
                            },
                            label = "Harga (Rupiah)",
                            placeholder = "Contoh: 25000000",
                            leadingIcon = Icons.Rounded.AttachMoney,
                            enabled = !uiState.isSubmitting,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            )
                        )
                        hargaText.toLongOrNull()?.takeIf { it > 0L }?.let { nominal ->
                            Text(
                                text = "Pratinjau: ${Formatters.formatRupiah(nominal)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NavyPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                        }
                    }

                    // Pemilih status ketersediaan sesuai ENUM('tersedia', 'terjual') pada Sequelize
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Status Ketersediaan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatusChoiceCard(
                                label = "Tersedia",
                                selected = status == "tersedia",
                                selectedBg = StatusAvailableBg,
                                selectedText = StatusAvailableText,
                                onClick = { status = "tersedia" },
                                modifier = Modifier.weight(1f)
                            )
                            StatusChoiceCard(
                                label = "Terjual",
                                selected = status == "terjual",
                                selectedBg = StatusSoldBg,
                                selectedText = StatusSoldText,
                                onClick = { status = "terjual" },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    TernakPrimaryButton(
                        text = if (isEditMode) "Perbarui Data Hewan" else "Simpan Hewan Baru",
                        isLoading = uiState.isSubmitting,
                        onClick = {
                            if (hewanId != null) {
                                viewModel.updateHewan(hewanId, nama, jenis, tanggalLahir, hargaText, status)
                            } else {
                                viewModel.createHewan(nama, jenis, tanggalLahir, hargaText, status)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChoiceCard(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedText: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) selectedBg else IceBackground,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) selectedText else BorderSoft
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) selectedText else TextPrimary
            )
        }
    }
}
