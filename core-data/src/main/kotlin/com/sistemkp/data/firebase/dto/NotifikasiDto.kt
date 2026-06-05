package com.sistemkp.data.firebase.dto

import com.sistemkp.domain.model.Notifikasi
import com.sistemkp.domain.model.TipeNotifikasi
import kotlinx.datetime.Instant

/**
 * Firestore DTO untuk koleksi `notifikasi/{id}`.
 *
 * Semua field memiliki default value agar Firestore dapat melakukan
 * deserialisasi dokumen tanpa no-arg constructor eksplisit.
 *
 * Catatan: Cloud Function adalah penulis tunggal dokumen notifikasi baru
 * pada Phase 7. Client SDK hanya membaca dan menandai notifikasi sebagai
 * dibaca (R12.2).
 *
 * Validates: Requirements 12
 */
data class NotifikasiDto(
    val id: String = "",
    val penerimaUserId: String = "",
    val tipe: String = "",
    val judul: String = "",
    val pesan: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = 0L,           // epoch millis
    val deepLinkUrl: String? = null,
    val referenceId: String? = null,
)

// ---------------------------------------------------------------------------
// Mappers
// ---------------------------------------------------------------------------

/**
 * Konversi [NotifikasiDto] ke domain model [Notifikasi].
 */
fun NotifikasiDto.toDomain(): Notifikasi = Notifikasi(
    id = id,
    penerimaUserId = penerimaUserId,
    tipe = TipeNotifikasi.valueOf(tipe),
    judul = judul,
    pesan = pesan,
    isRead = isRead,
    createdAt = Instant.fromEpochMilliseconds(createdAt),
    deepLinkUrl = deepLinkUrl,
    referenceId = referenceId,
)

/**
 * Konversi domain model [Notifikasi] ke [NotifikasiDto] untuk disimpan ke Firestore.
 */
fun Notifikasi.toDto(): NotifikasiDto = NotifikasiDto(
    id = id,
    penerimaUserId = penerimaUserId,
    tipe = tipe.name,
    judul = judul,
    pesan = pesan,
    isRead = isRead,
    createdAt = createdAt.toEpochMilliseconds(),
    deepLinkUrl = deepLinkUrl,
    referenceId = referenceId,
)
