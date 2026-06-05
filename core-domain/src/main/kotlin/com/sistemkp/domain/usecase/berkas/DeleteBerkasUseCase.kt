package com.sistemkp.domain.usecase.berkas

import com.sistemkp.domain.Result
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.repository.StorageRepository

/**
 * Use case untuk menghapus berkas lampiran KP menggunakan strategi
 * **storage-first, early-abort on storage failure**.
 *
 * Alur (R23.4, R23.5):
 * 1. Hapus berkas fisik dari Firebase Storage via [StorageRepository.delete].
 *    - Jika gagal → kembalikan error SEGERA; metadata di Firestore TIDAK dihapus.
 * 2. Hanya jika penghapusan fisik berhasil: hapus metadata dari Firestore
 *    via [BerkasRepository.deleteBerkasMetadata].
 * 3. Kembalikan hasil operasi penghapusan metadata.
 *
 * Strategi ini menjamin konsistensi best-effort: selama metadata masih ada,
 * berkas fisik juga masih ada. Kasus di mana metadata berhasil dihapus tetapi
 * berkas fisik gagal dihapus tidak akan terjadi dengan urutan ini.
 *
 * Requirements: 23.1, 23.2, 23.3, 23.4, 23.5, 23.6
 */
class DeleteBerkasUseCase(
    private val storageRepository: StorageRepository,
    private val berkasRepository: BerkasRepository
) {

    /**
     * Menghapus berkas lampiran KP.
     *
     * @param berkasId    ID metadata berkas di Firestore
     * @param storagePath Path kanonik berkas fisik di Firebase Storage
     * @return [Result.Success] jika kedua penghapusan berhasil;
     *         [Result.Error] dengan [com.sistemkp.domain.AppError.Storage.DeleteFailed]
     *         jika penghapusan fisik gagal (metadata tidak disentuh).
     */
    suspend operator fun invoke(berkasId: String, storagePath: String): Result<Unit> {
        // 1. Hapus berkas fisik dari storage — early-abort jika gagal (R23.4, R23.5)
        val storageDeleteResult = storageRepository.delete(storagePath)
        if (storageDeleteResult is Result.Error) return storageDeleteResult

        // 2. Berkas fisik berhasil dihapus; hapus metadata dari Firestore
        return berkasRepository.deleteBerkasMetadata(berkasId)
    }
}
