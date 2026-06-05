package com.sistemkp.domain.usecase.verifikasi

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.StatusVerifikasi
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.repository.PermohonanRepository
import com.sistemkp.domain.statemachine.StatusVerifikasiStateMachine
import kotlinx.coroutines.flow.first

/**
 * Use case untuk memverifikasi sebuah berkas lampiran oleh Tendik.
 *
 * Alur:
 * 1. Ambil berkas via [BerkasRepository.getBerkasById] untuk mendapatkan status saat ini.
 * 2. Validasi transisi status berkas ke [StatusVerifikasi.DIVERIFIKASI] via
 *    [StatusVerifikasiStateMachine] (R10.2).
 * 3. Perbarui status berkas ke [StatusVerifikasi.DIVERIFIKASI] via
 *    [BerkasRepository.updateBerkasStatus].
 * 4. Jalankan side-effect engine: ambil semua berkas permohonan, hitung status
 *    permohonan baru via [PermohonanStatusEngine], dan perbarui jika ada perubahan
 *    (R10.6, R10.7).
 *
 * Validates: Requirements 10.1, 10.2, 10.6, 10.7
 */
class VerifikasiBerkasUseCase(
    private val berkasRepository: BerkasRepository,
    private val permohonanRepository: PermohonanRepository
) {

    /**
     * Memverifikasi berkas lampiran dan memperbarui status permohonan jika diperlukan.
     *
     * @param berkasId     ID berkas yang akan diverifikasi.
     * @param permohonanId ID permohonan yang memiliki berkas ini.
     * @param tendikId     ID Tendik yang melakukan verifikasi.
     * @return [Result.Success] jika berhasil, [Result.Error] jika transisi ilegal
     *         atau operasi repository gagal.
     */
    suspend operator fun invoke(
        berkasId: String,
        permohonanId: String,
        tendikId: String
    ): Result<Unit> {
        // 1. Ambil berkas untuk mendapatkan status saat ini
        val berkasResult = berkasRepository.getBerkasById(berkasId)
        if (berkasResult is Result.Error) return berkasResult

        val berkas = (berkasResult as Result.Success).value

        // 2. Validasi transisi status berkas → DIVERIFIKASI (R10.2)
        val transitionResult = StatusVerifikasiStateMachine.transition(
            current = berkas.statusVerifikasi,
            next = StatusVerifikasi.DIVERIFIKASI
        )
        if (transitionResult is Result.Error) return transitionResult

        // 3. Perbarui status berkas ke DIVERIFIKASI
        val updateResult = berkasRepository.updateBerkasStatus(
            berkasId = berkasId,
            status = StatusVerifikasi.DIVERIFIKASI,
            verifiedBy = tendikId
        )
        if (updateResult is Result.Error) return updateResult

        // 4. Side-effect engine: evaluasi ulang status permohonan (R10.6, R10.7)
        return applyPermohonanSideEffect(permohonanId)
    }

    /**
     * Mengambil semua berkas permohonan dan memperbarui status permohonan
     * berdasarkan hasil [PermohonanStatusEngine.computeNewStatus].
     */
    private suspend fun applyPermohonanSideEffect(permohonanId: String): Result<Unit> {
        val allBerkas = berkasRepository.observeBerkasByPermohonan(permohonanId).first()
        val newStatus = PermohonanStatusEngine.computeNewStatus(allBerkas)
            ?: return Result.Success(Unit) // Tidak ada perubahan status permohonan

        return permohonanRepository.updateStatus(
            id = permohonanId,
            status = newStatus
        )
    }
}
