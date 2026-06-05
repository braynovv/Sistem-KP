package com.sistemkp.domain.usecase.akun

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.repository.UserRepository
import com.sistemkp.domain.validator.EmailValidator

/**
 * Input data untuk mengedit profil Mahasiswa.
 *
 * @param uid          UID Mahasiswa yang akan diedit.
 * @param nama         Nama lengkap baru.
 * @param programStudi Program studi baru.
 * @param email        Alamat email baru.
 */
data class EditMahasiswaInput(
    val uid: String,
    val nama: String,
    val programStudi: String,
    val email: String
)

/**
 * Use case untuk mengedit data profil akun Mahasiswa oleh Admin.
 *
 * Alur:
 * 1. Validasi bahwa `nama` tidak kosong (R20.1).
 * 2. Validasi format `email` via [EmailValidator] (R20.2).
 * 3. Ambil profil Mahasiswa terkini dari [UserRepository.getUserById].
 * 4. Delegasi pembaruan ke [UserRepository.updateMahasiswa] dengan data baru (R20.2).
 *
 * Validates: Requirements 20.1, 20.2
 */
class EditMahasiswaUseCase(
    private val userRepository: UserRepository
) {

    /**
     * Memvalidasi input lalu memperbarui profil Mahasiswa di repository.
     *
     * @param input Data edit Mahasiswa yang berisi uid, nama, programStudi, dan email.
     * @return [Result.Success] berisi [Unit] jika berhasil, atau [Result.Error] berisi:
     *         - [AppError.Validation] "Nama tidak boleh kosong" jika nama blank (R20.1).
     *         - [AppError.Validation] "Format email tidak valid" jika email tidak valid (R20.2).
     *         - [AppError.NotFound] jika Mahasiswa dengan uid tidak ditemukan.
     */
    suspend operator fun invoke(input: EditMahasiswaInput): Result<Unit> {
        if (input.nama.isBlank()) {
            return Result.Error(AppError.Validation("Nama tidak boleh kosong"))
        }

        val emailValidation = EmailValidator.validate(input.email)
        if (emailValidation is Result.Error) {
            return emailValidation
        }

        val getUserResult = userRepository.getUserById(input.uid)
        if (getUserResult is Result.Error) {
            return getUserResult
        }

        val existingMahasiswa = (getUserResult as Result.Success).value as? Mahasiswa
            ?: return Result.Error(AppError.NotFound("Akun Mahasiswa tidak ditemukan"))

        val updatedMahasiswa = existingMahasiswa.copy(
            nama = input.nama,
            programStudi = input.programStudi,
            email = input.email
        )

        return userRepository.updateMahasiswa(updatedMahasiswa)
    }
}
