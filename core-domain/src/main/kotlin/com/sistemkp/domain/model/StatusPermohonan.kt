package com.sistemkp.domain.model

/**
 * Status keseluruhan Permohonan KP.
 *
 * State machine transitions:
 * - DIAJUKAN → SEDANG_DIVERIFIKASI (Tendik buka detail, R9.4)
 * - SEDANG_DIVERIFIKASI → REVISI (≥1 berkas Revisi/Ditolak, R10.7)
 * - SEDANG_DIVERIFIKASI → SAH (semua berkas Diverifikasi, R10.6)
 * - SEDANG_DIVERIFIKASI → DITOLAK (keputusan Tendik)
 * - REVISI → SEDANG_DIVERIFIKASI (Mahasiswa unggah ulang berkas, R7.7)
 * - SAH → DIPLOTTING (Koordinator simpan plotting, R11.4)
 * - DIPLOTTING → SELESAI (KP selesai, future)
 *
 * Validates: Requirements 6.1, 6.4, 6.7, 11.5
 */
enum class StatusPermohonan {
    DIAJUKAN,
    SEDANG_DIVERIFIKASI,
    REVISI,
    DITOLAK,
    SAH,
    DIPLOTTING,
    SELESAI
}
