package com.sistemkp.domain.repository

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.StorageRef

/**
 * Repository interface untuk operasi berkas fisik di Firebase Storage.
 *
 * Abstraksi ini memungkinkan implementasi mock (InMemory) pada Phase 4-5
 * dan implementasi Firebase Storage pada Phase 7 tanpa mengubah kode
 * Domain atau Presentation.
 *
 * Requirements: 7, 23
 */
interface StorageRepository {

    /**
     * Mengunggah berkas ke storage dan mengembalikan referensi berkas.
     *
     * @param path       Path kanonik tujuan di storage, mis. "kp/{ownerId}/{permohonanId}/{uuid}.{ext}"
     * @param bytes      Konten berkas dalam bentuk byte array
     * @param mime       Tipe MIME berkas: application/pdf, image/jpeg, atau image/png
     * @param onProgress Callback progres unggah (0.0f–1.0f); null jika tidak diperlukan
     * @return [StorageRef] berisi storagePath dan downloadUrl berkas yang diunggah
     *
     * Requirements: 7.1, 7.5, 7.6
     */
    suspend fun upload(
        path: String,
        bytes: ByteArray,
        mime: String,
        onProgress: ((Float) -> Unit)? = null
    ): Result<StorageRef>

    /**
     * Menghapus berkas fisik dari storage berdasarkan path kanoniknya.
     *
     * Dipanggil sebelum menghapus metadata di Firestore (early-abort strategy).
     * Jika operasi ini gagal, metadata TIDAK dihapus (R23.4, R23.5).
     *
     * Requirements: 7.7, 23.4, 23.5
     */
    suspend fun delete(storagePath: String): Result<Unit>

    /**
     * Mendapatkan URL unduhan terbaru untuk berkas di storage.
     *
     * Requirements: 7.1
     */
    suspend fun getDownloadUrl(storagePath: String): Result<String>
}
