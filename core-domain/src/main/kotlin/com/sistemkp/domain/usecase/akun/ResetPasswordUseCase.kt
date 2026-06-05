package com.sistemkp.domain.usecase.akun

import com.sistemkp.domain.Result
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.validator.EmailValidator

/**
 * Use case untuk mereset kata sandi pengguna melalui jalur Admin.
 *
 * Admin memicu pengiriman email reset kata sandi bawaan Firebase Authentication
 * ke alamat email Mahasiswa atau Dosen yang bersangkutan. Pengguna kemudian
 * menetapkan kata sandi baru sendiri melalui antarmuka reset bawaan Firebase.
 *
 * Sistem TIDAK menetapkan kata sandi default dan TIDAK mengelola token reset,
 * masa berlaku, atau halaman pembuatan kata sandi baru — seluruh alur
 * diserahkan ke Firebase Authentication (R20.3, R21.3, R3.4).
 *
 * Alur:
 * 1. Validasi format `email` via [EmailValidator].
 * 2. Delegasi ke [AuthRepository.sendPasswordResetEmail] (R20.3, R21.3).
 *
 * Validates: Requirements 20.3, 21.3
 */
class ResetPasswordUseCase(
    private val authRepository: AuthRepository
) {

    /**
     * Memvalidasi format email lalu memicu pengiriman email reset kata sandi.
     *
     * @param email Alamat email pengguna yang kata sandinya akan direset.
     * @return [Result.Success] berisi [Unit] jika email reset berhasil dipicu,
     *         atau [Result.Error] berisi:
     *         - [com.sistemkp.domain.AppError.Validation] "Format email tidak valid"
     *           jika format email tidak valid.
     *         - Error dari [AuthRepository.sendPasswordResetEmail] jika pengiriman gagal.
     */
    suspend operator fun invoke(email: String): Result<Unit> {
        val emailValidation = EmailValidator.validate(email)
        if (emailValidation is Result.Error) {
            return emailValidation
        }

        return authRepository.sendPasswordResetEmail(email)
    }
}
