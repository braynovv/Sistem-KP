package com.sistemkp.domain.usecase.verifikasi

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.StatusVerifikasi
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.repository.PermohonanRepository
import com.sistemkp.domain.statemachine.StatusVerifikasiStateMachine
import com.sistemkp.domain.validator.CatatanRevisiValidator
import kotlinx.coroutines.flow.first

/**
 * Use case untuk menolak sebuah berkas lampiran oleh Tendik.
 *
 * Alur:
 * 1. Validasi [catatanRevisi] non-blank via [CatatanRevisiValidator] (R10.3).
 * 2. Ambil berkas via [BerkasRepository.getBerkasById] untuk mendapatkan status saat ini.
 * 3. Validasi transisi status berkas ke [StatusVerifikasi.DITOLAK] via
 *    [StatusVerifikasiStateMachine] (R10.4).
 * 4. Perbarui status berkas ke [StatusVerifikasi.DITOLAK] beserta catatan revisi
 *    via [BerkasRepository.updateBerkasStatus] (R10.4).
 * 5. Jalankan side-effect engine: ambil semua berkas permohonan, hitung status
 *    permohonan baru via [PermohonanStatusEngine], dan perbarui jika ada perubahan
 *    (R10.7).
 *
 * Validates: Requirements 10.3, 10.4, 10.7
 */
class TolakBerkasUseCase(
    private val berkasRepository: BerkasRepository,
    private val permohonanRepository: PermohonanRepository
) {

    /**
     * Menolak berkas lampiran dan memperbarui status permohonan jika diperlukan.
     *
     * @param berkasId      ID berkas yang ditolak.
     * @param permohonanId  ID permohonan yang memiliki berkas ini.
     * @param tendikId      ID Tendik yang menolak berkas.
     * @param catatanRevisi Catatan alasan penolakan wajib dari Tendik (R10.3).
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

        // 3. Validasi transisi status berkas → DITOLAK (R10.4)
        val transitionResult = StatusVerifikasiStateMachine.transition(
            current = berkas.statusVerifikasi,
            next = StatusVerifikasi.DITOLAK
        )
        if (transitionResult is Result.Error) return transitionResult

        // 4. Perbarui status berkas ke DITOLAK beserta catatan revisi (R10.4)
        val updateResult = berkasRepository.updateBerkasStatus(
            berkasId = berkasId,
            status = StatusVerifikasi.DITOLAK,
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
