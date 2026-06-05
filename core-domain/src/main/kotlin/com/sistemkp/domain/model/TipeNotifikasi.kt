package com.sistemkp.domain.model

/**
 * Tipe peristiwa yang memicu pengiriman notifikasi.
 *
 * Digunakan oleh [Notifikasi] untuk mengidentifikasi jenis peristiwa dan
 * menentukan deep link tujuan saat notifikasi di-tap (R12.4).
 */
enum class TipeNotifikasi {
    /** Permohonan KP baru masuk ke Antrean Verifikasi — dikirim ke seluruh Tendik (R6.6) */
    PERMOHONAN_BARU,

    /** Berkas lampiran diminta revisi oleh Tendik — dikirim ke Mahasiswa pemilik (R10.8) */
    BERKAS_REVISI,

    /** Berkas lampiran ditolak oleh Tendik — dikirim ke Mahasiswa pemilik (R10.8) */
    BERKAS_DITOLAK,

    /** Permohonan KP disahkan (semua berkas diverifikasi) — dikirim ke Mahasiswa + Koordinator (R10.9) */
    PERMOHONAN_SAH,

    /** Plotting Dosen Pembimbing selesai — dikirim ke Mahasiswa pemilik permohonan (R11.6) */
    PLOTTING_SELESAI,

    /** Akun baru berhasil dibuat oleh Admin — dikirim ke pemilik akun baru (R18.5, R19.5) */
    AKUN_DIBUAT,

    /** Email reset kata sandi telah dikirim — dikirim ke pemilik akun (R3.3, R20.3, R21.3) */
    RESET_PASSWORD
}
