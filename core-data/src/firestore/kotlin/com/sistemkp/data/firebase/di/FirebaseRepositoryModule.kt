package com.sistemkp.data.firebase.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.sistemkp.data.firebase.FirebaseAuthRepositoryImpl
import com.sistemkp.data.firebase.FirebaseStorageRepositoryImpl
import com.sistemkp.data.firebase.FirestoreBerkasRepositoryImpl
import com.sistemkp.data.firebase.FirestoreDosenRepositoryImpl
import com.sistemkp.data.firebase.FirestoreNotifikasiRepositoryImpl
import com.sistemkp.data.firebase.FirestorePermohonanRepositoryImpl
import com.sistemkp.data.firebase.FirestoreUserRepositoryImpl
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.repository.DosenRepository
import com.sistemkp.domain.repository.NotifikasiRepository
import com.sistemkp.domain.repository.PermohonanRepository
import com.sistemkp.domain.repository.StorageRepository
import com.sistemkp.domain.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module yang menyediakan seluruh implementasi Firebase repository sebagai singleton.
 *
 * Modul ini digunakan pada flavor `firestore` (Phase 7) sebagai pengganti
 * [com.sistemkp.data.fake.di.FakeRepositoryModule]. Seluruh interface domain
 * diikat ke implementasi Firebase tanpa mengubah kode Presentation atau Domain.
 *
 * Dependency graph:
 * - [FirebaseAuthRepositoryImpl] bergantung pada [FirebaseAuth] dan [FirebaseFirestore]
 * - [FirestoreUserRepositoryImpl] bergantung pada [FirebaseFirestore]
 * - [FirestorePermohonanRepositoryImpl] bergantung pada [FirebaseFirestore]
 * - [FirestoreBerkasRepositoryImpl] bergantung pada [FirebaseFirestore]
 * - [FirebaseStorageRepositoryImpl] bergantung pada [FirebaseStorage]
 * - [FirestoreNotifikasiRepositoryImpl] bergantung pada [FirebaseFirestore] dan [FirebaseAuth]
 * - [FirestoreDosenRepositoryImpl] bergantung pada [FirebaseFirestore]
 *
 * Firebase singleton instances ([FirebaseAuth], [FirebaseFirestore], [FirebaseStorage])
 * disediakan oleh [com.sistemkp.data.firebase.FirebaseModule].
 *
 * Requirements: seluruh fungsionalitas backend (1–23, 25–28)
 */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseRepositoryModule {

    /**
     * Menyediakan [AuthRepository] yang diimplementasikan oleh [FirebaseAuthRepositoryImpl].
     *
     * Menangani sign-in/sign-out, reset kata sandi, pembuatan akun, re-autentikasi
     * untuk ganti kata sandi, dan persistensi FCM token.
     *
     * Requirements: 1, 2, 3, 4, 18.2, 18.6, 19.2, 19.6, 20.3, 21.3, 28.1, 28.2
     */
    @Provides
    @Singleton
    fun provideFirebaseAuthRepository(
        auth: FirebaseAuth,
        firestore: FirebaseFirestore
    ): AuthRepository = FirebaseAuthRepositoryImpl(auth, firestore)

    /**
     * Menyediakan [UserRepository] yang diimplementasikan oleh [FirestoreUserRepositoryImpl].
     *
     * Menangani CRUD profil pengguna di koleksi `users/{uid}`, pencarian
     * Mahasiswa/Dosen, soft delete (`aktif = false`), dan update foto profil.
     *
     * Requirements: 16, 17, 18, 19, 20, 21, 22, 25.7, 28.2
     */
    @Provides
    @Singleton
    fun provideFirestoreUserRepository(
        firestore: FirebaseFirestore
    ): UserRepository = FirestoreUserRepositoryImpl(firestore)

    /**
     * Menyediakan [PermohonanRepository] yang diimplementasikan oleh
     * [FirestorePermohonanRepositoryImpl].
     *
     * Menangani CRUD permohonan KP di koleksi `permohonan_kp/{id}`, real-time
     * listener via `callbackFlow`, dan paginasi antrean verifikasi (20 dokumen).
     *
     * Requirements: 6.2, 8.1, 8.2, 9.1, 9.5, 10.6, 10.7, 11.1, 13.1, 14.1,
     *               15.1, 24.1, 24.2, 26.3, 28.2
     */
    @Provides
    @Singleton
    fun provideFirestorePermohonanRepository(
        firestore: FirebaseFirestore
    ): PermohonanRepository = FirestorePermohonanRepositoryImpl(firestore)

    /**
     * Menyediakan [BerkasRepository] yang diimplementasikan oleh
     * [FirestoreBerkasRepositoryImpl].
     *
     * Menangani metadata berkas lampiran di sub-koleksi Firestore (bukan file
     * fisik — file fisik dikelola oleh [StorageRepository]).
     *
     * Requirements: 7.1, 23.3
     */
    @Provides
    @Singleton
    fun provideFirestoreBerkasRepository(
        firestore: FirebaseFirestore
    ): BerkasRepository = FirestoreBerkasRepositoryImpl(firestore)

    /**
     * Menyediakan [StorageRepository] yang diimplementasikan oleh
     * [FirebaseStorageRepositoryImpl].
     *
     * Menangani upload, download URL, dan delete berkas fisik (PDF/JPG/PNG)
     * di Firebase Storage dengan batas ukuran 5 MB per file.
     *
     * Requirements: 7.1, 7.5, 7.6, 7.8, 22.4, 23.1, 23.3, 23.4, 23.5, 23.6,
     *               28.2, 28.3
     */
    @Provides
    @Singleton
    fun provideFirebaseStorageRepository(
        storage: FirebaseStorage
    ): StorageRepository = FirebaseStorageRepositoryImpl(storage)

    /**
     * Menyediakan [NotifikasiRepository] yang diimplementasikan oleh
     * [FirestoreNotifikasiRepositoryImpl].
     *
     * Read-only listener pada koleksi `notifikasi` yang difilter berdasarkan
     * `penerimaUserId == currentUser.uid`. Satu-satunya operasi tulis client-side
     * adalah `markAsRead` yang memodifikasi field `dibaca` pada notifikasi milik
     * user yang sedang sign-in (`penerimaUserId == currentUser.uid`).
     *
     * Requirements: 12.1, 12.2, 12.3, 12.4, 12.6, 24.1
     */
    @Provides
    @Singleton
    fun provideFirestoreNotifikasiRepository(
        firestore: FirebaseFirestore,
        auth: FirebaseAuth
    ): NotifikasiRepository = FirestoreNotifikasiRepositoryImpl(firestore, auth)

    /**
     * Menyediakan [DosenRepository] yang diimplementasikan oleh
     * [FirestoreDosenRepositoryImpl].
     *
     * Menangani query `observeDosenAktif` (role IN [Dosen, Koordinator] && aktif == true)
     * dan validasi `isDosenSedangMembimbing` untuk penonaktifan akun Dosen.
     *
     * Requirements: 11.3, 21.5, 21.6
     */
    @Provides
    @Singleton
    fun provideFirestoreDosenRepository(
        firestore: FirebaseFirestore
    ): DosenRepository = FirestoreDosenRepositoryImpl(firestore)
}
