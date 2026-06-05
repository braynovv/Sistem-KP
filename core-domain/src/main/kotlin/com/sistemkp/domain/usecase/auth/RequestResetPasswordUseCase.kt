package com.sistemkp.domain.usecase.auth

import com.sistemkp.domain.Result
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.validator.EmailValidator

/**
 * Use case untuk memicu pengiriman email reset kata sandi.
 *
 * Melayani dua jalur:
 * - User flow "Lupa Kata Sandi" (R3.1): pengguna memasukkan email di halaman
 *   Lupa Kata Sandi dan menekan tombol Kirim.
 * - Admin flow "Reset Password" pada halaman Edit Mahasiswa/Dosen (R20.3, R21.3):
 *   Admin memicu reset kata sandi untuk akun yang dikelola.
 *
 * Sistem TIDAK mengelola token reset, masa berlaku, atau halaman pembuatan
 * kata sandi baru — seluruh alur reset di luar pengiriman email diserahkan
 * ke antarmuka bawaan Firebase Authentication (R3.4).
 *
 * Validates: Requirements 3.1, 3.2, 3.3, 3.4
 */
class RequestResetPasswordUseCase(
    private val authRepository: AuthRepository
) {

    /**
     * Memvalidasi format email lalu mendelegasikan pengiriman email reset
     * kata sandi ke [AuthRepository.sendPasswordResetEmail].
     *
     * @param email Alamat email tujuan pengiriman email reset.
     * @return [Result.Success] berisi [Unit] jika email berhasil dipicu,
     *         atau [Result.Error] berisi [com.sistemkp.domain.AppError.Validation]
     *         jika format email tidak valid (R1.3).
     */
    suspend operator fun invoke(email: String): Result<Unit> {
        val validationResult = EmailValidator.validate(email)
        if (validationResult is Result.Error) {
            return validationResult
        }
        return authRepository.sendPasswordResetEmail(email)
    }
}
