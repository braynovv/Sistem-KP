package com.sistemkp.domain.usecase.auth

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.User
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.UserRepository
import com.sistemkp.domain.validator.EmailValidator

/**
 * Use Case untuk autentikasi login pengguna.
 *
 * Alur:
 * 1. Validasi format email via [EmailValidator].
 * 2. Panggil [AuthRepository.signIn] untuk autentikasi Firebase.
 * 3. Ambil profil lengkap via [UserRepository.getUserById].
 * 4. Periksa field `aktif` — jika false, panggil [AuthRepository.signOut]
 *    dan kembalikan [AppError.Auth.AccountDeactivated].
 * 5. Kembalikan [Result.Success] berisi [User].
 *
 * Requirements: 1.1, 1.2, 1.3, 1.5, 5.1, 5.2, 5.3, 5.4, 20.6, 21.6
 */
class LoginUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {

    /**
     * Mengautentikasi pengguna dengan [email] dan [password].
     *
     * @param email    Alamat email pengguna.
     * @param password Kata sandi pengguna.
     * @return [Result.Success] berisi [User] jika login berhasil dan akun aktif,
     *         atau [Result.Error] berisi:
     *         - [AppError.Validation] jika format email tidak valid (R1.3).
     *         - [AppError.Auth.InvalidCredentials] jika kredensial salah (R1.2).
     *         - [AppError.Auth.AccountDeactivated] jika akun dinonaktifkan (R20.6, R21.6).
     *         - [AppError.NotFound] jika profil pengguna tidak ditemukan di Firestore.
     *         - [AppError.Unknown] untuk kegagalan tak terduga.
     */
    suspend operator fun invoke(email: String, password: String): Result<User> {
        // Langkah 1: Validasi format email (R1.3)
        val emailValidation = EmailValidator.validate(email)
        if (emailValidation is Result.Error) {
            return emailValidation
        }

        // Langkah 2: Autentikasi via Firebase Auth (R1.1, R1.2)
        val signInResult = authRepository.signIn(email, password)
        if (signInResult is Result.Error) {
            return signInResult
        }

        // signIn mengembalikan User dari AuthRepository; ambil uid-nya
        val partialUser = (signInResult as Result.Success).value
        val uid = partialUser.id

        // Langkah 3: Ambil profil lengkap dari Firestore (R1.1)
        val userResult = userRepository.getUserById(uid)
        if (userResult is Result.Error) {
            return userResult
        }

        val user = (userResult as Result.Success).value

        // Langkah 4: Periksa field `aktif` (R20.6, R21.6)
        val isAktif = when (user) {
            is com.sistemkp.domain.model.Mahasiswa -> user.aktif
            is com.sistemkp.domain.model.Dosen     -> user.aktif
            is com.sistemkp.domain.model.Tendik    -> user.aktif
            is com.sistemkp.domain.model.Admin     -> true // Admin tidak memiliki field aktif
        }

        if (!isAktif) {
            // Sign out best-effort; abaikan hasil signOut
            authRepository.signOut()
            return Result.Error(AppError.Auth.AccountDeactivated())
        }

        // Langkah 5: Kembalikan user yang sudah tervalidasi (R1.1, R5.1–5.4)
        return Result.Success(user)
    }
}
