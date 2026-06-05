package com.sistemkp.data.fake.di

import com.sistemkp.data.fake.InMemoryAuthRepository
import com.sistemkp.data.fake.InMemoryBerkasRepository
import com.sistemkp.data.fake.InMemoryDosenRepository
import com.sistemkp.data.fake.InMemoryNotifikasiRepository
import com.sistemkp.data.fake.InMemoryPermohonanRepository
import com.sistemkp.data.fake.InMemoryStorageRepository
import com.sistemkp.data.fake.InMemoryUserRepository
import com.sistemkp.data.fake.SeedData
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
 * Hilt module yang menyediakan seluruh implementasi InMemory repository sebagai singleton.
 *
 * Modul ini digunakan pada flavor `fake` (Phase 4–5) sebelum integrasi Firebase.
 * Pada Phase 7, modul ini digantikan oleh `FirebaseRepositoryModule` di flavor `firestore`
 * tanpa mengubah kode Presentation atau Domain.
 *
 * Dependency graph:
 * - [InMemoryAuthRepository] bergantung pada [InMemoryUserRepository]
 * - [InMemoryDosenRepository] bergantung pada [InMemoryUserRepository] dan [InMemoryPermohonanRepository]
 * - Semua repository lain tidak memiliki dependensi antar-repository
 *
 * Requirements: 1, 6, 7, 9, 11, 12, 16, 17
 */
@Module
@InstallIn(SingletonComponent::class)
object FakeRepositoryModule {

    // -------------------------------------------------------------------------
    // Concrete InMemory implementations (singletons)
    // -------------------------------------------------------------------------

    /**
     * Menyediakan [InMemoryUserRepository] sebagai singleton.
     * Digunakan langsung oleh [InMemoryAuthRepository] dan [InMemoryDosenRepository].
     */
    @Provides
    @Singleton
    fun provideInMemoryUserRepository(): InMemoryUserRepository {
        return InMemoryUserRepository()
    }

    /**
     * Menyediakan [InMemoryPermohonanRepository] sebagai singleton.
     * Digunakan langsung oleh [InMemoryDosenRepository].
     */
    @Provides
    @Singleton
    fun provideInMemoryPermohonanRepository(): InMemoryPermohonanRepository {
        return InMemoryPermohonanRepository()
    }

    /**
     * Menyediakan [InMemoryBerkasRepository] sebagai singleton.
     */
    @Provides
    @Singleton
    fun provideInMemoryBerkasRepository(): InMemoryBerkasRepository = InMemoryBerkasRepository()

    /**
     * Menyediakan [InMemoryStorageRepository] sebagai singleton.
     */
    @Provides
    @Singleton
    fun provideInMemoryStorageRepository(): InMemoryStorageRepository = InMemoryStorageRepository()

    /**
     * Menyediakan [InMemoryNotifikasiRepository] sebagai singleton.
     */
    @Provides
    @Singleton
    fun provideInMemoryNotifikasiRepository(): InMemoryNotifikasiRepository =
        InMemoryNotifikasiRepository()

    /**
     * Menyediakan [InMemoryDosenRepository] sebagai singleton.
     *
     * Bergantung pada [InMemoryUserRepository] (untuk [observeDosenAktif]) dan
     * [InMemoryPermohonanRepository] (untuk [isDosenSedangMembimbing]).
     */
    @Provides
    @Singleton
    fun provideInMemoryDosenRepository(
        userRepository: InMemoryUserRepository,
        permohonanRepository: InMemoryPermohonanRepository
    ): InMemoryDosenRepository = InMemoryDosenRepository(userRepository, permohonanRepository)

    /**
     * Menyediakan [InMemoryAuthRepository] sebagai singleton.
     *
     * Bergantung pada [InMemoryUserRepository] untuk pencarian profil berdasarkan
     * email dan validasi field `aktif` (Property 55, Requirements 20.6, 21.6).
     */
    @Provides
    @Singleton
    fun provideInMemoryAuthRepository(
        userRepository: InMemoryUserRepository,
        permohonanRepository: InMemoryPermohonanRepository // Added for seeding
    ): InMemoryAuthRepository {
        val authRepo = InMemoryAuthRepository(userRepository)
        // Panggil seeding di sini agar data otomatis terisi saat app jalan di flavor fake
        SeedData.seedInMemoryRepositories(userRepository, permohonanRepository, authRepo)
        return authRepo
    }

    // -------------------------------------------------------------------------
    // Interface bindings — domain interfaces → InMemory implementations
    // -------------------------------------------------------------------------

    /**
     * Mengikat [AuthRepository] ke [InMemoryAuthRepository].
     * Requirements: 1, 2, 3, 4
     */
    @Provides
    @Singleton
    fun provideAuthRepository(impl: InMemoryAuthRepository): AuthRepository = impl

    /**
     * Mengikat [UserRepository] ke [InMemoryUserRepository].
     * Requirements: 16, 17, 18, 19, 20, 21, 22
     */
    @Provides
    @Singleton
    fun provideUserRepository(impl: InMemoryUserRepository): UserRepository = impl

    /**
     * Mengikat [PermohonanRepository] ke [InMemoryPermohonanRepository].
     * Requirements: 6, 8, 9, 10, 11
     */
    @Provides
    @Singleton
    fun providePermohonanRepository(impl: InMemoryPermohonanRepository): PermohonanRepository =
        impl

    /**
     * Mengikat [BerkasRepository] ke [InMemoryBerkasRepository].
     * Requirements: 7, 23
     */
    @Provides
    @Singleton
    fun provideBerkasRepository(impl: InMemoryBerkasRepository): BerkasRepository = impl

    /**
     * Mengikat [StorageRepository] ke [InMemoryStorageRepository].
     * Requirements: 7, 23
     */
    @Provides
    @Singleton
    fun provideStorageRepository(impl: InMemoryStorageRepository): StorageRepository = impl

    /**
     * Mengikat [NotifikasiRepository] ke [InMemoryNotifikasiRepository].
     * Requirements: 12
     */
    @Provides
    @Singleton
    fun provideNotifikasiRepository(impl: InMemoryNotifikasiRepository): NotifikasiRepository =
        impl

    /**
     * Mengikat [DosenRepository] ke [InMemoryDosenRepository].
     * Requirements: 11, 17
     */
    @Provides
    @Singleton
    fun provideDosenRepository(impl: InMemoryDosenRepository): DosenRepository = impl
}
