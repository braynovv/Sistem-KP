package com.sistemkp.data.firebase.dto

import android.util.Log
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.KategoriBerkas
import com.sistemkp.domain.model.StatusVerifikasi
import kotlinx.datetime.Instant

/**
 * Firestore DTO untuk koleksi `berkas/{id}`.
 */
data class BerkasDto(
    @JvmField var id: String = "",
    @JvmField var permohonanId: String = "",
    @JvmField var kategori: String = "LAINNYA",
    @JvmField var storagePath: String = "",
    @JvmField var downloadUrl: String = "",
    @JvmField var mime: String = "",
    @JvmField var ukuranByte: Long = 0L,
    @JvmField var ownerId: String = "",
    @JvmField var uploadedAt: Long = 0L,
    @JvmField var statusVerifikasi: String = "MENUNGGU",
    @JvmField var catatanRevisi: String? = null,
    @JvmField var verifiedAt: Long? = null,
    @JvmField var verifiedBy: String? = null,
) {
    constructor() : this(id = "")
}

/**
 * Konversi [BerkasDto] ke domain model [BerkasMetadata].
 * Menggunakan try-catch dan fallback agar tidak crash jika data Firestore tidak valid.
 */
fun BerkasDto.toDomain(): BerkasMetadata = try {
    BerkasMetadata(
        id = id,
        permohonanId = permohonanId,
        kategori = try { KategoriBerkas.valueOf(kategori.uppercase()) } catch (e: Exception) { KategoriBerkas.LAINNYA },
        storagePath = storagePath,
        downloadUrl = downloadUrl,
        mime = mime,
        ukuranByte = ukuranByte,
        ownerId = ownerId,
        uploadedAt = Instant.fromEpochMilliseconds(if (uploadedAt > 0) uploadedAt else System.currentTimeMillis()),
        statusVerifikasi = try { StatusVerifikasi.valueOf(statusVerifikasi.uppercase()) } catch (e: Exception) { StatusVerifikasi.MENUNGGU },
        catatanRevisi = catatanRevisi,
        verifiedAt = verifiedAt?.let { Instant.fromEpochMilliseconds(it) },
        verifiedBy = verifiedBy,
    )
} catch (e: Exception) {
    Log.e("BerkasDto", "Error mapping berkas $id: ${e.message}")
    // Fallback object minimal
    BerkasMetadata(
        id = id,
        permohonanId = permohonanId,
        kategori = KategoriBerkas.LAINNYA,
        storagePath = "",
        downloadUrl = "",
        mime = "",
        ukuranByte = 0,
        ownerId = ownerId,
        uploadedAt = Instant.fromEpochMilliseconds(0),
        statusVerifikasi = StatusVerifikasi.DITOLAK
    )
}

/**
 * Konversi domain model [BerkasMetadata] ke [BerkasDto] untuk disimpan ke Firestore.
 */
fun BerkasMetadata.toDto(): BerkasDto = BerkasDto(
    id = id,
    permohonanId = permohonanId,
    kategori = kategori.name,
    storagePath = storagePath,
    downloadUrl = downloadUrl,
    mime = mime,
    ukuranByte = ukuranByte,
    ownerId = ownerId,
    uploadedAt = uploadedAt.toEpochMilliseconds(),
    statusVerifikasi = statusVerifikasi.name,
    catatanRevisi = catatanRevisi,
    verifiedAt = verifiedAt?.toEpochMilliseconds(),
    verifiedBy = verifiedBy,
)
