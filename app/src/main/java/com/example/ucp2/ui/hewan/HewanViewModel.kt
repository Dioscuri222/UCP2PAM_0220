package com.example.ucp2.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.remote.dto.HewanDto
import com.example.ucp2.data.remote.dto.HewanRequest
import com.example.ucp2.data.repository.HewanRepository
import com.example.ucp2.data.repository.SessionExpiredException
import com.example.ucp2.ui.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State UI tunggal untuk seluruh fitur CRUDS katalog hewan (List, Detail, Create, Edit, Search).
 */
data class HewanUiState(
    val allHewan: List<HewanDto> = emptyList(),
    val searchQuery: String = "",
    val selectedJenis: String = "Semua",
    val selectedStatus: String = "Semua",
    val selectedHewan: HewanDto? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val actionSuccess: Boolean = false,
    val sessionExpired: Boolean = false
) {
    /** Daftar hewan yang sudah disaring berdasarkan kata kunci pencarian, kategori jenis, dan status. */
    val filteredHewan: List<HewanDto>
        get() = HewanViewModel.filterHewan(allHewan, searchQuery, selectedJenis, selectedStatus)
}

/**
 * ViewModel utama manajemen katalog hewan ternak (CRUDS + JWT session expiry handling).
 * Search & filter dijalankan di sisi client karena backend ternak-be hanya menyediakan GET /hewan.
 */
