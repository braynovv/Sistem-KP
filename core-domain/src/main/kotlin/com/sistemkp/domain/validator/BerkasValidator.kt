package com.sistemkp.domain.validator

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result

/**
 * Validator berkas lampiran KP untuk lapisan domain.
 *
 * Menegakkan dua aturan sebelum berkas diteruskan ke [StorageRepository.upload]:
 * 1. Tipe MIME harus termasuk dalam [ALLOWED_MIME_TYPES] (R7.2, R7.3).
 * 2. Ukuran berkas tidak boleh melebihi [MAX_SIZE_BYTES] = 5 MB (R7.4, R23.2).
 *
 * Validator ini adalah pure Kotlin — tidak bergantung pada Android SDK,
 * Firebase SDK, atau library eksternal apa pun, sehingga dapat diuji
 * tanpa emulator.
 *
 * Contoh penggunaan:
 * ```kotlin
 * val result = BerkasValidator.validate(mime = "application/pdf", sizeBytes = 1_024_000L)
 * result
 *     .onSuccess { /* lanjutkan upload */ }
 *     .onError   { error -> showError(error.message) }
 * ```
 */
object BerkasValidator {

    /**
     * Himpunan tipe MIME yang diterima oleh Sistem.
     * Sesuai Requirements 7.2 dan 7.3.
     */
    val ALLOWED_MIME_TYPES: Set<String> = setOf(
        "application/pdf",
        "image/jpeg",
        "image/png"
    )

    /**
     * Batas ukuran berkas maksimum: 5 MB dalam byte.
     * Sesuai Requirements 7.4 dan 23.2.
     */
    const val MAX_SIZE_BYTES: Long = 5L * 1024L * 1024L

    /**
     * Memvalidasi tipe MIME berkas.
     *
     * @param mime Tipe MIME berkas yang akan diunggah.
     * @return [Result.Success] jika MIME termasuk dalam [ALLOWED_MIME_TYPES];
     *         [Result.Error] dengan [AppError.Storage.InvalidMimeType] jika tidak.
     */
    fun validateMime(mime: String): Result<Unit> {
        return if (mime in ALLOWED_MIME_TYPES) {
            Result.Success(Unit)
        } else {
            Result.Error(AppError.Storage.InvalidMimeType())
        }
    }

    /**
     * Memvalidasi ukuran berkas.
     *
     * @param sizeBytes Ukuran berkas dalam byte.
     * @return [Result.Success] jika ukuran ≤ [MAX_SIZE_BYTES];
     *         [Result.Error] dengan [AppError.Storage.FileTooLarge] jika melebihi batas.
     */
    fun validateSize(sizeBytes: Long): Result<Unit> {
        return if (sizeBytes <= MAX_SIZE_BYTES) {
            Result.Success(Unit)
        } else {
            Result.Error(AppError.Storage.FileTooLarge())
        }
    }

    /**
     * Menjalankan validasi MIME dan ukuran secara berurutan.
     *
     * Urutan validasi: MIME diperiksa terlebih dahulu, kemudian ukuran.
     * Error pertama yang ditemukan langsung dikembalikan (fail-fast).
     *
     * @param mime      Tipe MIME berkas yang akan diunggah.
     * @param sizeBytes Ukuran berkas dalam byte.
     * @return [Result.Success] jika kedua validasi lulus;
     *         [Result.Error] dengan error pertama yang ditemukan.
     */
    fun validate(mime: String, sizeBytes: Long): Result<Unit> {
        val mimeResult = validateMime(mime)
        if (mimeResult is Result.Error) return mimeResult

        return validateSize(sizeBytes)
    }
}
