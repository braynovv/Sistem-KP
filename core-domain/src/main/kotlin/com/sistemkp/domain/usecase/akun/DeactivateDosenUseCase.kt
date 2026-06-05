package com.sistemkp.domain.usecase.akun

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.repository.DosenRepository
import com.sistemkp.domain.repository.UserRepository

/**
 * Use case untuk menonaktifkan akun Dosen oleh Admin (soft delete).
 *
 * Operasi ini menetapkan field `aktif = false` pada record Dosen di Firestore,
 * HANYA jika Dosen tidak sedang aktif membimbing KP. Dokumen record Dosen
 * TIDAK dihapus dan record Permohonan KP terkait TIDAK disentuh (R21.4).
 *
 * Akun yang dinonaktifkan akan:
 * - Ditolak login oleh [LoginUseCase] karena `aktif == false` (R21.6).
 * - Dikecualikan dari dropdown pilihan Dosen Pembimbing pada Modul_Plotting (R21.6).
 *
 * Alur:
 * 1. Periksa apakah Dosen sedang membimbing KP aktif via
 *    [DosenRepository.isDosenSedangMembimbing] (R21.5).
 * 2. Jika sedang membimbing, kembalikan [Result.Error] dengan pesan yang sesuai.
 * 3. Jika tidak sedang membimbing, delegasi ke [UserRepository.deactivateDosen]
 *    yang menetapkan `aktif = false` (R21.4).
 *
 * Validates: Requirements 21.4, 21.5, 21.6
 */
class DeactivateDosenUseCase(
    private val userRepository: UserRepository,
    private val dosenRepository: DosenRepository
) {

    /**
     * Memvalidasi status bimbingan lalu menonaktifkan akun Dosen.
     *
     * @param uid UID Dosen yang akan dinonaktifkan.
     * @return [Result.Success] berisi [Unit] jika berhasil, atau [Result.Error] berisi:
     *         - [AppError.Validation] "Dosen masih aktif membimbing KP dan tidak dapat
     *           dinonaktifkan" jika Dosen sedang membimbing permohonan berstatus
     *           "Diplotting" (R21.5).
     *         - Error dari [DosenRepository.isDosenSedangMembimbing] jika pengecekan gagal.
     *         - Error dari [UserRepository.deactivateDosen] jika penonaktifan gagal.
     */
    suspend operator fun invoke(uid: String): Result<Unit> {
        val membimbingResult = dosenRepository.isDosenSedangMembimbing(uid)
        if (membimbingResult is Result.Error) {
            return membimbingResult
        }

        val isMembimbing = (membimbingResult as Result.Success).value
        if (isMembimbing) {
            return Result.Error(
                AppError.Validation("Dosen masih aktif membimbing KP dan tidak dapat dinonaktifkan")
            )
        }

        return userRepository.deactivateDosen(uid)
    }
}
