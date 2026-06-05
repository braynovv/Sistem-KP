package com.sistemkp.domain.validator

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result

/**
 * Validator untuk format alamat email.
 *
 * Validates: Requirement 1.3, 18.4
 */
object EmailValidator {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    /**
     * Memvalidasi format [email].
     *
     * @return [Result.Success] jika email non-blank dan cocok dengan pola email standar.
     *         [Result.Error] dengan pesan "Format email tidak valid" jika tidak valid.
     */
    fun validate(email: String): Result<Unit> {
        return if (email.isNotBlank() && EMAIL_REGEX.matches(email)) {
            Result.Success(Unit)
        } else {
            Result.Error(AppError.Validation("Format email tidak valid"))
        }
    }
}
