package com.sistemkp.data.firebase

import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.StorageRef
import com.sistemkp.domain.repository.StorageRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementasi [StorageRepository] menggunakan Firebase Storage.
 *
 * Mengunggah berkas fisik ke Firebase Storage dengan path kanonik
 * "kp/{ownerId}/{permohonanId}/{uuid}.{ext}", menyimpan metadata di Firestore
 * dilakukan oleh [BerkasRepository] setelah [upload] sukses.
 *
 * Strategi penghapusan: hapus berkas fisik DULU (early-abort on failure),
 * metadata dihapus oleh [BerkasRepository] hanya jika [delete] sukses
 * (Requirements 23.4, 23.5).
 *
 * Requirements: 7.1, 7.5, 7.6, 7.8, 22.4, 23.1, 23.3, 23.4, 23.5, 23.6, 28.2, 28.3
 */
class FirebaseStorageRepositoryImpl @Inject constructor(
    private val storage: FirebaseStorage
) : StorageRepository {

    /**
     * Mengunggah [bytes] ke Firebase Storage pada [path] dengan tipe MIME [mime].
     *
     * Progres unggah (0.0f–1.0f) dilaporkan melalui [onProgress] jika tidak null.
     * Setelah unggah selesai, download URL diambil dan dikembalikan bersama
     * [path] sebagai [StorageRef].
     *
     * Requirements: 7.1, 7.5, 7.6, 7.8
     */
    override suspend fun upload(
        path: String,
        bytes: ByteArray,
        mime: String,
        onProgress: ((Float) -> Unit)?
    ): Result<StorageRef> {
        return try {
            val ref = storage.reference.child(path)
            val metadata = StorageMetadata.Builder()
                .setContentType(mime)
                .build()

            // Mulai unggah dengan metadata
            val uploadTask = ref.putBytes(bytes, metadata)

            // Daftarkan listener progres jika callback disediakan
            if (onProgress != null) {
                uploadTask.addOnProgressListener { snapshot ->
                    val total = snapshot.totalByteCount
                    val progress = if (total > 0L) {
                        snapshot.bytesTransferred.toFloat() / total.toFloat()
                    } else {
                        0f
                    }
                    onProgress(progress)
                }
            }

            // Tunggu hingga unggah selesai (suspend)
            uploadTask.await()

            // Ambil download URL setelah unggah berhasil
            val downloadUrl = ref.downloadUrl.await().toString()

            Result.Success(StorageRef(storagePath = path, downloadUrl = downloadUrl))
        } catch (e: Exception) {
            Result.Error(AppError.Storage.UploadFailed(e.message ?: "Unggahan gagal, silakan coba lagi"))
        }
    }

    /**
     * Menghapus berkas fisik dari Firebase Storage berdasarkan [storagePath].
     *
     * Dipanggil sebelum menghapus metadata di Firestore (early-abort strategy).
     * Jika operasi ini gagal, metadata TIDAK dihapus oleh pemanggil
     * (Requirements 23.4, 23.5).
     *
     * Requirements: 23.4, 23.5, 23.6
     */
    override suspend fun delete(storagePath: String): Result<Unit> {
        return try {
            storage.reference.child(storagePath).delete().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Storage.DeleteFailed(e.message ?: "Gagal menghapus berkas"))
        }
    }

    /**
     * Mendapatkan URL unduhan terbaru untuk berkas di [storagePath].
     *
     * Mengembalikan [AppError.NotFound] jika berkas tidak ditemukan di storage.
     *
     * Requirements: 7.1, 23.1, 23.3
     */
    override suspend fun getDownloadUrl(storagePath: String): Result<String> {
        return try {
            val url = storage.reference.child(storagePath).downloadUrl.await().toString()
            Result.Success(url)
        } catch (e: Exception) {
            Result.Error(AppError.NotFound("Berkas tidak ditemukan: $storagePath"))
        }
    }
}