class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    /** Memuat seluruh daftar katalog hewan dari GET /api/v1/hewan. */
    fun loadAllHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            hewanRepository.getAllHewan()
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, allHewan = list) }
                }
                .onFailure { err -> handleFailure(err, isSubmit = false) }
        }
    }

    /** Memuat detail satu hewan langsung dari GET /api/v1/hewan/:id agar selalu sinkron dengan DB. */
    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            hewanRepository.getHewanById(id)
                .onSuccess { hewan ->
                    _uiState.update { it.copy(isLoading = false, selectedHewan = hewan) }
                }
                .onFailure { err -> handleFailure(err, isSubmit = false) }
        }
    }

    /** Menambahkan hewan ternak baru melalui POST /api/v1/hewan setelah validasi input. */
    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validationError = validateForm(nama, jenis, tanggalLahir, hargaText)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = hargaText.trim().toLong(),
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            hewanRepository.createHewan(request)
                .onSuccess { created ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            allHewan = listOf(created) + it.allHewan,
                            infoMessage = "Hewan \"${created.nama}\" berhasil ditambahkan",
                            actionSuccess = true
                        )
                    }
                }
                .onFailure { err -> handleFailure(err, isSubmit = true) }
        }
    }

    /** Memperbarui data hewan melalui PUT /api/v1/hewan/:id. */
    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validationError = validateForm(nama, jenis, tanggalLahir, hargaText)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = hargaText.trim().toLong(),
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            hewanRepository.updateHewan(id, request)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            selectedHewan = updated,
                            allHewan = state.allHewan.map { if (it.id == id) updated else it },
                            infoMessage = "Data \"${updated.nama}\" berhasil diperbarui",
                            actionSuccess = true
                        )
                    }
                }
                .onFailure { err -> handleFailure(err, isSubmit = true) }
        }
    }

    /** Menghapus data hewan melalui DELETE /api/v1/hewan/:id. */
    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            hewanRepository.deleteHewan(id)
                .onSuccess { msg ->
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            selectedHewan = null,
                            allHewan = state.allHewan.filterNot { it.id == id },
                            infoMessage = msg,
                            actionSuccess = true
                        )
                    }
                }
                .onFailure { err -> handleFailure(err, isSubmit = true) }
        }
    }

    /** Memperbarui kata kunci pencarian real-time (fitur Search dalam CRUDS). */
    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    /** Mengubah filter kategori jenis hewan (Semua, Sapi, Kambing, Domba, Ayam, Lainnya). */
    fun onJenisFilterChange(jenis: String) {
        _uiState.update { it.copy(selectedJenis = jenis) }
    }

    /** Mengubah filter status ketersediaan (Semua, tersedia, terjual). */
    fun onStatusFilterChange(status: String) {
        _uiState.update { it.copy(selectedStatus = status) }
    }

    /** Menghapus pesan error/info setelah ditampilkan di UI. */
    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    /** Mengonsumsi event sukses create/update/delete agar navigasi kembali tidak berulang. */
    fun consumeActionSuccess() {
        _uiState.update { it.copy(actionSuccess = false) }
    }

    /** Mengonsumsi event sesi kedaluwarsa setelah user diarahkan ke layar Login. */
    fun consumeSessionExpired() {
        _uiState.update { it.copy(sessionExpired = false, allHewan = emptyList(), selectedHewan = null) }
    }

    /** Mengosongkan pilihan hewan saat membuka form tambah baru. */
    fun clearSelectedHewan() {
        _uiState.update { it.copy(selectedHewan = null, errorMessage = null) }
    }

    /** Penanganan error terpusat: menandai sessionExpired bila backend menolak token (401/403). */
    private fun handleFailure(err: Throwable, isSubmit: Boolean) {
        val expired = err is SessionExpiredException
        _uiState.update {
            it.copy(
                isLoading = if (!isSubmit) false else it.isLoading,
                isSubmitting = if (isSubmit) false else it.isSubmitting,
                errorMessage = err.message ?: "Terjadi kesalahan",
                sessionExpired = expired
            )
        }
    }

    companion object {
        val KATEGORI_JENIS = listOf("Semua", "Sapi", "Kambing", "Domba", "Ayam", "Lainnya")
        val JENIS_PRESET = listOf("Sapi", "Kambing", "Domba", "Ayam")

        /**
         * Fungsi murni untuk menyaring katalog hewan berdasarkan query pencarian, jenis, dan status.
         * Dipisah sebagai fungsi statis agar dapat diuji langsung melalui JUnit tanpa Android Context.
         */
        fun filterHewan(
            list: List<HewanDto>,
            query: String,
            selectedJenis: String,
            selectedStatus: String
        ): List<HewanDto> {
            val cleanQuery = query.trim().lowercase()
            return list.filter { hewan ->
                val matchesQuery = cleanQuery.isEmpty() ||
                    hewan.nama.lowercase().contains(cleanQuery) ||
                    hewan.jenis.lowercase().contains(cleanQuery)

                val matchesJenis = when {
                    selectedJenis.equals("Semua", ignoreCase = true) -> true
                    selectedJenis.equals("Lainnya", ignoreCase = true) ->
                        JENIS_PRESET.none { preset -> hewan.jenis.equals(preset, ignoreCase = true) }
                    else -> hewan.jenis.equals(selectedJenis, ignoreCase = true)
                }

                val matchesStatus = selectedStatus.equals("Semua", ignoreCase = true) ||
                    hewan.status.equals(selectedStatus, ignoreCase = true)

                matchesQuery && matchesJenis && matchesStatus
            }
        }

        /** Validasi form tambah/edit hewan sebelum dikirim ke backend. */
        fun validateForm(
            nama: String,
            jenis: String,
            tanggalLahir: String,
            hargaText: String
        ): String? {
            val cleanHarga = hargaText.trim().toLongOrNull()
            return when {
                nama.trim().isEmpty() -> "Nama hewan wajib diisi"
                jenis.trim().isEmpty() -> "Jenis hewan wajib diisi"
                cleanHarga == null || cleanHarga <= 0L -> "Harga harus berupa angka lebih dari 0"
                cleanHarga > Int.MAX_VALUE -> "Harga melebihi batas maksimal database (Rp 2,14 miliar)"
                tanggalLahir.trim().isNotEmpty() && !Formatters.isValidIsoDate(tanggalLahir) ->
                    "Format tanggal lahir harus YYYY-MM-DD (contoh: 2023-05-20)"
                else -> null
            }
        }

        /** Factory manual untuk membuat HewanViewModel tanpa Hilt/Koin. */
        fun factory(hewanRepository: HewanRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HewanViewModel(hewanRepository) as T
                }
            }
    }
}
