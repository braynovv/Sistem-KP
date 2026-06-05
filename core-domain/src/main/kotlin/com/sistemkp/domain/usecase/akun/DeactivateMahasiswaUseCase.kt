package com.sistemkp.domain.usecase.akun

import com.sistemkp.domain.Result
import com.sistemkp.domain.repository.UserRepository

/**
 * Use case untuk menonaktifkan akun Mahasiswa oleh Admin (soft delete).
 *
 * Operasi ini menetapkan field `aktif = false` pada record Mahasiswa di
 * Firestore. Dokumen record Mahasiswa TIDAK dihapus dan seluruh record
 * Permohonan KP terkait TIDAK disentuh — data dipertahankan sebagai
 * jejak audit (R20.5).
 *
 * Akun yang dinonaktifkan akan ditolak login oleh [LoginUseCase] karena
 * `aktif == false` (R20.6).
 *
 * Alur:
 * 1. Delegasi ke [UserRepository.deactivateMahasiswa] yang menetapkan
 *    `aktif = false` pada record Mahasiswa (R20.4, R20.5).
 *
 * Validates: Requirements 20.4, 20.5, 20.6
 */
class DeactivateMahasiswaUseCase(
    private val userRepository: UserRepository
) {

    /**
     * Menonaktifkan akun Mahasiswa dengan uid yang diberikan.
     *
     * @param uid UID Mahasiswa yang akan dinonaktifkan.
     * @return [Result.Success] berisi [Unit] jika berhasil, atau [Result.Error]
     *         jika operasi gagal (mis. Mahasiswa tidak ditemukan atau error jaringan).
     */
    suspend operator fun invoke(uid: String): Result<Unit> {
        return userRepository.deactivateMahasiswa(uid)
    }
}
