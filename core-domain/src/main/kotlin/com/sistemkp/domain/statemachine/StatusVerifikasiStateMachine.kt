package com.sistemkp.domain.statemachine

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.StatusVerifikasi

/**
 * State machine untuk transisi [StatusVerifikasi] per berkas lampiran.
 *
 * Tabel transisi legal (Requirements 7.7, 10.2, 10.4, 10.5):
 *
 * | Status Asal    | Status Tujuan yang Diizinkan              |
 * |----------------|-------------------------------------------|
 * | MENUNGGU       | DIVERIFIKASI, DITOLAK, REVISI             |
 * | REVISI         | MENUNGGU                                  |
 * | DITOLAK        | MENUNGGU                                  |
 * | DIVERIFIKASI   | (tidak ada — terminal/terkunci, R10.2)    |
 *
 * Aturan kunci:
 * - Tendik dapat memverifikasi, menolak, atau meminta revisi berkas yang berstatus MENUNGGU (R10.2, R10.4, R10.5).
 * - Mahasiswa yang mengunggah berkas pengganti pada berkas berstatus REVISI atau DITOLAK
 *   akan mereset status berkas tersebut kembali ke MENUNGGU (R7.7).
 * - DIVERIFIKASI adalah status terminal yang terkunci — sekali diverifikasi,
 *   status berkas tidak dapat diubah lagi (R10.2).
 */
object StatusVerifikasiStateMachine {

    /**
     * Tabel transisi legal: memetakan setiap status ke himpunan status tujuan yang diizinkan.
     *
     * DIVERIFIKASI dipetakan ke himpunan kosong karena merupakan status terminal (R10.2).
     */
    val transitions: Map<StatusVerifikasi, Set<StatusVerifikasi>> = mapOf(
        StatusVerifikasi.MENUNGGU     to setOf(
            StatusVerifikasi.DIVERIFIKASI,
            StatusVerifikasi.DITOLAK,
            StatusVerifikasi.REVISI
        ),
        StatusVerifikasi.REVISI       to setOf(StatusVerifikasi.MENUNGGU),
        StatusVerifikasi.DITOLAK      to setOf(StatusVerifikasi.MENUNGGU),
        StatusVerifikasi.DIVERIFIKASI to emptySet()
    )

    /**
     * Melakukan transisi dari [current] ke [next].
     *
     * @param current Status berkas saat ini.
     * @param next    Status berkas yang diinginkan.
     * @return [Result.Success] berisi [next] jika transisi legal;
     *         [Result.Error] berisi [AppError.IllegalTransition] jika transisi tidak diizinkan.
     */
    fun transition(
        current: StatusVerifikasi,
        next: StatusVerifikasi
    ): Result<StatusVerifikasi> {
        val allowed = transitions[current] ?: emptySet()
        return if (next in allowed) {
            Result.Success(next)
        } else {
            Result.Error(AppError.IllegalTransition(from = current.name, to = next.name))
        }
    }
}
