package com.example.ucp2.ui.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Helper pemformatan harga Rupiah dan tanggal lahir hewan (ISO YYYY-MM-DD).
 * Dibuat sebagai fungsi murni (pure Kotlin) agar mudah diuji lewat unit test.
 */
object Formatters {

    private val idLocale = Locale.forLanguageTag("id-ID")

    private val idSymbols = DecimalFormatSymbols(idLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val bulanIndonesia = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    /** Mengubah nominal angka menjadi format Rupiah penuh, contoh: 25000000 -> "Rp 25.000.000". */
    fun formatRupiah(amount: Long): String {
        val formatter = DecimalFormat("#,###", idSymbols)
        return "Rp ${formatter.format(amount)}"
    }

    /**
     * Mengubah nominal harga menjadi ringkas untuk kartu grid 2 kolom agar tidak terpotong.
     * Contoh: 25000000 -> "Rp 25 jt", 4500000 -> "Rp 4,5 jt", 850000 -> "Rp 850 rb".
     */
    fun formatCompactRupiah(amount: Long): String {
        return when {
            amount >= 1_000_000L -> {
                val jt = amount / 1_000_000.0
                val formatted = if (amount % 1_000_000L == 0L) {
                    (amount / 1_000_000L).toString()
                } else {
                    String.format(idLocale, "%.1f", jt).trimEnd('0').trimEnd(',')
                }
                "Rp $formatted jt"
            }
            amount >= 1_000L -> "Rp ${amount / 1_000L} rb"
            else -> "Rp $amount"
        }
    }

    /**
     * Mengubah tanggal ISO "YYYY-MM-DD" dari backend menjadi format baca Indonesia "20 Mei 2023".
     * Mengembalikan "-" jika null/kosong, atau teks asli jika format tidak dikenali.
     */
    fun formatTanggal(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        return try {
            val date = LocalDate.parse(isoDate.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
            val bulan = bulanIndonesia[date.monthValue - 1]
            "${date.dayOfMonth} $bulan ${date.year}"
        } catch (_: Exception) {
            isoDate
        }
    }

    /** Memvalidasi apakah string tanggal sesuai format ISO "YYYY-MM-DD" yang diterima Sequelize DATEONLY. */
    fun isValidIsoDate(value: String): Boolean {
        if (value.isBlank()) return false
        return try {
            LocalDate.parse(value.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
            true
        } catch (_: Exception) {
            false
        }
    }
}
