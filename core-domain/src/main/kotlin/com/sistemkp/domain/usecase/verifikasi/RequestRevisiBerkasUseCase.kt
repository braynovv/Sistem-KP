package com.sistemkp.domain.usecase.verifikasi

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.StatusVerifikasi
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.repository.PermohonanRepository
import com.sistemkp.domain.statemachine.StatusVerifikasiStateMachine
import com.sistemkp.domain.validator.CatatanRevisiValidator
import kotlinx.coroutines.flow.first

/**
 * Use case untuk meminta revisi sebuah berkas lampiran oleh Tendik.
 *
 * Alur:
 * 1. Validasi [catatanRevisi] non-blank via [CatatanRevisiValidator] (R10.3).
 * 2. Ambil berkas via [BerkasRepository.getBerkasById] untuk mendapatkan status saat ini.
 * 3. Validasi transisi status berkas ke [StatusVerifikasi.REVISI] via
 *    [StatusVerifikasiStateMachine] (R10.5).
 * 4. Perbarui status berkas ke [StatusVerifikasi.REVISI] beserta catatan revisi
 *    via [BerkasRepository.updateBerkasStatus] (R10.5).
 * 5. Jalankan side-effect engine: ambil semua berkas permohonan, hitung status
 *    permohonan baru via [PermohonanStatusEngine], dan perbarui jika ada perubahan
 *    (R10.7).
 *
 * Validates: Requirements 10.3, 10.5, 10.7
 */
class RequestRevisiBerkasUseCase(
    private val berkasRepository: BerkasRepository,
    private val permohonanRepository: PermohonanRepository
) {

    /**
     * Meminta revisi berkas lampiran dan memperbarui status permohonan jika diperlukan.
     *
     * @param berkasId      ID berkas yang diminta revisi.
     * @param permohonanId  ID permohonan yang memiliki berkas ini.
     * @param tendikId      ID Tendik yang meminta revisi.
     * @param catatanRevisi Catatan revisi wajib dari Tendik (R10.3).
     * @return [Result.Success] jika berhasil, [Result.Error] jika catatan kosong,
     *         transisi ilegal, atau operasi repository gagal.
     */
    suspend operator fun invoke(
        berkasId: String,
        permohonanId: String,
        tendikId: String,
        catatanRevisi: String
    ): Result<Unit> {
        // 1. Validasi catatan revisi non-blank (R10.3)
        val validasiResult = CatatanRevisiValidator.validate(catatanRevisi)
        if (validasiResult is Result.Error) return validasiResult

        // 2. Ambil berkas untuk mendapatkan status saat ini
        val berkasResult = berkasRepository.getBerkasById(berkasId)
        if (berkasResult is Result.Error) return berkasResult

        val berkas = (berkasResult as Result.Success).value

        // 3. Validasi transisi status berkas → REVISI (R10.5)
        val transitionResult = StatusVerifikasiStateMachine.transition(
            current = berkas.statusVerifikasi,
            next = StatusVerifikasi.REVISI
        )
        if (transitionResult is Result.Error) return transitionResult

        // 4. Perbarui status berkas ke REVISI beserta catatan revisi (R10.5)
        val updateResult = berkasRepository.updateBerkasStatus(
            berkasId = berkasId,
            status = StatusVerifikasi.REVISI,
            catatanRevisi = catatanRevisi,
            verifiedBy = tendikId
        )
        if (updateResult is Result.Error) return updateResult

        // 5. Side-effect engine: evaluasi ulang status permohonan (R10.7)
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
