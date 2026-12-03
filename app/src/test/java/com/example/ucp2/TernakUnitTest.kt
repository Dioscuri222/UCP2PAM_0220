package com.example.ucp2

import com.example.ucp2.data.remote.ApiErrorParser
import com.example.ucp2.data.remote.dto.HewanDto
import com.example.ucp2.ui.auth.AuthViewModel
import com.example.ucp2.ui.hewan.HewanViewModel
import com.example.ucp2.ui.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test lokal untuk memverifikasi logika inti tanpa membutuhkan Android Emulator:
 * - Parser error 3 format backend ternak-be (ApiErrorParser)
 * - Validasi form Auth & Hewan sesuai aturan backend
 * - Filter/Search katalog CRUDS di HewanViewModel
 * - Formatter Rupiah & tanggal ISO YYYY-MM-DD
 */
class TernakUnitTest {

    @Test
    fun apiErrorParser_handlesExpressValidatorAndMessageFormats() {
        val validatorJson = """{"success":false,"errors":[{"msg":"Username wajib diisi"},{"msg":"Format email salah"}]}"""
        assertEquals("Username wajib diisi\nFormat email salah", ApiErrorParser.parse(validatorJson))

        val messageJson = """{"message":"Token tidak valid atau kadaluarsa"}"""
        assertEquals("Token tidak valid atau kadaluarsa", ApiErrorParser.parse(messageJson))

        assertEquals("Fallback error", ApiErrorParser.parse("not-json", "Fallback error"))
        assertEquals("Fallback error", ApiErrorParser.parse(null, "Fallback error"))
    }

    @Test
    fun authValidation_matchesBackendRules() {
        assertNotNull(AuthViewModel.validateRegister("ab", "user@test.com", "12345678"))
        assertNotNull(AuthViewModel.validateRegister("user 1", "user@test.com", "12345678"))
        assertNotNull(AuthViewModel.validateRegister("user1", "invalid-email", "12345678"))
        assertNotNull(AuthViewModel.validateRegister("user1", "user@test.com", "1234567"))
        assertNull(AuthViewModel.validateRegister("peternak01", "user@test.com", "12345678"))

        assertNotNull(AuthViewModel.validateLogin("salah", "12345678"))
        assertNull(AuthViewModel.validateLogin("user@test.com", "12345678"))
    }

    @Test
    fun hewanFilter_filtersByQueryJenisAndStatus() {
        val sample = listOf(
            HewanDto(id = 1, nama = "Sapi Limousin", jenis = "Sapi", tanggalLahir = "2023-05-20", harga = 25_000_000L, status = "tersedia"),
            HewanDto(id = 2, nama = "Kambing Etawa", jenis = "Kambing", tanggalLahir = "2024-01-10", harga = 4_500_000L, status = "terjual"),
            HewanDto(id = 3, nama = "Bebek Peking", jenis = "Bebek", tanggalLahir = "2024-06-01", harga = 150_000L, status = "tersedia")
        )

        // Search nama
        val byQuery = HewanViewModel.filterHewan(sample, "limousin", "Semua", "Semua")
        assertEquals(listOf(1), byQuery.map { it.id })

        // Kategori "Lainnya" mengecualikan Sapi/Kambing/Domba/Ayam
        val byLainnya = HewanViewModel.filterHewan(sample, "", "Lainnya", "Semua")
        assertEquals(listOf(3), byLainnya.map { it.id })

        // Filter status terjual
        val byStatus = HewanViewModel.filterHewan(sample, "", "Semua", "terjual")
        assertEquals(listOf(2), byStatus.map { it.id })
    }

    @Test
    fun hewanFormValidation_validatesPriceAndIsoDate() {
        assertNotNull(HewanViewModel.validateForm("", "Sapi", "2023-05-20", "1000000"))
        assertNotNull(HewanViewModel.validateForm("Sapi A", "Sapi", "2023-05-20", "0"))
        assertNotNull(HewanViewModel.validateForm("Sapi A", "Sapi", "20-05-2023", "1000000"))
        assertNull(HewanViewModel.validateForm("Sapi A", "Sapi", "", "25000000"))
        assertNull(HewanViewModel.validateForm("Sapi A", "Sapi", "2023-05-20", "25000000"))
    }

    @Test
    fun formatters_formatCurrencyAndDatesCorrectly() {
        assertEquals("Rp 25.000.000", Formatters.formatRupiah(25_000_000L))
        assertEquals("Rp 25 jt", Formatters.formatCompactRupiah(25_000_000L))
        assertEquals("Rp 4,5 jt", Formatters.formatCompactRupiah(4_500_000L))
        assertEquals("Rp 850 rb", Formatters.formatCompactRupiah(850_000L))
        assertEquals("20 Mei 2023", Formatters.formatTanggal("2023-05-20"))
        assertEquals("-", Formatters.formatTanggal(null))
        assertTrue(Formatters.isValidIsoDate("2023-05-20"))
        assertFalse(Formatters.isValidIsoDate("2023-13-40"))
    }
}
