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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ucp2.data.remote.dto.HewanDto
import com.example.ucp2.ui.components.ConfirmActionDialog
import com.example.ucp2.ui.components.StateMessageCard
import com.example.ucp2.ui.components.StatusBadge
import com.example.ucp2.ui.components.TernakHeaderGradient
import com.example.ucp2.ui.components.iconForJenisHewan
import com.example.ucp2.ui.theme.BorderSoft
import com.example.ucp2.ui.theme.DangerRed
import com.example.ucp2.ui.theme.IceBackground
import com.example.ucp2.ui.theme.NavyAccent
import com.example.ucp2.ui.theme.NavyPrimary
import com.example.ucp2.ui.theme.SurfaceMuted
import com.example.ucp2.ui.theme.SurfaceWhite
import com.example.ucp2.ui.theme.TextOnDark
import com.example.ucp2.ui.theme.TextOnDarkMuted
import com.example.ucp2.ui.theme.TextPrimary
import com.example.ucp2.ui.theme.TextSecondary
import com.example.ucp2.ui.util.Formatters

/**
 * Layar Detail Hewan Ternak (mengadaptasi Referensi_SoundVault 09B Item Detail).
 * Mengambil data terbaru via GET /api/v1/hewan/:id dan menyediakan aksi Edit serta Hapus.
 */
@Composable
fun DetailHewanScreen(
    hewanId: Int,
    viewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onSessionExpired: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Ambil detail hewan berdasarkan ID setiap kali layar dibuka
    LaunchedEffect(hewanId) {
        viewModel.loadHewanById(hewanId)
    }

    // Kembali ke katalog setelah penghapusan berhasil
    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess) {
            viewModel.consumeActionSuccess()
            onNavigateBack()
        }
    }

    // Arahkan ke Login apabila JWT ditolak backend (401/403)
    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) {
            viewModel.consumeSessionExpired()
            onSessionExpired()
        }
    }

    val hewan = uiState.selectedHewan?.takeIf { it.id == hewanId }

    if (showDeleteDialog && hewan != null) {
        ConfirmActionDialog(
            title = "Hapus Data Hewan?",
            message = "Hewan \"${hewan.nama}\" akan dihapus permanen dari database katalog TernakKU.",
            confirmLabel = "Hapus",
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteHewan(hewan.id)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        containerColor = IceBackground,
        bottomBar = {
            if (hewan != null) {
                Surface(
                    color = SurfaceWhite,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            enabled = !uiState.isSubmitting,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, DangerRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Hapus", fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { onEditClick(hewan.id) },
                            enabled = !uiState.isSubmitting,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            if (uiState.isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Edit Data", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            uiState.isLoading && hewan == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NavyPrimary)
                }
            }

            hewan == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    StateMessageCard(
                        icon = Icons.Rounded.ErrorOutline,
                        title = "Data Hewan Tidak Tersedia",
                        subtitle = uiState.errorMessage ?: "Data mungkin sudah dihapus.",
                        actionLabel = "Kembali",
                        onAction = onNavigateBack
                    )
                }
            }

            else -> {
                DetailContent(
                    hewan = hewan,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding()),
                    onNavigateBack = onNavigateBack
                )
            }
        }
    }
}

@Composable
private fun DetailContent(
    hewan: HewanDto,
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .background(TernakHeaderGradient)
    ) {
        // Bagian Hero Biru Tua + tombol kembali + ikon hewan + badge status
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.CenterStart)
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextOnDark
                        )
                    }
                }
                Text(
                    text = "Detail Hewan Ternak",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextOnDark,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Icon(
                imageVector = iconForJenisHewan(hewan.jenis),
                contentDescription = hewan.jenis,
                tint = TextOnDark.copy(alpha = 0.92f),
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(status = hewan.status)
                Surface(
                    color = NavyAccent,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = hewan.jenis.uppercase(),
                        color = TextOnDark,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }

        // Lembar putih melengkung berisi harga & spesifikasi teknis hewan
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = IceBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "KATALOG TERNAKKU • #${hewan.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyAccent
                    )
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = Formatters.formatRupiah(hewan.harga),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NavyPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Text(
                    text = "Informasi Hewan Ternak",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )

                // Grid 2x2 spesifikasi sesuai acuan SoundVault 09B
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SpecTile(
                        label = "Jenis Ternak",
                        value = hewan.jenis,
                        modifier = Modifier.weight(1f)
                    )
                    SpecTile(
                        label = "Tanggal Lahir",
                        value = Formatters.formatTanggal(hewan.tanggalLahir),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SpecTile(
                        label = "Status Stok",
                        value = if (hewan.status.equals("tersedia", true)) "Tersedia" else "Terjual",
                        modifier = Modifier.weight(1f)
                    )
                    SpecTile(
                        label = "Kode Katalog",
                        value = "TRN-${hewan.id.toString().padStart(3, '0')}",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Kartu riwayat pencatatan database (createdAt / updatedAt)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderSoft)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SurfaceMuted,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Sinkronisasi Database MySQL",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "Diperbarui: ${Formatters.formatTanggal(hewan.updatedAt ?: hewan.createdAt)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderSoft)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
