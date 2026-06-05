package com.sistemkp.domain.validator

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result

/**
 * Validator untuk kuota bimbingan Dosen Pembimbing.
 *
 * Validates: Requirement 19.4
 */
object KuotaValidator {

    private const val MIN_KUOTA = 1

    /**
     * Memvalidasi nilai [kuota] bimbingan.
     *
     * @return [Result.Success] jika kuota ≥ 1.
     *         [Result.Error] dengan pesan "Kuota bimbingan minimal 1" jika kurang dari 1.
     */
    fun validate(kuota: Int): Result<Unit> {
        return if (kuota >= MIN_KUOTA) {
            Result.Success(Unit)
        } else {
            Result.Error(AppError.Validation("Kuota bimbingan minimal 1"))
        }
    }
}
