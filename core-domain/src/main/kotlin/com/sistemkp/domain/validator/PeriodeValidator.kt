package com.sistemkp.domain.validator

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import kotlinx.datetime.LocalDate

/**
 * Validator untuk periode pelaksanaan Kerja Praktik.
 *
 * Validates: Requirement 6.4
 */
object PeriodeValidator {

    /**
     * Memvalidasi bahwa [selesai] berada setelah [mulai].
     *
     * @return [Result.Success] jika selesai > mulai.
     *         [Result.Error] dengan pesan "Tanggal selesai harus setelah tanggal mulai"
     *         jika selesai ≤ mulai.
     */
    fun validate(mulai: LocalDate, selesai: LocalDate): Result<Unit> {
        return if (selesai > mulai) {
            Result.Success(Unit)
        } else {
            Result.Error(AppError.Validation("Tanggal selesai harus setelah tanggal mulai"))
        }
    }
}
