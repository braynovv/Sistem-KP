package com.sistemkp.domain.validator

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result

/**
 * Validator untuk catatan revisi yang diberikan Tendik pada berkas lampiran.
 *
 * Validates: Requirement 10.3
 */
object CatatanRevisiValidator {

    /**
     * Memvalidasi bahwa [catatan] tidak kosong (non-blank).
     *
     * @return [Result.Success] jika catatan tidak kosong.
     *         [Result.Error] dengan pesan "Catatan revisi tidak boleh kosong" jika kosong.
     */
    fun validate(catatan: String): Result<Unit> {
        return if (catatan.isNotBlank()) {
            Result.Success(Unit)
        } else {
            Result.Error(AppError.Validation("Catatan revisi tidak boleh kosong"))
        }
    }
}
