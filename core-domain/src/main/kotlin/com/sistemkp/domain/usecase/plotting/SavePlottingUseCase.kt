package com.sistemkp.domain.usecase.plotting

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.PlottingDosbing
import com.sistemkp.domain.model.StatusPermohonan
import com.sistemkp.domain.repository.PermohonanRepository
import com.sistemkp.domain.statemachine.StatusPermohonanStateMachine
import kotlinx.datetime.Clock

/**
 * Input data untuk menyimpan keputusan plotting Dosen Pembimbing.
 *
 * Validates: Requirements 11.2, 11.3, 11.4, 11.5
 */
data class SavePlottingInput(
    val permohonanId: String,
    val dosbingUtamaId: String,
    val dosbingPendampingId: String,
    val koordinatorId: String
)

/**
 * Use case untuk menyimpan keputusan plotting Dosen Pembimbing oleh Koordinator KP.
 *
 * Alur:
 * 1. Validasi `dosbingUtamaId != dosbingPendampingId` — Dosbing Utama dan
 *    Pendamping tidak boleh sama (R11.5).
 * 2. Validasi `dosbingUtamaId` dan `dosbingPendampingId` non-blank (R11.3).
 * 3. Ambil permohonan via [PermohonanRepository.getPermohonanById] — kembalikan
 *    error jika gagal.
 * 4. Validasi status permohonan adalah [StatusPermohonan.SAH] — kembalikan
 *    [AppError.IllegalTransition] jika bukan SAH (R11.4).
 * 5. Validasi transisi SAH → DIPLOTTING via [StatusPermohonanStateMachine] (R11.4).
 * 6. Buat [PlottingDosbing] dengan timestamp saat ini.
 * 7. Simpan plotting via [PermohonanRepository.savePlotting] dan kembalikan hasilnya.
 *
 * Validates: Requirements 11.1, 11.2, 11.3, 11.4, 11.5
 */
class SavePlottingUseCase(
    private val permohonanRepository: PermohonanRepository
) {

    /**
     * Menyimpan keputusan plotting Dosen Pembimbing dan mengubah status
     * permohonan menjadi [StatusPermohonan.DIPLOTTING].
     *
     * @param input Data plotting dari Koordinator KP.
     * @return [Result.Success] berisi [Unit] jika berhasil,
     *         atau [Result.Error] dengan [AppError] yang sesuai jika gagal.
     */
    suspend operator fun invoke(input: SavePlottingInput): Result<Unit> {
        // 1. Validasi Dosbing Utama ≠ Dosbing Pendamping (R11.5)
        if (input.dosbingUtamaId == input.dosbingPendampingId) {
            return Result.Error(
                AppError.Validation("Dosen Pembimbing Utama dan Pendamping tidak boleh sama")
            )
        }

        // 2. Validasi dosbingUtamaId dan dosbingPendampingId non-blank (R11.3)
        if (input.dosbingUtamaId.isBlank()) {
            return Result.Error(
                AppError.Validation("Dosen Pembimbing Utama tidak boleh kosong")
            )
        }
        if (input.dosbingPendampingId.isBlank()) {
            return Result.Error(
                AppError.Validation("Dosen Pembimbing Pendamping tidak boleh kosong")
            )
        }

        // 3. Ambil permohonan berdasarkan ID
        val permohonanResult = permohonanRepository.getPermohonanById(input.permohonanId)
        if (permohonanResult is Result.Error) {
            return permohonanResult
        }
        val permohonan = (permohonanResult as Result.Success).value

        // 4. Validasi status permohonan adalah SAH (R11.4)
        if (permohonan.status != StatusPermohonan.SAH) {
            return Result.Error(
                AppError.IllegalTransition(
                    from = permohonan.status.name,
                    to = StatusPermohonan.DIPLOTTING.name
                )
            )
        }

        // 5. Validasi transisi SAH → DIPLOTTING via state machine (R11.4)
        val transitionResult = StatusPermohonanStateMachine.transition(
            current = StatusPermohonan.SAH,
            next = StatusPermohonan.DIPLOTTING
        )
        if (transitionResult is Result.Error) {
            return transitionResult
        }

        // 6. Buat PlottingDosbing dengan timestamp saat ini
        val plotting = PlottingDosbing(
            dosbingUtamaId = input.dosbingUtamaId,
            dosbingPendampingId = input.dosbingPendampingId,
            plottedAt = Clock.System.now()
        )

        // 7. Simpan plotting dan kembalikan hasilnya (R11.4)
        return permohonanRepository.savePlotting(
            id = input.permohonanId,
            plotting = plotting,
            koordinatorId = input.koordinatorId
        )
    }
}
