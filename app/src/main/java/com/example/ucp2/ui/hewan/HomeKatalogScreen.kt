package com.example.ucp2.ui.hewan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ucp2.data.remote.dto.HewanDto
import com.example.ucp2.ui.components.ConfirmActionDialog
import com.example.ucp2.ui.components.StateMessageCard
import com.example.ucp2.ui.components.StatusBadge
import com.example.ucp2.ui.components.TernakHeaderGradient
import com.example.ucp2.ui.components.iconForJenisHewan
import com.example.ucp2.ui.theme.BorderSoft
import com.example.ucp2.ui.theme.IceBackground
import com.example.ucp2.ui.theme.NavyAccent
import com.example.ucp2.ui.theme.NavyContainer
import com.example.ucp2.ui.theme.NavyPrimary
import com.example.ucp2.ui.theme.SurfaceWhite
import com.example.ucp2.ui.theme.TextOnDark
import com.example.ucp2.ui.theme.TextOnDarkMuted
import com.example.ucp2.ui.theme.TextPrimary
import com.example.ucp2.ui.theme.TextSecondary
import com.example.ucp2.ui.util.Formatters

/**
 * Layar Katalog Utama TernakKU (mengadaptasi Referensi_SoundVault 08B Classic Blue).
 * Menampilkan header pencarian, filter kategori jenis & status, grid 2 kolom katalog hewan,
 * tombol tambah data baru, refresh manual, serta dialog konfirmasi logout.
 */
