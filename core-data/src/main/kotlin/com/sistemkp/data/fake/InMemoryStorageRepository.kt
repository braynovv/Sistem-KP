package com.sistemkp.data.fake

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.StorageRef
import com.sistemkp.domain.repository.StorageRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Implementasi in-memory [StorageRepository] untuk Phase 4–5 (sebelum integrasi Firebase).
 *
 * Berkas disimpan dalam [MutableMap]<String, ByteArray> (storagePath → bytes) yang
 * dilindungi oleh [Mutex] untuk thread-safety. URL unduhan menggunakan skema
 * `mock://files/{hashCode}` sebagai pengganti URL Firebase Storage.
 *
 * Requirements: 7.1, 7.5, 7.6, 23.1, 23.3
 */
class InMemoryStorageRepository : StorageRepository {

    /**
     * Backing store: map dari storagePath ke konten berkas (bytes).
     * Dilindungi oleh [mutex] untuk thread-safety pada operasi concurrent.
     */
    private val store = mutableMapOf<String, ByteArray>()
    private val mutex = Mutex()

    // -------------------------------------------------------------------------
    // Upload
    // -------------------------------------------------------------------------

    /**
     * Menyimpan [bytes] ke backing store dengan kunci [path], mensimulasikan
     * progres unggah dengan memanggil [onProgress] dengan nilai 1.0f setelah
     * penyimpanan selesai.
     *
     * URL unduhan dibentuk sebagai `mock://files/{path.hashCode()}` sehingga
     * URL bersifat deterministik per path (berguna untuk pengujian).
     *
     * Requirements: 7.1, 7.5, 23.1, 23.3
     */
    override suspend fun upload(
        path: String,
        bytes: ByteArray,
        mime: String,
        onProgress: ((Float) -> Unit)?
    ): Result<StorageRef> {
        mutex.withLock {
            store[path] = bytes
        }
        // Simulasi progres: langsung 100% setelah penyimpanan selesai (R7.5)
        onProgress?.invoke(1.0f)
        val downloadUrl = buildMockUrl(path)
        return Result.Success(StorageRef(storagePath = path, downloadUrl = downloadUrl))
    }

    // -------------------------------------------------------------------------
    // Delete
    // -------------------------------------------------------------------------

    /**
     * Menghapus berkas dari backing store berdasarkan [storagePath].
     *
     * Operasi ini bersifat idempoten: jika [storagePath] tidak ditemukan,
     * tetap mengembalikan [Result.Success] (tidak ada berkas yang perlu dihapus).
     *
     * Requirements: 7.7, 23.4, 23.5
     */
    override suspend fun delete(storagePath: String): Result<Unit> {
        mutex.withLock {
            store.remove(storagePath)
        }
        return Result.Success(Unit)
    }

    // -------------------------------------------------------------------------
    // Get download URL
    // -------------------------------------------------------------------------

    /**
     * Mengembalikan URL unduhan untuk berkas di [storagePath].
     *
     * Mengembalikan [AppError.NotFound] jika [storagePath] tidak ada di backing store.
     *
     * Requirements: 7.1
     */
    override suspend fun getDownloadUrl(storagePath: String): Result<String> {
        val exists = mutex.withLock { store.containsKey(storagePath) }
        return if (exists) {
            Result.Success(buildMockUrl(storagePath))
        } else {
            Result.Error(AppError.NotFound("Berkas dengan path '$storagePath' tidak ditemukan"))
        }
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    /**
     * Membangun URL mock deterministik berdasarkan hash code dari [path].
     * Format: `mock://files/{path.hashCode()}`
     */
    private fun buildMockUrl(path: String): String = "mock://files/${path.hashCode()}"
}
