package com.sistemkp.domain.model

import kotlinx.datetime.LocalDate

/**
 * Periode pelaksanaan Kerja Praktik, terdiri dari tanggal mulai dan tanggal selesai.
 *
 * Invariant: [selesai] harus setelah [mulai]. Pelanggaran melempar [IllegalArgumentException].
 *
 * Validates: Requirement 6.4
 */
data class PeriodeKP(val mulai: LocalDate, val selesai: LocalDate) {
    init {
        require(selesai > mulai) { "Tanggal selesai harus setelah tanggal mulai" }
    }
}
