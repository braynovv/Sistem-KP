package com.sistemkp.domain.repository

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.model.PlottingDosbing
import com.sistemkp.domain.model.StatusPermohonan
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface untuk operasi Permohonan KP.
 *
 * Menyediakan akses real-time (Flow) dan operasi suspend untuk membuat,
 * membaca, dan memperbarui permohonan KP.
 *
 * Requirements: 6, 8, 9, 10, 11
 */
interface PermohonanRepository {

    /**
     * Membuat permohonan KP baru dan mengembalikan ID yang di-generate.
     *
     * Requirements: 6.2
     */
    suspend fun createPermohonan(permohonan: PermohonanKP): Result<String>

    /**
     * Mengambil permohonan KP berdasarkan ID.
     *
     * Requirements: 8.1
     */
    suspend fun getPermohonanById(id: String): Result<PermohonanKP>

    /**
     * Mengamati daftar permohonan KP milik seorang Mahasiswa secara real-time.
     *
     * Requirements: 8.2, 13.1
     */
    fun observePermohonanByMahasiswa(mahasiswaId: String): Flow<List<PermohonanKP>>

    /**
     * Mengamati seluruh permohonan KP secara real-time untuk Antrean Verifikasi Tendik.
     * Mengembalikan permohonan berstatus DIAJUKAN atau SEDANG_DIVERIFIKASI.
     *
     * Requirements: 9.1, 9.5
     */
    fun observeAllPermohonan(): Flow<List<PermohonanKP>>

    /**
     * Mengamati permohonan KP berstatus SAH yang belum diplotting untuk Koordinator.
     * Filter: status == SAH && plotting == null.
     *
     * Requirements: 11.1
     */
    fun observePermohonanSah(): Flow<List<PermohonanKP>>

    /**
     * Memperbarui status permohonan KP.
     *
     * Requirements: 9.4, 10.6, 10.7
     */
    suspend fun updateStatus(id: String, status: StatusPermohonan): Result<Unit>

    /**
     * Menetapkan Tendik verifikator pada permohonan KP.
     *
     * Requirements: 9.4
     */
    suspend fun updateTendikVerifikator(id: String, tendikId: String): Result<Unit>

    /**
     * Menyimpan keputusan plotting Dosen Pembimbing oleh Koordinator.
     *
     * Requirements: 11.4
     */
    suspend fun savePlotting(id: String, plotting: PlottingDosbing, koordinatorId: String): Result<Unit>

    /**
     * Mengambil permohonan KP aktif (non-terminal) milik Mahasiswa, atau null
     * jika tidak ada permohonan aktif.
     *
     * "Aktif" berarti status bukan DITOLAK dan bukan SELESAI.
     *
     * Requirements: 6.5
     */
    suspend fun getActivePermohonan(mahasiswaId: String): Result<PermohonanKP?>
}
