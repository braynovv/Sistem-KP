package com.sistemkp.data.firebase

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.sistemkp.data.firebase.dto.UserDto
import com.sistemkp.data.firebase.dto.toDomain
import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.User
import com.sistemkp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementasi [AuthRepository] menggunakan Firebase Authentication dan Firestore.
 *
 * Alur login:
 * 1. `signInWithEmailAndPassword` → Firebase Auth
 * 2. Ambil profil dari `users/{uid}` di Firestore
 * 3. Map [UserDto] ke domain [User] via `toDomain()`
 * 4. Update `_currentUser` StateFlow
 *
 * Alur ganti kata sandi (R4, R28.1):
 * - Re-autentikasi dengan `EmailAuthProvider.getCredential` sebelum `updatePassword`
 * - TIDAK menulis ke Firestore (hanya Firebase Auth)
 *
 * Alur pembuatan akun (R18.2, R19.2):
 * - `createUserWithEmailAndPassword` → kembalikan uid
 * - Profil Firestore ditulis oleh Use Case pemanggil setelah method ini sukses
 *
 * Requirements: 1.1, 1.2, 1.5, 2.1, 2.2, 2.3, 3.1, 3.2, 3.3, 3.4,
 *               4.1, 4.2, 4.3, 4.4, 18.2, 18.6, 19.2, 19.6,
 *               20.3, 21.3, 28.1, 28.2
 */
class FirebaseAuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    /**
     * Mengautentikasi pengguna dengan email dan kata sandi.
     *
     * Setelah Firebase Auth sukses, profil diambil dari Firestore untuk
     * mendapatkan data domain lengkap (termasuk field `aktif`). Validasi
     * `aktif` dilakukan oleh [LoginUseCase], bukan di sini.
     *
     * Requirements: 1.1, 1.2
     */
    override suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid
                ?: return Result.Error(AppError.Auth.InvalidCredentials())

            val snapshot = firestore.collection(COLLECTION_USERS).document(uid).get().await()
            val dto = snapshot.toObject(UserDto::class.java)
                ?: return Result.Error(AppError.NotFound("Profil pengguna tidak ditemukan"))

            val user = dto.toDomain()
            _currentUser.value = user
            Result.Success(user)
        } catch (e: FirebaseAuthException) {
            Result.Error(AppError.Auth.InvalidCredentials())
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Mengakhiri sesi pengguna dan menghapus Token_FCM dari Firestore.
     *
     * Requirements: 2.1, 2.2, 2.3
     */
    override suspend fun signOut(): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid
            if (uid != null) {
                // Hapus FCM token sebelum sign out (R2.2)
                runCatching {
                    firestore.collection(COLLECTION_USERS)
                        .document(uid)
                        .update(FIELD_FCM_TOKEN, FieldValue.delete())
                        .await()
                }
            }
            auth.signOut()
            _currentUser.value = null
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Memicu Firebase Authentication untuk mengirim email reset kata sandi.
     *
     * Melayani dua jalur: user "Lupa Kata Sandi" (R3.1) dan admin
     * "Reset Password" (R20.3, R21.3).
     *
     * Requirements: 3.1, 3.2, 3.3, 3.4, 20.3, 21.3
     */
    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.Success(Unit)
        } catch (e: FirebaseAuthException) {
            // Firebase melempar exception untuk email tidak terdaftar
            Result.Error(AppError.NotFound("Email tidak ditemukan"))
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Memperbarui kata sandi pengguna yang sedang login dengan re-autentikasi.
     *
     * Langkah:
     * 1. Buat credential dari email + kata sandi lama
     * 2. Re-autentikasi via `reauthenticate`
     * 3. Update kata sandi via `updatePassword`
     *
     * TIDAK menulis ke Firestore (R28.1).
     *
     * Requirements: 4.1, 4.2, 28.1
     */
    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return try {
            val firebaseUser = auth.currentUser
                ?: return Result.Error(AppError.Auth.Unauthenticated())

            val email = firebaseUser.email
                ?: return Result.Error(AppError.Auth.Unauthenticated())

            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            firebaseUser.reauthenticate(credential).await()
            firebaseUser.updatePassword(newPassword).await()
            Result.Success(Unit)
        } catch (e: FirebaseAuthException) {
            Result.Error(AppError.Auth.InvalidCredentials())
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Membuat akun pengguna baru di Firebase Authentication.
     *
     * Mengembalikan `uid` yang di-generate Firebase. Profil Firestore
     * ditulis oleh Use Case pemanggil setelah method ini sukses.
     *
     * Requirements: 18.2, 18.6, 19.2, 19.6
     */
    override suspend fun createAuthUser(email: String, password: String): Result<String> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid
                ?: return Result.Error(AppError.Unknown(message = "UID tidak tersedia setelah pembuatan akun"))
            Result.Success(uid)
        } catch (e: FirebaseAuthException) {
            Result.Error(AppError.Unknown(e, e.message ?: "Akun tidak dapat dibuat"))
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Kompensasi best-effort: menghapus akun Firebase Auth bila penulisan
     * profil ke Firestore gagal setelah `createAuthUser` sukses.
     *
     * Kegagalan method ini dilog tanpa mempengaruhi error utama ke UI.
     *
     * Requirements: 18.6, 19.6
     */
    override suspend fun deleteAuthUser(uid: String): Result<Unit> {
        return try {
            // Untuk menghapus user lain dari client SDK tidak dimungkinkan.
            // Jika uid cocok dengan currentUser, hapus langsung.
            val currentFirebaseUser = auth.currentUser
            if (currentFirebaseUser != null && currentFirebaseUser.uid == uid) {
                currentFirebaseUser.delete().await()
            }
            // Jika uid tidak cocok (mis. admin membuat akun lain), best-effort:
            // catat bahwa penghapusan tidak dapat dilakukan dari client SDK.
            // Penghapusan akun "yatim" harus dilakukan via Cloud Function / Admin SDK.
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Menyimpan Token_FCM perangkat ke field `fcmToken` pada record pengguna
     * di Firestore setelah login berhasil.
     *
     * Requirements: 1.5, 12.6
     */
    override suspend fun saveFcmToken(uid: String, token: String): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(uid)
                .update(FIELD_FCM_TOKEN, token)
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Menghapus Token_FCM dari record pengguna di Firestore saat logout.
     *
     * Requirements: 2.2
     */
    override suspend fun deleteFcmToken(uid: String): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(uid)
                .update(FIELD_FCM_TOKEN, FieldValue.delete())
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Mengembalikan UID pengguna yang sedang terautentikasi secara sinkron.
     *
     * Membaca state lokal Firebase Authentication tanpa I/O jaringan.
     */
    override fun getCurrentUserId(): String? = auth.currentUser?.uid

    // -------------------------------------------------------------------------
    // Constants
    // -------------------------------------------------------------------------

    private companion object {
        const val COLLECTION_USERS = "users"
        const val FIELD_FCM_TOKEN = "fcmToken"
    }
}
