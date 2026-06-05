package com.sistemkp.domain.repository

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.User
import kotlinx.coroutines.flow.StateFlow

/**
 * Abstraksi operasi autentikasi Firebase Authentication.
 *
 * Seluruh method `suspend` mengembalikan [Result] agar ViewModel dapat
 * menangani sukses/gagal secara eksplisit tanpa try-catch.
 *
 * Requirements: R1, R2, R3, R4, R16, R17, R18, R19, R20, R21, R22
 */
interface AuthRepository {

    /**
     * StateFlow yang memancarkan pengguna yang sedang terautentikasi, atau
     * `null` jika tidak ada sesi aktif. Digunakan oleh `RoleRouter` untuk
     * menentukan navigasi awal dan oleh `LoginUseCase` untuk memvalidasi
     * status sesi.
     */
    val currentUser: StateFlow<User?>

    /**
     * Mengautentikasi pengguna menggunakan email dan kata sandi melalui
     * Firebase Authentication (`signInWithEmailAndPassword`).
     *
     * Mengembalikan [User] domain object jika berhasil. Implementasi WAJIB
     * mengambil profil dari Firestore setelah Firebase Auth sukses untuk
     * memvalidasi field `aktif` (R20.6, R21.6).
     *
     * @param email    Alamat email pengguna.
     * @param password Kata sandi pengguna.
     * @return [Result.Success] berisi [User], atau [Result.Error] berisi
     *         [com.sistemkp.domain.AppError.Auth.InvalidCredentials] jika
     *         kredensial salah, atau
     *         [com.sistemkp.domain.AppError.Auth.AccountDeactivated] jika
     *         akun dinonaktifkan (R20.6, R21.6).
     */
    suspend fun signIn(email: String, password: String): Result<User>

    /**
     * Mengakhiri sesi pengguna saat ini melalui Firebase Authentication
     * (`signOut`) dan menghapus Token_FCM dari record pengguna di Firestore
     * (R2.2, R2.3).
     *
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun signOut(): Result<Unit>

    /**
     * Memicu Firebase Authentication untuk mengirim email reset kata sandi
     * bawaan ke alamat `email` melalui `FirebaseAuth.sendPasswordResetEmail`.
     *
     * Melayani dua jalur:
     * - User flow "Lupa Kata Sandi" (R3.1).
     * - Admin flow "Reset Password" pada halaman Edit Mahasiswa/Dosen
     *   (R20.3, R21.3).
     *
     * Sistem TIDAK mengelola token reset, masa berlaku, atau halaman
     * pembuatan kata sandi baru — seluruh alur diserahkan ke antarmuka
     * bawaan Firebase Authentication.
     *
     * @param email Alamat email tujuan pengiriman email reset.
     * @return [Result.Success] berisi [Unit] jika email berhasil dipicu.
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>

    /**
     * Memperbarui kata sandi pengguna yang sedang login melalui Firebase
     * Authentication dengan re-autentikasi terlebih dahulu menggunakan
     * `currentPassword` (R4.1, R4.2).
     *
     * Method ini TIDAK menulis ke Firestore — hanya memperbarui kredensial
     * di Firebase Authentication.
     *
     * @param currentPassword Kata sandi lama untuk re-autentikasi.
     * @param newPassword     Kata sandi baru yang akan ditetapkan.
     * @return [Result.Success] berisi [Unit] jika berhasil, atau
     *         [Result.Error] berisi [com.sistemkp.domain.AppError.Auth.InvalidCredentials]
     *         jika kata sandi lama salah (R4.2).
     */
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit>

    /**
     * Membuat akun pengguna baru di Firebase Authentication melalui
     * `FirebaseAuth.createUserWithEmailAndPassword(email, password)` dan
     * mengembalikan `uid` yang di-generate Firebase.
     *
     * Dipanggil oleh `TambahMahasiswaUseCase` (R18.2) dan `TambahDosenUseCase`
     * (R19.2). Penyimpanan profil di Firestore dilakukan **setelah** method
     * ini sukses; jika method ini gagal, profil TIDAK ditulis (R18.6, R19.6).
     *
     * @param email    Alamat email akun baru.
     * @param password Kata sandi awal akun baru.
     * @return [Result.Success] berisi `uid` (String) yang di-generate Firebase,
     *         atau [Result.Error] jika pembuatan akun gagal.
     */
    suspend fun createAuthUser(email: String, password: String): Result<String>

    /**
     * Kompensasi best-effort untuk rollback ketika `createAuthUser` sukses
     * tetapi penulisan profil ke Firestore gagal (R18.6, R19.6).
     *
     * Implementasi memanggil `FirebaseUser.delete()` untuk menghapus akun
     * Firebase Auth yang baru dibuat. Kegagalan kompensasi dilog ke
     * Crashlytics tanpa mempengaruhi error utama yang dikembalikan ke UI.
     *
     * @param uid UID akun Firebase Authentication yang akan dihapus.
     * @return [Result.Success] berisi [Unit] jika berhasil, atau
     *         [Result.Error] jika penghapusan gagal (kegagalan ini dilog,
     *         bukan ditampilkan ke UI).
     */
    suspend fun deleteAuthUser(uid: String): Result<Unit>

    /**
     * Menyimpan Token_FCM perangkat ke record pengguna di Firestore setelah
     * login berhasil (R1.5, R12.6).
     *
     * @param uid   UID pengguna yang sedang login.
     * @param token Token FCM perangkat saat ini.
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun saveFcmToken(uid: String, token: String): Result<Unit>

    /**
     * Menghapus Token_FCM dari record pengguna di Firestore saat logout
     * (R2.2). Setelah method ini dipanggil, perangkat tidak akan menerima
     * push notification hingga login berikutnya.
     *
     * @param uid UID pengguna yang sedang logout.
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun deleteFcmToken(uid: String): Result<Unit>

    /**
     * Mengembalikan UID pengguna yang sedang terautentikasi, atau `null`
     * jika tidak ada sesi aktif.
     *
     * Method ini bersifat non-suspend karena membaca state lokal Firebase
     * Authentication secara sinkron tanpa I/O jaringan.
     *
     * @return UID pengguna aktif, atau `null` jika belum login.
     */
    fun getCurrentUserId(): String?
}
