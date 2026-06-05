package com.sistemkp.domain.model

import kotlinx.datetime.Instant

/**
 * Metadata berkas lampiran KP yang disimpan di Firestore.
 *
 * Berkas fisik (PDF/JPG/PNG) disimpan di Firebase Storage; Firestore hanya
 * menyimpan metadata ini (R7.1, R7.8, R23.3).
 *
 * @param id           ID unik dokumen metadata berkas di Firestore
 * @param permohonanId ID permohonan KP yang memiliki berkas ini
 * @param kategori     Kategori berkas (mis. TRANSKRIP_NILAI, KTM)
 * @param storagePath  Path kanonik di Firebase Storage, mis. "kp/{ownerId}/{permohonanId}/{uuid}.{ext}"
 * @param downloadUrl  URL akses (tokenized) hasil StorageReference.getDownloadUrl()
 * @param mime         Tipe MIME berkas: application/pdf, image/jpeg, atau image/png
 * @param ukuranByte   Ukuran berkas dalam byte (maksimum 5 MB = 5_242_880 byte)
 * @param ownerId      ID Mahasiswa pemilik berkas
 * @param uploadedAt   Timestamp saat berkas diunggah
 * @param statusVerifikasi Status verifikasi berkas oleh Tendik (default: MENUNGGU)
 * @param catatanRevisi    Catatan revisi dari Tendik, diisi saat status REVISI atau DITOLAK
 * @param verifiedAt       Timestamp saat berkas diverifikasi/ditolak/direvisi oleh Tendik
 * @param verifiedBy       ID Tendik yang melakukan verifikasi
 */
data class BerkasMetadata(
    val id: String,
    val permohonanId: String,
    val kategori: KategoriBerkas,
    val storagePath: String,
    val downloadUrl: String,
    val mime: String,
    val ukuranByte: Long,
    val ownerId: String,
    val uploadedAt: Instant,
    val statusVerifikasi: StatusVerifikasi = StatusVerifikasi.MENUNGGU,
    val catatanRevisi: String? = null,
    val verifiedAt: Instant? = null,
    val verifiedBy: String? = null
)
