package com.sistemkp.domain.usecase.profil

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.KategoriBerkas
import com.sistemkp.domain.repository.StorageRepository
import com.sistemkp.domain.repository.UserRepository
import kotlinx.datetime.Clock

/**
 * Input untuk [UploadFotoProfilUseCase].
 *
 * @param userId     UID pengguna yang foto profilnya akan diperbarui.
 * @param bytes      Konten berkas foto profil dalam bentuk byte array.
 * @param mime       Tipe MIME berkas: image/jpeg atau image/png.
 * @param onProgress Callback progres unggah (0.0f–1.0f); null jika tidak diperlukan.
 */
data class UploadFotoProfilInput(
    val userId: String,
    val bytes: ByteArray,
    val mime: String,
    val onProgress: ((Float) -> Unit)? = null
) {
    // ByteArray tidak mendukung structural equality secara default;
    // override equals/hashCode agar data class berfungsi dengan benar.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is UploadFotoProfilInput) return false
        return userId == other.userId &&
            bytes.contentEquals(other.bytes) &&
            mime == other.mime
    }

    override fun hashCode(): Int {
        var result = userId.hashCode()
        result = 31 * result + bytes.contentHashCode()
        result = 31 * result + mime.hashCode()
        return result
    }
}

/**
 * Use Case untuk mengunggah foto profil pengguna.
 *
 * Alur:
 * 1. Generate UUID sebagai nama berkas unik.
 * 2. Tentukan ekstensi dari MIME type (jpeg→"jpg", png→"png", else "jpg").
 * 3. Bangun path storage: `profil/{userId}/{uuid}.{ext}`.
 * 4. Unggah berkas via [StorageRepository.upload]; return error jika gagal.
 * 5. Buat [BerkasMetadata] dari hasil unggah.
 * 6. Simpan metadata via [UserRepository.updateProfilPhoto]; return error jika gagal.
 * 7. Return [Result.Success] berisi [BerkasMetadata].
 *
 * Requirements: 22.4
 */
class UploadFotoProfilUseCase(
    private val storageRepository: StorageRepository,
    private val userRepository: UserRepository
) {

    /**
     * Mengunggah foto profil dan memperbarui record pengguna di Firestore.
     *
     * @param input Data unggah foto profil.
     * @return [Result.Success] berisi [BerkasMetadata] jika berhasil,
     *         atau [Result.Error] jika unggah atau penyimpanan metadata gagal.
     */
    suspend operator fun invoke(input: UploadFotoProfilInput): Result<BerkasMetadata> {
        // Langkah 1: Generate UUID
        val uuid = java.util.UUID.randomUUID().toString()

        // Langkah 2: Tentukan ekstensi dari MIME type
        val ext = when (input.mime) {
            "image/jpeg" -> "jpg"
            "image/png"  -> "png"
            else         -> "jpg"
        }

        // Langkah 3: Bangun path storage
        val path = "profil/${input.userId}/${uuid}.${ext}"

        // Langkah 4: Unggah berkas via StorageRepository
        val uploadResult = storageRepository.upload(
            path = path,
            bytes = input.bytes,
            mime = input.mime,
            onProgress = input.onProgress
        )

        val storageRef = when (uploadResult) {
            is Result.Success -> uploadResult.value
            is Result.Error   -> return uploadResult
            is Result.Loading -> return Result.Error(
                AppError.Unknown(message = "Upload sedang berjalan")
            )
        }

        // Langkah 5: Buat BerkasMetadata dari hasil unggah
        val metadata = BerkasMetadata(
            id = uuid,
            permohonanId = "",
            kategori = KategoriBerkas.LAINNYA,
            storagePath = storageRef.storagePath,
            downloadUrl = storageRef.downloadUrl,
            mime = input.mime,
            ukuranByte = input.bytes.size.toLong(),
            ownerId = input.userId,
            uploadedAt = Clock.System.now()
        )

        // Langkah 6: Simpan metadata via UserRepository
        val saveResult = userRepository.updateProfilPhoto(
            uid = input.userId,
            fotoProfil = metadata
        )

        if (saveResult is Result.Error) {
            return saveResult
        }

        // Langkah 7: Return sukses
        return Result.Success(metadata)
    }
}