@Composable
fun HomeKatalogScreen(
    username: String,
    viewModel: HewanViewModel,
    onAddClick: () -> Unit,
    onHewanClick: (Int) -> Unit,
    onLogoutConfirmed: () -> Unit,
    onSessionExpired: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Muat ulang katalog setiap kali layar Home pertama kali dibuka
    LaunchedEffect(Unit) {
        viewModel.loadAllHewan()
    }

    // Jika backend mengembalikan HTTP 401/403, otomatis keluarkan user ke layar Login
    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) {
            viewModel.consumeSessionExpired()
            onSessionExpired()
        }
    }

    // Tampilkan feedback pesan sukses/error sementara di Snackbar
    LaunchedEffect(uiState.infoMessage, uiState.errorMessage) {
        val msg = uiState.infoMessage ?: uiState.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = "Keluar dari TernakKU?",
            message = "Sesi JWT Anda akan dihapus dari perangkat ini. Anda perlu login kembali untuk mengakses katalog.",
            confirmLabel = "Keluar",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogoutConfirmed()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Scaffold(
        containerColor = IceBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Header Classic Deep Blue berisi judul, tombol aksi, search bar, dan tab kategori
            CatalogHeader(
                username = username,
                searchQuery = uiState.searchQuery,
                selectedJenis = uiState.selectedJenis,
                onSearchChange = viewModel::onSearchQueryChange,
                onJenisSelect = viewModel::onJenisFilterChange,
                onAddClick = onAddClick,
                onRefreshClick = viewModel::loadAllHewan,
                onLogoutClick = { showLogoutDialog = true }
            )

            // Konten utama: status loading, error jaringan, kosong, atau grid 2 kolom katalog
            when {
                uiState.isLoading && uiState.allHewan.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NavyPrimary)
                    }
                }

                uiState.allHewan.isEmpty() && !uiState.errorMessage.isNullOrBlank() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        StateMessageCard(
                            icon = Icons.Rounded.CloudOff,
                            title = "Gagal Memuat Katalog",
                            subtitle = uiState.errorMessage ?: "Periksa koneksi backend ternak-be.",
                            actionLabel = "Coba Lagi",
                            onAction = viewModel::loadAllHewan
                        )
                    }
                }

                else -> {
                    val displayedList = uiState.filteredHewan
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Banner CTA cepat tambah ternak (mengadaptasi banner promosi SoundVault 08B)
                        item(span = { GridItemSpan(2) }) {
                            QuickAddBanner(onAddClick = onAddClick)
                        }

                        // Filter status (Semua / Tersedia / Terjual) dan jumlah item
                        item(span = { GridItemSpan(2) }) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Katalog Terbaru",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${displayedList.size} hewan",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = NavyPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        "Semua" to "Semua",
                                        "tersedia" to "Tersedia",
                                        "terjual" to "Terjual"
                                    ).forEach { (value, label) ->
                                        val selected = uiState.selectedStatus.equals(value, ignoreCase = true)
                                        FilterChip(
                                            selected = selected,
                                            onClick = { viewModel.onStatusFilterChange(value) },
                                            label = { Text(label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NavyPrimary,
                                                selectedLabelColor = Color.White,
                                                containerColor = SurfaceWhite,
                                                labelColor = TextSecondary
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = selected,
                                                borderColor = BorderSoft
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        if (displayedList.isEmpty()) {
                            item(span = { GridItemSpan(2) }) {
                                StateMessageCard(
                                    icon = Icons.Rounded.Inventory2,
                                    title = "Belum Ada Hewan Ditemukan",
                                    subtitle = if (uiState.searchQuery.isNotBlank() ||
                                        uiState.selectedJenis != "Semua" ||
                                        uiState.selectedStatus != "Semua"
                                    ) {
                                        "Coba ubah kata kunci pencarian atau reset filter kategori."
                                    } else {
                                        "Tambahkan hewan ternak pertama Anda ke dalam katalog."
                                    },
                                    actionLabel = if (uiState.allHewan.isEmpty()) "Tambah Hewan" else "Reset Filter",
                                    onAction = {
                                        if (uiState.allHewan.isEmpty()) {
                                            onAddClick()
                                        } else {
                                            viewModel.onSearchQueryChange("")
                                            viewModel.onJenisFilterChange("Semua")
                                            viewModel.onStatusFilterChange("Semua")
                                        }
                                    }
                                )
                            }
                        } else {
                            items(displayedList, key = { it.id }) { hewan ->
                                HewanCatalogCard(
                                    hewan = hewan,
                                    onClick = { onHewanClick(hewan.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Header biru gradasi dengan kontrol tambah, refresh, logout, search bar, dan tab jenis hewan. */
@Composable
private fun CatalogHeader(
    username: String,
    searchQuery: String,
    selectedJenis: String,
    onSearchChange: (String) -> Unit,
    onJenisSelect: (String) -> Unit,
    onAddClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(TernakHeaderGradient)
            .statusBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "TernakKU • Manajemen Peternakan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextOnDarkMuted
                )
                Text(
                    text = "Katalog Ternak",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextOnDark
                )
                Text(
                    text = "Halo, $username",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextOnDarkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeaderActionCircle(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Tambah hewan",
                    backgroundColor = NavyAccent,
                    onClick = onAddClick
                )
                HeaderActionCircle(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "Muat ulang katalog",
                    backgroundColor = Color.White.copy(alpha = 0.14f),
                    onClick = onRefreshClick
                )
                HeaderActionCircle(
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = "Logout",
                    backgroundColor = Color.White.copy(alpha = 0.14f),
                    onClick = onLogoutClick
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search bar transparan gelap sesuai referensi SoundVault 08B
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            color = Color.Black.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = TextOnDarkMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Cari \"Sapi\", \"Kambing\", nama ternak...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextOnDarkMuted.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextOnDark),
                        cursorBrush = SolidColor(TextOnDark),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hapus pencarian",
                            tint = TextOnDarkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Strip kategori jenis hewan
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(HewanViewModel.KATEGORI_JENIS) { kategori ->
                val isSelected = selectedJenis.equals(kategori, ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.clickable { onJenisSelect(kategori) }
                ) {
                    Text(
                        text = kategori,
                        color = if (isSelected) NavyPrimary else TextOnDark,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderActionCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = backgroundColor,
        modifier = Modifier.size(40.dp)
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = TextOnDark,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** Banner aksi cepat untuk menambahkan data ternak baru dari layar utama. */
@Composable
private fun QuickAddBanner(onAddClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(NavyPrimary, NavyAccent)))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "INVENTARIS PETERNAKAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextOnDarkMuted
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Catat & Kelola Stok Ternak",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextOnDark
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceWhite,
                modifier = Modifier.clickable(onClick = onAddClick)
            ) {
                Text(
                    text = "+ Tambah",
                    color = NavyPrimary,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                )
            }
        }
    }
}

/** Kartu 1 item hewan dalam grid 2 kolom (mengadaptasi gaya kartu produk SoundVault 08B). */
@Composable
private fun HewanCatalogCard(
    hewan: HewanDto,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Area visual ikon hewan + status badge di sudut kiri atas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavyContainer)
                    .padding(8.dp)
            ) {
                StatusBadge(
                    status = hewan.status,
                    modifier = Modifier.align(Alignment.TopStart)
                )
                Icon(
                    imageVector = iconForJenisHewan(hewan.jenis),
                    contentDescription = hewan.jenis,
                    tint = NavyPrimary.copy(alpha = 0.78f),
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = hewan.jenis,
                style = MaterialTheme.typography.labelSmall,
                color = NavyAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = hewan.nama,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Lahir: ${Formatters.formatTanggal(hewan.tanggalLahir)}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Formatters.formatCompactRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NavyPrimary),
                    color = Color.Transparent
                ) {
                    Text(
                        text = "Detail",
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
