package com.sistemkp.domain.validator

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result

/**
 * Validator untuk kata sandi pengguna.
 *
 * Validates: Requirement 4.3
 */
object PasswordValidator {

    private const val MIN_LENGTH = 8

    /**
     * Memvalidasi panjang [password].
     *
     * @return [Result.Success] jika panjang password ≥ 8 karakter.
     *         [Result.Error] dengan pesan "Kata sandi minimal 8 karakter" jika terlalu pendek.
     */
    fun validate(password: String): Result<Unit> {
        return if (password.length >= MIN_LENGTH) {
            Result.Success(Unit)
        } else {
            Result.Error(AppError.Validation("Kata sandi minimal 8 karakter"))
        }
    }
}
