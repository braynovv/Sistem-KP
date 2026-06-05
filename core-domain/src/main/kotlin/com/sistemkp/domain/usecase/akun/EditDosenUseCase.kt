package com.sistemkp.domain.usecase.akun

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.repository.UserRepository
import com.sistemkp.domain.validator.EmailValidator
import com.sistemkp.domain.validator.KuotaValidator

/**
 * Input data untuk mengedit profil Dosen.
 *
 * @param uid              UID Dosen yang akan diedit.
 * @param nama             Nama lengkap baru.
 * @param programStudi     Program studi baru.
 * @param email            Alamat email baru.
 * @param kuotaBimbingan   Kuota bimbingan maksimum baru (≥ 1).
 * @param isKoordinator    Status koordinator baru.
 */
data class EditDosenInput(
    val uid: String,
    val nama: String,
    val programStudi: String,
    val email: String,
    val kuotaBimbingan: Int,
    val isKoordinator: Boolean
)

/**
 * Use case untuk mengedit data profil akun Dosen oleh Admin.
 *
 * Alur:
 * 1. Validasi bahwa `nama` tidak kosong (R21.1).
 * 2. Validasi format `email` via [EmailValidator] (R21.2).
 * 3. Validasi `kuotaBimbingan` ≥ 1 via [KuotaValidator] (R19.4).
 * 4. Ambil profil Dosen terkini dari [UserRepository.getUserById].
 * 5. Delegasi pembaruan ke [UserRepository.updateDosen] dengan data baru (R21.2).
 *
 * Validates: Requirements 21.1, 21.2
 */
class EditDosenUseCase(
    private val userRepository: UserRepository
) {

    /**
     * Memvalidasi input lalu memperbarui profil Dosen di repository.
     *
     * @param input Data edit Dosen yang berisi uid, nama, programStudi, email,
     *              kuotaBimbingan, dan isKoordinator.
     * @return [Result.Success] berisi [Unit] jika berhasil, atau [Result.Error] berisi:
     *         - [AppError.Validation] "Nama tidak boleh kosong" jika nama blank (R21.1).
     *         - [AppError.Validation] "Format email tidak valid" jika email tidak valid (R21.2).
     *         - [AppError.Validation] "Kuota bimbingan minimal 1" jika kuota < 1 (R19.4).
     *         - [AppError.NotFound] jika Dosen dengan uid tidak ditemukan.
     */
    suspend operator fun invoke(input: EditDosenInput): Result<Unit> {
        if (input.nama.isBlank()) {
            return Result.Error(AppError.Validation("Nama tidak boleh kosong"))
        }

        val emailValidation = EmailValidator.validate(input.email)
        if (emailValidation is Result.Error) {
            return emailValidation
        }

        val kuotaValidation = KuotaValidator.validate(input.kuotaBimbingan)
        if (kuotaValidation is Result.Error) {
            return kuotaValidation
        }

        val getUserResult = userRepository.getUserById(input.uid)
        if (getUserResult is Result.Error) {
            return getUserResult
        }

        val existingDosen = (getUserResult as Result.Success).value as? Dosen
            ?: return Result.Error(AppError.NotFound("Akun Dosen tidak ditemukan"))

        val updatedDosen = existingDosen.copy(
            nama = input.nama,
            programStudi = input.programStudi,
            email = input.email,
            kuotaBimbinganMaks = input.kuotaBimbingan,
            isKoordinator = input.isKoordinator
        )

        return userRepository.updateDosen(updatedDosen)
    }
}
