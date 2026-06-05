package com.sistemkp.domain.repository

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.StatusVerifikasi
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface untuk operasi metadata berkas lampiran KP.
 *
 * Berkas fisik (PDF/JPG/PNG) disimpan di Firebase Storage melalui
 * [StorageRepository]; repository ini hanya mengelola metadata di Firestore.
 *
 * Requirements: 7, 23
 */
interface BerkasRepository {

    /**
     * Menyimpan metadata berkas ke Firestore.
     *
     * Requirements: 7.1
     */
    suspend fun saveBerkasMetadata(metadata: BerkasMetadata): Result<Unit>

    /**
     * Memperbarui status verifikasi berkas beserta catatan revisi dan ID verifikator.
     *
     * @param berkasId      ID berkas yang diperbarui
     * @param status        Status verifikasi baru
     * @param catatanRevisi Catatan revisi dari Tendik (wajib diisi untuk REVISI/DITOLAK)
     * @param verifiedBy    ID Tendik yang melakukan verifikasi
     *
     * Requirements: 10.2, 10.4, 10.5
     */
    suspend fun updateBerkasStatus(
        berkasId: String,
        status: StatusVerifikasi,
        catatanRevisi: String? = null,
        verifiedBy: String? = null
    ): Result<Unit>

    /**
     * Menghapus metadata berkas dari Firestore.
     * Dipanggil setelah berkas fisik berhasil dihapus dari Firebase Storage
     * (early-abort strategy: fisik dahulu, metadata kemudian).
     *
     * Requirements: 23.3, 23.4, 23.5
     */
    suspend fun deleteBerkasMetadata(berkasId: String): Result<Unit>

    /**
     * Mengamati daftar berkas lampiran pada sebuah permohonan secara real-time.
     *
     * Requirements: 8.2, 10.1
     */
    fun observeBerkasByPermohonan(permohonanId: String): Flow<List<BerkasMetadata>>

    /**
     * Mengambil metadata berkas berdasarkan ID.
     *
     * Requirements: 7.1, 23.1
     */
    suspend fun getBerkasById(berkasId: String): Result<BerkasMetadata>
}
