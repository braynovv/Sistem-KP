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
 * Input untuk mengunggah berkas lampiran KP baru.
 *
 * @param permohonanId ID permohonan KP yang memiliki berkas ini
 * @param ownerId      ID Mahasiswa pemilik berkas
 * @param kategori     Kategori berkas (mis. TRANSKRIP_NILAI, KTM)
 * @param bytes        Konten berkas dalam bentuk byte array
 * @param mime         Tipe MIME berkas: application/pdf, image/jpeg, atau image/png
 * @param fileName     Nama file asli dari perangkat (untuk keperluan display)
 * @param onProgress   Callback progres unggah (0.0f–1.0f); null jika tidak diperlukan
 */
data class UploadBerkasInput(
    val permohonanId: String,
    val ownerId: String,
    val kategori: KategoriBerkas,
    val bytes: ByteArray,
    val mime: String,
    val fileName: String,
    val onProgress: ((Float) -> Unit)? = null
) {
    // ByteArray tidak mendukung structural equality secara default; override agar
    // data class equals/hashCode bekerja dengan benar pada pengujian.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is UploadBerkasInput) return false
        return permohonanId == other.permohonanId &&
            ownerId == other.ownerId &&
            kategori == other.kategori &&
            bytes.contentEquals(other.bytes) &&
            mime == other.mime &&
            fileName == other.fileName
    }

    override fun hashCode(): Int {
        var result = permohonanId.hashCode()
        result = 31 * result + ownerId.hashCode()
        result = 31 * result + kategori.hashCode()
        result = 31 * result + bytes.contentHashCode()
        result = 31 * result + mime.hashCode()
        result = 31 * result + fileName.hashCode()
        return result
    }
}

/**
 * Use case untuk mengunggah berkas lampiran KP baru ke Firebase Storage
 * dan menyimpan metadata-nya ke Firestore.
 *
 * Alur:
 * 1. Validasi MIME dan ukuran berkas via [BerkasValidator].
 * 2. Generate UUID untuk nama file unik.
 * 3. Tentukan ekstensi dari MIME type.
 * 4. Bangun storage path kanonik: `kp/{ownerId}/{permohonanId}/{uuid}.{ext}`.
 * 5. Unggah berkas ke storage via [StorageRepository.upload].
 * 6. Buat [BerkasMetadata] dengan status awal [StatusVerifikasi.MENUNGGU].
 * 7. Simpan metadata ke Firestore via [BerkasRepository.saveBerkasMetadata].
 * 8. Kembalikan [Result.Success] berisi metadata.
 *
 * Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 7.7, 7.8
 */
class UploadBerkasUseCase(
    private val storageRepository: StorageRepository,
    private val berkasRepository: BerkasRepository
) {

    suspend operator fun invoke(input: UploadBerkasInput): Result<BerkasMetadata> {
        // 1. Validasi MIME dan ukuran
        val validationResult = BerkasValidator.validate(input.mime, input.bytes.size.toLong())
        if (validationResult is Result.Error) return validationResult

        // 2. Generate UUID untuk file
        val uuid = java.util.UUID.randomUUID().toString()

        // 3. Tentukan ekstensi dari MIME
        val ext = mimeToExtension(input.mime)

        // 4. Bangun storage path kanonik
        val path = "kp/${input.ownerId}/${input.permohonanId}/$uuid.$ext"

        // 5. Unggah ke storage
        val uploadResult = storageRepository.upload(path, input.bytes, input.mime, input.onProgress)
        if (uploadResult is Result.Error) return uploadResult
        val storageRef = (uploadResult as Result.Success).value

        // 6. Buat BerkasMetadata
        val metadata = BerkasMetadata(
            id = uuid,
            permohonanId = input.permohonanId,
            kategori = input.kategori,
            storagePath = storageRef.storagePath,
            downloadUrl = storageRef.downloadUrl,
            mime = input.mime,
            ukuranByte = input.bytes.size.toLong(),
            ownerId = input.ownerId,
            uploadedAt = Clock.System.now(),
            statusVerifikasi = StatusVerifikasi.MENUNGGU
        )

        // 7. Simpan metadata ke Firestore
        val saveResult = berkasRepository.saveBerkasMetadata(metadata)
        if (saveResult is Result.Error) return saveResult

        // 8. Kembalikan sukses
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
