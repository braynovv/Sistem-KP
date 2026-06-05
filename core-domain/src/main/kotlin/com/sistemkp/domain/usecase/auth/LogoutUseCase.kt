package com.sistemkp.domain.usecase.auth

import com.sistemkp.domain.Result
import com.sistemkp.domain.repository.AuthRepository

/**
 * Use Case untuk logout pengguna.
 *
 * Alur:
 * 1. Ambil UID pengguna aktif via [AuthRepository.getCurrentUserId].
 * 2. Jika UID tidak null, hapus Token_FCM dari Firestore via
 *    [AuthRepository.deleteFcmToken] (best-effort — kegagalan tidak
 *    menghentikan proses logout).
 * 3. Panggil [AuthRepository.signOut] untuk mengakhiri sesi Firebase Auth
 *    dan menghapus token autentikasi lokal.
 * 4. Kembalikan hasil [AuthRepository.signOut].
 *
 * Requirements: 2.1, 2.2, 2.3
 */
class LogoutUseCase(
    private val authRepository: AuthRepository
) {

    /**
     * Mengakhiri sesi pengguna yang sedang aktif.
     *
     * @return [Result.Success] berisi [Unit] jika logout berhasil,
     *         atau [Result.Error] jika [AuthRepository.signOut] gagal.
     */
    suspend operator fun invoke(): Result<Unit> {
        // Langkah 1: Ambil UID pengguna aktif
        val uid = authRepository.getCurrentUserId()

        // Langkah 2: Hapus Token_FCM (best-effort, R2.2)
        // Kegagalan deleteFcmToken tidak menghentikan proses logout
        if (uid != null) {
            authRepository.deleteFcmToken(uid)
        }

        // Langkah 3 & 4: Sign out Firebase Auth + hapus token lokal (R2.1, R2.3)
        return authRepository.signOut()
    }
}
