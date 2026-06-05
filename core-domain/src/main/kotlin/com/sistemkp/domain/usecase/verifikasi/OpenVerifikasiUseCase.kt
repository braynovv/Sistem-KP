package com.sistemkp.domain.usecase.verifikasi

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.StatusPermohonan
import com.sistemkp.domain.repository.PermohonanRepository
import com.sistemkp.domain.statemachine.StatusPermohonanStateMachine

/**
 * Use case untuk membuka detail verifikasi sebuah Permohonan KP oleh Tendik.
 *
 * Alur:
 * 1. Ambil permohonan via [PermohonanRepository.getPermohonanById].
 * 2. Jika status [StatusPermohonan.DIAJUKAN], validasi transisi ke
 *    [StatusPermohonan.SEDANG_DIVERIFIKASI] via [StatusPermohonanStateMachine].
 * 3. Perbarui status permohonan ke [StatusPermohonan.SEDANG_DIVERIFIKASI].
 * 4. Tetapkan Tendik verifikator via [PermohonanRepository.updateTendikVerifikator].
 * 5. Jika status sudah [StatusPermohonan.SEDANG_DIVERIFIKASI], kembalikan
 *    [Result.Success] langsung (idempoten — Tendik membuka ulang detail yang
 *    sudah pernah dibuka).
 *
 * Validates: Requirements 9.4
 */
class OpenVerifikasiUseCase(
    private val permohonanRepository: PermohonanRepository
) {

    /**
     * Membuka detail verifikasi dan melakukan transisi status jika diperlukan.
     *
     * @param permohonanId ID permohonan KP yang akan dibuka.
     * @param tendikId     ID Tendik yang membuka detail verifikasi.
     * @return [Result.Success] jika berhasil atau sudah SEDANG_DIVERIFIKASI,
     *         [Result.Error] jika permohonan tidak ditemukan atau transisi ilegal.
     */
    suspend operator fun invoke(permohonanId: String, tendikId: String): Result<Unit> {
        // 1. Ambil permohonan
        val permohonanResult = permohonanRepository.getPermohonanById(permohonanId)
        if (permohonanResult is Result.Error) return permohonanResult

        val permohonan = (permohonanResult as Result.Success).value

        return when (permohonan.status) {
            // 5. Idempoten — sudah SEDANG_DIVERIFIKASI, tidak perlu transisi ulang
            StatusPermohonan.SEDANG_DIVERIFIKASI -> Result.Success(Unit)

            // 2. Transisi dari DIAJUKAN → SEDANG_DIVERIFIKASI (R9.4)
            StatusPermohonan.DIAJUKAN -> {
                val transitionResult = StatusPermohonanStateMachine.transition(
                    current = StatusPermohonan.DIAJUKAN,
                    next = StatusPermohonan.SEDANG_DIVERIFIKASI
                )
                if (transitionResult is Result.Error) return transitionResult

                // 3. Perbarui status permohonan
                val updateStatusResult = permohonanRepository.updateStatus(
                    id = permohonanId,
                    status = StatusPermohonan.SEDANG_DIVERIFIKASI
                )
                if (updateStatusResult is Result.Error) return updateStatusResult

                // 4. Tetapkan Tendik verifikator
                permohonanRepository.updateTendikVerifikator(
                    id = permohonanId,
                    tendikId = tendikId
                )
            }

            // Status lain tidak diizinkan untuk dibuka sebagai verifikasi baru
            else -> {
                val illegalResult = StatusPermohonanStateMachine.transition(
                    current = permohonan.status,
                    next = StatusPermohonan.SEDANG_DIVERIFIKASI
                )
                // transition() pasti mengembalikan Error di sini karena status
                // selain DIAJUKAN tidak memiliki transisi ke SEDANG_DIVERIFIKASI
                illegalResult as Result.Error
            }
        }
    }
}
