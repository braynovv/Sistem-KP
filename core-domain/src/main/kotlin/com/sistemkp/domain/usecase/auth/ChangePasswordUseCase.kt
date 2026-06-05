package com.sistemkp.domain.usecase.auth

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.validator.PasswordValidator

/**
 * Use case untuk mengganti kata sandi pengguna yang sedang terautentikasi.
 *
 * Alur:
 * 1. Validasi panjang kata sandi baru (≥ 8 karakter) via [PasswordValidator] (R4.3).
 * 2. Validasi bahwa kata sandi baru berbeda dari kata sandi lama (R4.2 — implisit).
 * 3. Delegasi ke [AuthRepository.changePassword] yang melakukan re-autentikasi
 *    dengan `currentPassword` sebelum memperbarui kata sandi di Firebase
 *    Authentication (R4.1, R4.2).
 *
 * PENTING: Use case ini TIDAK menulis ke Firestore. Pembaruan kata sandi
 * hanya dilakukan di Firebase Authentication melalui [AuthRepository.changePassword]
 * (R28.1 — kata sandi tidak disimpan di Firestore).
 *
 * Validates: Requirements 4.1, 4.2, 4.3, 4.4, 4.5, 28.1
 */
class ChangePasswordUseCase(
    private val authRepository: AuthRepository
) {

    /**
     * Memvalidasi kata sandi baru lalu mendelegasikan perubahan kata sandi
     * ke [AuthRepository.changePassword].
     *
     * @param currentPassword Kata sandi lama untuk re-autentikasi (R4.1, R4.2).
     * @param newPassword     Kata sandi baru yang akan ditetapkan (R4.3).
     * @return [Result.Success] berisi [Unit] jika kata sandi berhasil diperbarui,
     *         atau [Result.Error] berisi:
     *         - [AppError.Validation] "Kata sandi minimal 8 karakter" jika
     *           `newPassword` kurang dari 8 karakter (R4.3).
     *         - [AppError.Validation] "Kata sandi baru tidak boleh sama dengan
     *           kata sandi lama" jika `newPassword == currentPassword`.
     *         - [AppError.Auth.InvalidCredentials] jika `currentPassword` salah (R4.2).
     */
    suspend operator fun invoke(currentPassword: String, newPassword: String): Result<Unit> {
        val validationResult = PasswordValidator.validate(newPassword)
        if (validationResult is Result.Error) {
            return validationResult
        }

        if (newPassword == currentPassword) {
            return Result.Error(
                AppError.Validation("Kata sandi baru tidak boleh sama dengan kata sandi lama")
            )
        }

        return authRepository.changePassword(currentPassword, newPassword)
    }
}
