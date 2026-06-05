package com.sistemkp.domain.model

import kotlinx.datetime.Instant

/**
 * Record notifikasi yang dikirim ke pengguna dan disimpan di Firestore (R12.2).
 *
 * Pada Phase 7, Cloud Function adalah penulis tunggal dokumen notifikasi baru.
 * Client SDK hanya membaca dan menandai notifikasi sebagai dibaca via
 * [NotifikasiRepository.markAsRead].
 *
 * @param id              ID unik dokumen notifikasi di Firestore
 * @param penerimaUserId  ID pengguna penerima notifikasi
 * @param tipe            Tipe peristiwa yang memicu notifikasi
 * @param judul           Judul notifikasi (ditampilkan sebagai push notification title)
 * @param pesan           Isi pesan notifikasi (ditampilkan sebagai push notification body)
 * @param isRead          Status baca notifikasi (default: false)
 * @param createdAt       Timestamp saat notifikasi dibuat
 * @param deepLinkUrl     URL deep link untuk navigasi saat notifikasi di-tap, mis. "kpapp://detail-pengajuan/{id}"
 * @param referenceId     ID entitas terkait (permohonanId, berkasId, dll.) untuk konteks tambahan
 */
data class Notifikasi(
    val id: String,
    val penerimaUserId: String,
    val tipe: TipeNotifikasi,
    val judul: String,
    val pesan: String,
    val isRead: Boolean = false,
    val createdAt: Instant,
    val deepLinkUrl: String? = null,
    val referenceId: String? = null
)
