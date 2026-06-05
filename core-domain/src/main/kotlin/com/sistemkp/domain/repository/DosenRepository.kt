package com.sistemkp.domain.repository

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Dosen
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface untuk operasi data Dosen yang dibutuhkan oleh
 * Modul_Plotting dan validasi penonaktifan akun Dosen.
 *
 * Requirements: 11.3, 19, 21
 */
interface DosenRepository {

    /**
     * Mengamati daftar Dosen aktif secara real-time.
     *
     * "Aktif" berarti `aktif == true` dan `role IN [DOSEN, KOORDINATOR]`.
     * Digunakan untuk mengisi dropdown pilihan Dosen Pembimbing pada
     * Modul_Plotting (R11.3) dan dikecualikan dari daftar jika `aktif == false`
     * (R21.6).
     *
     * Requirements: 11.3, 21.6
     */
    fun observeDosenAktif(): Flow<List<Dosen>>

    /**
     * Memeriksa apakah Dosen sedang aktif membimbing KP.
     *
     * "Sedang membimbing" didefinisikan sebagai keberadaan permohonan KP
     * dengan `status == DIPLOTTING` di mana Dosen tersebut terdaftar sebagai
     * `dosbingUtamaId` atau `dosbingPendampingId` pada record [PlottingDosbing].
     *
     * Digunakan oleh `DeactivateDosenUseCase` untuk memvalidasi bahwa Dosen
     * tidak sedang membimbing sebelum penonaktifan akun diizinkan (R21.5).
     *
     * Requirements: 21.4, 21.5
     */
    suspend fun isDosenSedangMembimbing(dosenId: String): Result<Boolean>
}
