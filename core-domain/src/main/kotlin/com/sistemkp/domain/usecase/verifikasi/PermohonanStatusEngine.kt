package com.sistemkp.domain.usecase.verifikasi

import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.StatusPermohonan
import com.sistemkp.domain.model.StatusVerifikasi

/**
 * Engine komputasi side-effect status Permohonan KP berdasarkan status
 * seluruh berkas lampiran yang dimilikinya.
 *
 * Aturan (R10.6, R10.7):
 * - Jika SEMUA berkas berstatus [StatusVerifikasi.DIVERIFIKASI] → [StatusPermohonan.SAH]
 * - Jika SETIDAKNYA SATU berkas berstatus [StatusVerifikasi.REVISI] atau
 *   [StatusVerifikasi.DITOLAK] → [StatusPermohonan.REVISI]
 * - Selain itu (masih ada berkas [StatusVerifikasi.MENUNGGU]) → `null` (tidak ada perubahan)
 *
 * Validates: Requirements 10.6, 10.7
 */
object PermohonanStatusEngine {

    /**
     * Menghitung status Permohonan baru berdasarkan daftar berkas lampiran.
     *
     * @param berkasList Daftar seluruh berkas lampiran pada sebuah permohonan.
     * @return [StatusPermohonan.SAH] jika semua berkas diverifikasi (R10.6),
     *         [StatusPermohonan.REVISI] jika ada berkas revisi/ditolak (R10.7),
     *         atau `null` jika tidak ada perubahan status yang diperlukan
     *         (masih ada berkas menunggu — permohonan tetap SEDANG_DIVERIFIKASI).
     */
    fun computeNewStatus(berkasList: List<BerkasMetadata>): StatusPermohonan? {
        if (berkasList.isEmpty()) return null
        return when {
            // R10.6 — semua berkas Diverifikasi → SAH
            berkasList.all { it.statusVerifikasi == StatusVerifikasi.DIVERIFIKASI } ->
                StatusPermohonan.SAH

            // R10.7 — ≥1 berkas Revisi atau Ditolak → REVISI
            berkasList.any {
                it.statusVerifikasi == StatusVerifikasi.REVISI ||
                    it.statusVerifikasi == StatusVerifikasi.DITOLAK
            } -> StatusPermohonan.REVISI

            // Masih ada berkas MENUNGGU — tidak ada perubahan status permohonan
            else -> null
        }
    }
}
