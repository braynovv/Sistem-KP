package com.sistemkp.domain.usecase.permohonan

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.JenisKP
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.model.PeriodeKP
import com.sistemkp.domain.model.StatusPermohonan
import com.sistemkp.domain.repository.PermohonanRepository
import com.sistemkp.domain.validator.PeriodeValidator
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

/**
 * Input data untuk pengajuan pendaftaran KP baru.
 *
 * Validates: Requirements 6.1, 6.3, 6.4, 6.7
 */
data class SubmitPendaftaranKPInput(
    val mahasiswaId: String,
    val namaMitra: String,
    val alamatMitra: String,
    val jenisKP: JenisKP,
    val periodeMultai: LocalDate,
    val periodeSelesai: LocalDate
)

/**
 * Use case untuk mengajukan pendaftaran KP baru oleh Mahasiswa.
 *
 * Alur:
 * 1. Validasi `namaMitra` non-blank (R6.3).
 * 2. Validasi `alamatMitra` non-blank (R6.3).
 * 3. Validasi periode via [PeriodeValidator] — selesai > mulai (R6.4).
 * 4. Single Active Permohonan gate — cek apakah Mahasiswa sudah memiliki
 *    permohonan aktif (status bukan DITOLAK/SELESAI). Jika ada, tolak (R6.5).
 * 5. Buat [PermohonanKP] baru dengan status [StatusPermohonan.DIAJUKAN] (R6.2).
 * 6. Simpan via [PermohonanRepository.createPermohonan] dan kembalikan ID baru.
 *
 * Validates: Requirements 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7
 */
class SubmitPendaftaranKPUseCase(
    private val permohonanRepository: PermohonanRepository
) {

    /**
     * Mengajukan pendaftaran KP baru.
     *
     * @param input Data form pendaftaran KP dari Mahasiswa.
     * @return [Result.Success] berisi ID permohonan yang baru dibuat,
     *         atau [Result.Error] dengan [AppError.Validation] jika validasi gagal.
     */
    suspend operator fun invoke(input: SubmitPendaftaranKPInput): Result<String> {
        // 1. Validasi nama mitra non-blank (R6.3)
        if (input.namaMitra.isBlank()) {
            return Result.Error(AppError.Validation("Nama mitra tidak boleh kosong"))
        }

        // 2. Validasi alamat mitra non-blank (R6.3)
        if (input.alamatMitra.isBlank()) {
            return Result.Error(AppError.Validation("Alamat mitra tidak boleh kosong"))
        }

        // 3. Validasi periode — selesai harus setelah mulai (R6.4)
        val periodeResult = PeriodeValidator.validate(
            mulai = input.periodeMultai,
            selesai = input.periodeSelesai
        )
        if (periodeResult is Result.Error) {
            return periodeResult
        }

        // 4. Single Active Permohonan gate (R6.5)
        val activeResult = permohonanRepository.getActivePermohonan(input.mahasiswaId)
        if (activeResult is Result.Success && activeResult.value != null) {
            return Result.Error(
                AppError.Validation("Anda sudah memiliki pendaftaran KP yang sedang berlangsung")
            )
        }
        if (activeResult is Result.Error) {
            return activeResult
        }

        // 5. Buat record PermohonanKP baru (R6.2, R6.7)
        val now = Clock.System.now()
        val permohonan = PermohonanKP(
            id = "",
            mahasiswaId = input.mahasiswaId,
            namaMitra = input.namaMitra,
            alamatMitra = input.alamatMitra,
            jenis = input.jenisKP,
            periode = PeriodeKP(mulai = input.periodeMultai, selesai = input.periodeSelesai),
            status = StatusPermohonan.DIAJUKAN,
            createdAt = now,
            updatedAt = now
        )

        // 6. Simpan dan kembalikan ID yang di-generate repository
        return permohonanRepository.createPermohonan(permohonan)
    }
}

// =============================================================================
// Helper — UI gate untuk "Sedang Berlangsung"
// =============================================================================

/**
 * Mengembalikan `true` jika [activePermohonan] non-null, menandakan bahwa
 * Mahasiswa sudah memiliki permohonan KP yang sedang berlangsung.
 *
 * Digunakan oleh UI untuk menentukan apakah layar "Pendaftaran sedang
 * berlangsung" harus ditampilkan, sehingga Mahasiswa tidak dapat membuat
 * permohonan baru selama masih ada permohonan aktif (R6.5).
 *
 * [PermohonanRepository.getActivePermohonan] sudah menjamin bahwa nilai
 * non-null yang dikembalikan adalah permohonan dengan status bukan terminal
 * (bukan DITOLAK atau SELESAI), sehingga cukup memeriksa nullability di sini.
 *
 * @param activePermohonan Hasil dari [PermohonanRepository.getActivePermohonan],
 *                         atau null jika tidak ada permohonan aktif.
 * @return `true` jika ada permohonan aktif yang sedang berlangsung.
 *
 * Validates: Requirement 6.5
 */
fun shouldShowSedangBerlangsung(activePermohonan: PermohonanKP?): Boolean =
    activePermohonan != null
