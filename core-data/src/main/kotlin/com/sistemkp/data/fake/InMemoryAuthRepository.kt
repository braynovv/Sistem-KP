package com.sistemkp.data.fake

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.model.User
import com.sistemkp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Implementasi in-memory [AuthRepository] untuk Phase 4–5 (sebelum integrasi Firebase).
 *
 * Menyimpan state autentikasi di [MutableStateFlow] dan mengelola kredensial
 * (email → password) serta token FCM di map in-memory.
 *
 * Simulasi penolakan login akun nonaktif (Property 55):
 * - Setelah menemukan user berdasarkan email, implementasi memeriksa field `aktif`
 *   pada [Mahasiswa] dan [Dosen]. Jika `aktif == false`, mengembalikan
 *   [AppError.Auth.AccountDeactivated] tanpa membuat sesi.
 *
 * Requirements: R1, R2, R16.1, R16.2, R17.1, R17.2, R20.5, R21.4
 *
 * @param userRepository Repository pengguna yang digunakan untuk mencari profil
 *                       berdasarkan email dan memvalidasi field `aktif`.
 */
class InMemoryAuthRepository(
    private val userRepository: InMemoryUserRepository
) : AuthRepository {

    // -------------------------------------------------------------------------
    // State
    // -------------------------------------------------------------------------

    private val _currentUser = MutableStateFlow<User?>(null)

    /**
     * StateFlow yang memancarkan pengguna yang sedang terautentikasi, atau
     * `null` jika tidak ada sesi aktif.
     */
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    /** UID pengguna yang sedang login, atau null jika belum login. */
    private val _currentUid = MutableStateFlow<String?>(null)

    // -------------------------------------------------------------------------
    // In-memory credential & token stores
    // -------------------------------------------------------------------------

    /**
     * Map email → password untuk simulasi autentikasi.
     * Key: email (lowercase), Value: plain-text password (in-memory only).
     */
    private val passwordMap = mutableMapOf<String, String>()

    /**
     * Map email → uid untuk pencarian user berdasarkan email.
     */
    private val emailToUidMap = mutableMapOf<String, String>()

    /**
     * Map uid → FCM token untuk simulasi penyimpanan token FCM.
     */
    private val fcmTokenMap = mutableMapOf<String, String>()

    // -------------------------------------------------------------------------
    // Auth operations
    // -------------------------------------------------------------------------

    /**
     * Mengautentikasi pengguna menggunakan email dan kata sandi.
     *
     * Alur:
     * 1. Cari uid berdasarkan email di [emailToUidMap].
     * 2. Validasi password di [passwordMap].
     * 3. Ambil profil dari [userRepository].
     * 4. Periksa field `aktif` — jika false, kembalikan [AppError.Auth.AccountDeactivated]
     *    (Property 55, Requirements 20.6, 21.6).
     * 5. Set [_currentUser] dan [_currentUid], kembalikan [Result.Success].
     *
     * Requirements: R1.1, R1.2, R20.6, R21.6
     */
    override suspend fun signIn(email: String, password: String): Result<User> {
        val normalizedEmail = email.lowercase()
        val uid = emailToUidMap[normalizedEmail]
            ?: return Result.Error(AppError.Auth.InvalidCredentials())

        val storedPassword = passwordMap[normalizedEmail]
        if (storedPassword != password) {
            return Result.Error(AppError.Auth.InvalidCredentials())
        }

        val userResult = userRepository.getUserById(uid)
        if (userResult !is Result.Success) {
            return Result.Error(AppError.Auth.InvalidCredentials())
        }

        val user = userResult.value

        // Property 55: Simulasi penolakan login akun nonaktif (R20.6, R21.6)
        val isAktif = when (user) {
            is Mahasiswa -> user.aktif
            is Dosen     -> user.aktif
            else         -> true // Tendik dan Admin tidak memiliki flow penonaktifan pada MVP
        }
        if (!isAktif) {
            return Result.Error(AppError.Auth.AccountDeactivated())
        }

        _currentUid.value = uid
        _currentUser.value = user
        return Result.Success(user)
    }

    /**
     * Mengakhiri sesi pengguna saat ini dan menghapus token FCM.
     * Requirements: R2.1, R2.2, R2.3
     */
    override suspend fun signOut(): Result<Unit> {
        val uid = _currentUid.value
        if (uid != null) {
            fcmTokenMap.remove(uid)
        }
        _currentUid.value = null
        _currentUser.value = null
        return Result.Success(Unit)
    }

    /**
     * Simulasi pengiriman email reset kata sandi — selalu mengembalikan sukses.
     * Requirements: R3.1, R20.3, R21.3
     */
    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        // Simulasi: selalu sukses tanpa side effect
        return Result.Success(Unit)
    }

    /**
     * Memperbarui kata sandi pengguna yang sedang login.
     * Memvalidasi [currentPassword] sebelum mengganti dengan [newPassword].
     * Requirements: R4.1, R4.2
     */
    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        val uid = _currentUid.value
            ?: return Result.Error(AppError.Auth.Unauthenticated())

        val user = _currentUser.value
            ?: return Result.Error(AppError.Auth.Unauthenticated())

        val normalizedEmail = user.email.lowercase()
        val storedPassword = passwordMap[normalizedEmail]
        if (storedPassword != currentPassword) {
            return Result.Error(AppError.Auth.InvalidCredentials("Kata sandi lama salah"))
        }

        passwordMap[normalizedEmail] = newPassword
        return Result.Success(Unit)
    }

    /**
     * Membuat akun pengguna baru di in-memory store.
     * Menghasilkan UUID sebagai uid dan menyimpan email + password di map.
     * Requirements: R18.2, R19.2
     */
    override suspend fun createAuthUser(email: String, password: String): Result<String> {
        val normalizedEmail = email.lowercase()
        if (emailToUidMap.containsKey(normalizedEmail)) {
            return Result.Error(AppError.Validation("Email '$email' sudah terdaftar"))
        }
        val uid = UUID.randomUUID().toString()
        emailToUidMap[normalizedEmail] = uid
        passwordMap[normalizedEmail] = password
        return Result.Success(uid)
    }

    /**
     * Menghapus akun dari in-memory store (kompensasi rollback).
     * Requirements: R18.6, R19.6
     */
    override suspend fun deleteAuthUser(uid: String): Result<Unit> {
        val email = emailToUidMap.entries.find { it.value == uid }?.key
        if (email != null) {
            emailToUidMap.remove(email)
            passwordMap.remove(email)
        }
        fcmTokenMap.remove(uid)
        return Result.Success(Unit)
    }

    /**
     * Menyimpan token FCM perangkat ke in-memory store.
     * Requirements: R1.5, R12.6
     */
    override suspend fun saveFcmToken(uid: String, token: String): Result<Unit> {
        fcmTokenMap[uid] = token
        return Result.Success(Unit)
    }

    /**
     * Menghapus token FCM dari in-memory store saat logout.
     * Requirements: R2.2
     */
    override suspend fun deleteFcmToken(uid: String): Result<Unit> {
        fcmTokenMap.remove(uid)
        return Result.Success(Unit)
    }

    /**
     * Mengembalikan UID pengguna yang sedang terautentikasi, atau null jika
     * tidak ada sesi aktif.
     */
    override fun getCurrentUserId(): String? = _currentUid.value

    // -------------------------------------------------------------------------
    // Internal helpers (package-private for use by SeedData)
    // -------------------------------------------------------------------------

    /**
     * Directly registers a credential (email → uid, email → password) into the
     * in-memory auth store.
     *
     * Intended for use by [SeedData.seedInMemoryRepositories] to pre-populate
     * deterministic test credentials without going through [createAuthUser]
     * (which generates a random UUID and is designed for the Admin use-case flow).
     *
     * @param uid      The pre-assigned user ID (must match the User stored in UserRepository).
     * @param email    The user's email address.
     * @param password The plain-text password for in-memory authentication.
     */
    internal fun insertCredential(uid: String, email: String, password: String) {
        val normalizedEmail = email.lowercase()
        emailToUidMap[normalizedEmail] = uid
        passwordMap[normalizedEmail] = password
    }
}
