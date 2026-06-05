package com.sistemkp.domain.usecase.akun

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.UserRepository
import com.sistemkp.domain.validator.EmailValidator
import com.sistemkp.domain.validator.PasswordValidator

/**
 * Input data untuk pembuatan akun Mahasiswa baru.
 *
 * Requirements: 18.1
 */
data class TambahMahasiswaInput(
    val nim: String,
    val nama: String,
    val programStudi: String,
    val email: String,
    val password: String
)

/**
 * Use Case untuk menambah akun Mahasiswa baru oleh Admin.
 *
 * Koreografi:
 * 1. Validasi input (email, password, NIM, nama)
 * 2. Cek keunikan email dan NIM via [UserRepository.searchMahasiswa]
 * 3. Buat akun Firebase Auth via [AuthRepository.createAuthUser]
 * 4. Tulis profil ke Firestore via [UserRepository.createMahasiswa]
 * 5. Jika langkah 4 gagal, rollback best-effort via [AuthRepository.deleteAuthUser]
 *
 * Requirements: 18.1, 18.2, 18.3, 18.4, 18.5, 18.6
 */
class TambahMahasiswaUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {

    /**
     * Menjalankan alur pembuatan akun Mahasiswa.
     *
     * @param input Data form Tambah Akun Mahasiswa.
     * @return [Result.Success] berisi [Unit] jika akun berhasil dibuat,
     *         atau [Result.Error] berisi [AppError] yang mendeskripsikan kegagalan.
     */
    suspend operator fun invoke(input: TambahMahasiswaInput): Result<Unit> {

        // 1. Validasi format email (R18.4)
        val emailValidation = EmailValidator.validate(input.email)
        if (emailValidation is Result.Error) return emailValidation

        // 2. Validasi password
        val passwordValidation = PasswordValidator.validate(input.password)
        if (passwordValidation is Result.Error) return passwordValidation

        // 3. Validasi NIM non-blank (R18.1)
        if (input.nim.isBlank()) {
            return Result.Error(AppError.Validation("NIM tidak boleh kosong"))
        }

        // 4. Validasi nama non-blank (R18.1)
        if (input.nama.isBlank()) {
            return Result.Error(AppError.Validation("Nama tidak boleh kosong"))
        }

        // 5. Cek keunikan email (R18.3)
        val emailSearchResult = userRepository.searchMahasiswa(input.email)
        if (emailSearchResult is Result.Error) return emailSearchResult
        val emailMatches = (emailSearchResult as Result.Success).value
        if (emailMatches.any { it.email.equals(input.email, ignoreCase = true) }) {
            return Result.Error(AppError.Validation("Email sudah digunakan"))
        }

        // 6. Cek keunikan NIM (R18.3)
        val nimSearchResult = userRepository.searchMahasiswa(input.nim)
        if (nimSearchResult is Result.Error) return nimSearchResult
        val nimMatches = (nimSearchResult as Result.Success).value
        if (nimMatches.any { it.nim == input.nim }) {
            return Result.Error(AppError.Validation("NIM sudah digunakan"))
        }

        // 7. Buat akun Firebase Auth (R18.2)
        val createAuthResult = authRepository.createAuthUser(input.email, input.password)
        if (createAuthResult is Result.Error) return createAuthResult
        val uid = (createAuthResult as Result.Success).value

        // 8. Tulis profil Mahasiswa ke Firestore (R18.2)
        val mahasiswa = Mahasiswa(
            id = uid,
            nim = input.nim,
            nama = input.nama,
            programStudi = input.programStudi,
            email = input.email
        )
        val createProfileResult = userRepository.createMahasiswa(mahasiswa)

        // 9. Rollback best-effort jika Firestore gagal (R18.6)
        if (createProfileResult is Result.Error) {
            authRepository.deleteAuthUser(uid)
            return createProfileResult
        }

        // 10. Sukses
        return Result.Success(Unit)
    }
}
