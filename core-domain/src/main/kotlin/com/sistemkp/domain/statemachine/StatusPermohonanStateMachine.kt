package com.sistemkp.domain.statemachine

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.StatusPermohonan

/**
 * State machine untuk [StatusPermohonan] yang mendefinisikan tabel transisi legal
 * dan memvalidasi setiap perpindahan status Permohonan KP.
 *
 * Tabel transisi (sesuai design.md):
 * ```
 * DIAJUKAN           → {SEDANG_DIVERIFIKASI}
 * SEDANG_DIVERIFIKASI → {REVISI, SAH, DITOLAK}
 * REVISI             → {SEDANG_DIVERIFIKASI}
 * SAH                → {DIPLOTTING}
 * DIPLOTTING         → {SELESAI}
 * DITOLAK            → {}  (terminal state)
 * SELESAI            → {}  (terminal state)
 * ```
 *
 * Validates: Requirements 6.2, 9.4, 10.6, 10.7, 11.4
 */
object StatusPermohonanStateMachine {

    /**
     * Tabel transisi legal: memetakan setiap status ke himpunan status tujuan
     * yang diizinkan. Status terminal (DITOLAK, SELESAI) dipetakan ke himpunan
     * kosong untuk menegaskan bahwa tidak ada transisi yang valid dari state tersebut.
     */
    val legalTransitions: Map<StatusPermohonan, Set<StatusPermohonan>> = mapOf(
        // R6.2, R9.4 — Tendik membuka detail permohonan mengubah status ke SEDANG_DIVERIFIKASI
        StatusPermohonan.DIAJUKAN to setOf(
            StatusPermohonan.SEDANG_DIVERIFIKASI
        ),
        // R10.6 — semua berkas Diverifikasi → SAH
        // R10.7 — ≥1 berkas Revisi/Ditolak → REVISI
        // Tendik dapat menolak permohonan → DITOLAK
        StatusPermohonan.SEDANG_DIVERIFIKASI to setOf(
            StatusPermohonan.REVISI,
            StatusPermohonan.SAH,
            StatusPermohonan.DITOLAK
        ),
        // R7.7 — Mahasiswa unggah ulang berkas pengganti → kembali ke SEDANG_DIVERIFIKASI
        StatusPermohonan.REVISI to setOf(
            StatusPermohonan.SEDANG_DIVERIFIKASI
        ),
        // R11.4 — Koordinator simpan plotting → DIPLOTTING
        StatusPermohonan.SAH to setOf(
            StatusPermohonan.DIPLOTTING
        ),
        // KP selesai dilaksanakan → SELESAI
        StatusPermohonan.DIPLOTTING to setOf(
            StatusPermohonan.SELESAI
        ),
        // Terminal states — tidak ada transisi yang valid
        StatusPermohonan.DITOLAK to emptySet(),
        StatusPermohonan.SELESAI to emptySet()
    )

    /**
     * Memvalidasi dan menjalankan transisi dari [current] ke [next].
     *
     * @param current Status Permohonan saat ini.
     * @param next    Status Permohonan tujuan yang diminta.
     * @return [Result.Success] berisi [next] jika transisi legal,
     *         atau [Result.Error] berisi [AppError.IllegalTransition] jika tidak legal.
     */
    fun transition(
        current: StatusPermohonan,
        next: StatusPermohonan
    ): Result<StatusPermohonan> {
        val allowed = legalTransitions[current] ?: emptySet()
        return if (next in allowed) {
            Result.Success(next)
        } else {
            Result.Error(
                AppError.IllegalTransition(
                    from = current.name,
                    to = next.name
                )
            )
        }
    }
}
