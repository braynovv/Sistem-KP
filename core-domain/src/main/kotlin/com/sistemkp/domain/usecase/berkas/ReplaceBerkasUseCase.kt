package com.sistemkp.domain.usecase.berkas

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.KategoriBerkas
import com.sistemkp.domain.model.StatusVerifikasi
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.repository.StorageRepository
import com.sistemkp.domain.validator.BerkasValidator
import kotlinx.datetime.Clock

/**
 * Input untuk mengganti berkas lampiran KP yang sudah ada.
 *
 * @param existingBerkasId    ID metadata berkas lama di Firestore (dipertahankan sebagai ID baru)
 * @param existingStoragePath Path kanonik berkas fisik lama di Firebase Storage (akan dihapus)
 * @param permohonanId        ID permohonan KP yang memiliki berkas ini
 * @param ownerId             ID Mahasiswa pemilik berkas
 * @param kategori            Kategori berkas (mis. TRANSKRIP_NILAI, KTM)
 * @param bytes               Konten berkas pengganti dalam bentuk byte array
 * @param mime                Tipe MIME berkas pengganti: application/pdf, image/jpeg, atau image/png
 * @param onProgress          Callback progres unggah (0.0f–1.0f); null jika tidak diperlukan
 */
data class ReplaceBerkasInput(
    val existingBerkasId: String,
    val existingStoragePath: String,
    val permohonanId: String,
    val ownerId: String,
    val kategori: KategoriBerkas,
    val bytes: ByteArray,
    val mime: String,
    val onProgress: ((Float) -> Unit)? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ReplaceBerkasInput) return false
        return existingBerkasId == other.existingBerkasId &&
            existingStoragePath == other.existingStoragePath &&
            permohonanId == other.permohonanId &&
            ownerId == other.ownerId &&
            kategori == other.kategori &&
            bytes.contentEquals(other.bytes) &&
            mime == other.mime
    }

    override fun hashCode(): Int {
        var result = existingBerkasId.hashCode()
        result = 31 * result + existingStoragePath.hashCode()
        result = 31 * result + permohonanId.hashCode()
        result = 31 * result + ownerId.hashCode()
        result = 31 * result + kategori.hashCode()
        result = 31 * result + bytes.contentHashCode()
        result = 31 * result + mime.hashCode()
        return result
    }
}

/**
 * Use case untuk mengganti berkas lampiran KP yang berstatus "Revisi" atau "Ditolak"
 * dengan berkas baru, sekaligus mereset status verifikasi ke [StatusVerifikasi.MENUNGGU].
 *
 * Alur:
 * 1. Validasi MIME dan ukuran berkas pengganti via [BerkasValidator].
 * 2. Hapus berkas fisik lama dari storage via [StorageRepository.delete] — early-abort jika gagal.
 * 3. Generate UUID baru untuk nama file.
 * 4. Tentukan ekstensi dari MIME type.
 * 5. Bangun storage path baru: `kp/{ownerId}/{permohonanId}/{uuid}.{ext}`.
 * 6. Unggah berkas baru ke storage via [StorageRepository.upload].
 * 7. Buat [BerkasMetadata] baru dengan `id = existingBerkasId` (ID dipertahankan)
 *    dan `statusVerifikasi = MENUNGGU` (reset per R7.7).
 * 8. Simpan metadata yang diperbarui via [BerkasRepository.saveBerkasMetadata].
 * 9. Kembalikan [Result.Success] berisi metadata baru.
 *
 * Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 7.7, 7.8
 */
class ReplaceBerkasUseCase(
    private val storageRepository: StorageRepository,
    private val berkasRepository: BerkasRepository
) {

    suspend operator fun invoke(input: ReplaceBerkasInput): Result<BerkasMetadata> {
        // 1. Validasi MIME dan ukuran berkas pengganti
        val validationResult = BerkasValidator.validate(input.mime, input.bytes.size.toLong())
        if (validationResult is Result.Error) return validationResult

        // 2. Hapus berkas fisik lama — early-abort jika gagal
        val deleteResult = storageRepository.delete(input.existingStoragePath)
        if (deleteResult is Result.Error) return deleteResult

        // 3. Generate UUID baru untuk file pengganti
        val uuid = java.util.UUID.randomUUID().toString()

        // 4. Tentukan ekstensi dari MIME
        val ext = mimeToExtension(input.mime)

        // 5. Bangun storage path baru
        val path = "kp/${input.ownerId}/${input.permohonanId}/$uuid.$ext"

        // 6. Unggah berkas baru ke storage
        val uploadResult = storageRepository.upload(path, input.bytes, input.mime, input.onProgress)
        if (uploadResult is Result.Error) return uploadResult
        val storageRef = (uploadResult as Result.Success).value

        // 7. Buat BerkasMetadata baru dengan ID yang sama dan status direset ke MENUNGGU (R7.7)
        val metadata = BerkasMetadata(
            id = input.existingBerkasId,
            permohonanId = input.permohonanId,
            kategori = input.kategori,
            storagePath = storageRef.storagePath,
            downloadUrl = storageRef.downloadUrl,
            mime = input.mime,
            ukuranByte = input.bytes.size.toLong(),
            ownerId = input.ownerId,
            uploadedAt = Clock.System.now(),
            statusVerifikasi = StatusVerifikasi.MENUNGGU,
            catatanRevisi = null,
            verifiedAt = null,
            verifiedBy = null
        )

        // 8. Simpan metadata yang diperbarui ke Firestore
        val saveResult = berkasRepository.saveBerkasMetadata(metadata)
        if (saveResult is Result.Error) return saveResult

        // 9. Kembalikan sukses
        return Result.Success(metadata)
    }

    /**
     * Memetakan tipe MIME ke ekstensi file.
     * Hanya tiga MIME yang diizinkan sesuai [BerkasValidator.ALLOWED_MIME_TYPES].
     */
    private fun mimeToExtension(mime: String): String = when (mime) {
        "application/pdf" -> "pdf"
        "image/jpeg"      -> "jpg"
        "image/png"       -> "png"
        else              -> "bin" // tidak akan tercapai setelah validasi
    }
}
