package com.sistemkp.domain.usecase.akun

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.UserRepository
import com.sistemkp.domain.validator.EmailValidator
import com.sistemkp.domain.validator.KuotaValidator
import com.sistemkp.domain.validator.PasswordValidator

/**
 * Input data untuk pembuatan akun Dosen baru.
 *
 * Requirements: 19.1
 */
data class TambahDosenInput(
    val nip: String,
    val nama: String,
    val programStudi: String,
    val email: String,
    val password: String,
    val kuotaBimbingan: Int,
    val isKoordinator: Boolean = false
)

/**
 * Use Case untuk menambah akun Dosen baru oleh Admin.
 *
 * Koreografi:
 * 1. Validasi input (email, password, NIP, nama, kuota ≥ 1)
 * 2. Cek keunikan email via [UserRepository.searchMahasiswa] dan [UserRepository.searchDosen]
 * 3. Cek keunikan NIP via [UserRepository.searchDosen]
 * 4. Buat akun Firebase Auth via [AuthRepository.createAuthUser]
 * 5. Tulis profil ke Firestore via [UserRepository.createDosen]
 * 6. Jika langkah 5 gagal, rollback best-effort via [AuthRepository.deleteAuthUser]
 *
 * Requirements: 19.1, 19.2, 19.3, 19.4, 19.5, 19.6
 */
class TambahDosenUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {

    /**
     * Menjalankan alur pembuatan akun Dosen.
     *
     * @param input Data form Tambah Dosen Pembimbing.
     * @return [Result.Success] berisi [Unit] jika akun berhasil dibuat,
     *         atau [Result.Error] berisi [AppError] yang mendeskripsikan kegagalan.
     */
    suspend operator fun invoke(input: TambahDosenInput): Result<Unit> {

        // 1. Validasi format email (R19.3)
        val emailValidation = EmailValidator.validate(input.email)
        if (emailValidation is Result.Error) return emailValidation

        // 2. Validasi password
        val passwordValidation = PasswordValidator.validate(input.password)
        if (passwordValidation is Result.Error) return passwordValidation

        // 3. Validasi NIP non-blank (R19.1)
        if (input.nip.isBlank()) {
            return Result.Error(AppError.Validation("NIP tidak boleh kosong"))
        }

        // 4. Validasi nama non-blank (R19.1)
        if (input.nama.isBlank()) {
            return Result.Error(AppError.Validation("Nama tidak boleh kosong"))
        }

        // 5. Validasi kuota bimbingan ≥ 1 (R19.4)
        val kuotaValidation = KuotaValidator.validate(input.kuotaBimbingan)
        if (kuotaValidation is Result.Error) return kuotaValidation

        // 6. Cek keunikan email di akun Dosen (R19.3)
        val emailDosenSearchResult = userRepository.searchDosen(input.email)
        if (emailDosenSearchResult is Result.Error) return emailDosenSearchResult
        val emailDosenMatches = (emailDosenSearchResult as Result.Success).value
        if (emailDosenMatches.any { it.email.equals(input.email, ignoreCase = true) }) {
            return Result.Error(AppError.Validation("Email sudah digunakan"))
        }

        // 7. Cek keunikan email di akun Mahasiswa (R19.3 — email harus unik di seluruh sistem)
        val emailMahasiswaSearchResult = userRepository.searchMahasiswa(input.email)
        if (emailMahasiswaSearchResult is Result.Error) return emailMahasiswaSearchResult
        val emailMahasiswaMatches = (emailMahasiswaSearchResult as Result.Success).value
        if (emailMahasiswaMatches.any { it.email.equals(input.email, ignoreCase = true) }) {
            return Result.Error(AppError.Validation("Email sudah digunakan"))
        }

        // 8. Cek keunikan NIP (R19.3)
        val nipSearchResult = userRepository.searchDosen(input.nip)
        if (nipSearchResult is Result.Error) return nipSearchResult
        val nipMatches = (nipSearchResult as Result.Success).value
        if (nipMatches.any { it.nip == input.nip }) {
            return Result.Error(AppError.Validation("NIP sudah digunakan"))
        }

        // 9. Buat akun Firebase Auth (R19.2)
        val createAuthResult = authRepository.createAuthUser(input.email, input.password)
        if (createAuthResult is Result.Error) return createAuthResult
        val uid = (createAuthResult as Result.Success).value

        // 10. Tulis profil Dosen ke Firestore (R19.2)
        val dosen = Dosen(
            id = uid,
            nip = input.nip,
            nama = input.nama,
            programStudi = input.programStudi,
            email = input.email,
            kuotaBimbinganMaks = input.kuotaBimbingan,
            isKoordinator = input.isKoordinator
        )
        val createProfileResult = userRepository.createDosen(dosen)

        // 11. Rollback best-effort jika Firestore gagal (R19.6)
        if (createProfileResult is Result.Error) {
            authRepository.deleteAuthUser(uid)
            return createProfileResult
        }

        // 12. Sukses
        return Result.Success(Unit)
    }
}
