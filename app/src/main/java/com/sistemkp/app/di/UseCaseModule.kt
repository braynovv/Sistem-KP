package com.sistemkp.app.di

import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.repository.DosenRepository
import com.sistemkp.domain.repository.NotifikasiRepository
import com.sistemkp.domain.repository.PermohonanRepository
import com.sistemkp.domain.repository.StorageRepository
import com.sistemkp.domain.repository.UserRepository
import com.sistemkp.domain.usecase.akun.DeactivateDosenUseCase
import com.sistemkp.domain.usecase.akun.DeactivateMahasiswaUseCase
import com.sistemkp.domain.usecase.akun.EditDosenUseCase
import com.sistemkp.domain.usecase.akun.EditMahasiswaUseCase
import com.sistemkp.domain.usecase.akun.ResetPasswordUseCase
import com.sistemkp.domain.usecase.akun.TambahDosenUseCase
import com.sistemkp.domain.usecase.akun.TambahMahasiswaUseCase
import com.sistemkp.domain.usecase.auth.ChangePasswordUseCase
import com.sistemkp.domain.usecase.auth.LoginUseCase
import com.sistemkp.domain.usecase.auth.LogoutUseCase
import com.sistemkp.domain.usecase.auth.RequestResetPasswordUseCase
import com.sistemkp.domain.usecase.berkas.DeleteBerkasUseCase
import com.sistemkp.domain.usecase.berkas.ReplaceBerkasUseCase
import com.sistemkp.domain.usecase.berkas.UploadBerkasUseCase
import com.sistemkp.domain.usecase.notifikasi.MarkNotifikasiAsReadUseCase
import com.sistemkp.domain.usecase.notifikasi.ObserveNotifikasiUseCase
import com.sistemkp.domain.usecase.notifikasi.ObserveUnreadCountUseCase
import com.sistemkp.domain.usecase.notifikasi.SendNotifikasiUseCase
import com.sistemkp.domain.usecase.permohonan.SubmitPendaftaranKPUseCase
import com.sistemkp.domain.usecase.plotting.SavePlottingUseCase
import com.sistemkp.domain.usecase.profil.UploadFotoProfilUseCase
import com.sistemkp.domain.usecase.verifikasi.OpenVerifikasiUseCase
import com.sistemkp.domain.usecase.verifikasi.RequestRevisiBerkasUseCase
import com.sistemkp.domain.usecase.verifikasi.TolakBerkasUseCase
import com.sistemkp.domain.usecase.verifikasi.VerifikasiBerkasUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module yang menyediakan seluruh Use Case domain sebagai singleton.
 *
 * Use Case adalah plain Kotlin class (tanpa @Inject) karena berada di
 * `core-domain` yang tidak bergantung pada Hilt. Module ini menjembatani
 * kebutuhan injeksi Hilt di layer Presentation dengan Use Case di layer Domain.
 *
 * Requirements: semua use case yang digunakan oleh ViewModel
 */
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    // -------------------------------------------------------------------------
    // Auth Use Cases
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideLoginUseCase(
        authRepository: AuthRepository,
        userRepository: UserRepository,
    ): LoginUseCase = LoginUseCase(authRepository, userRepository)

    @Provides
    @Singleton
    fun provideLogoutUseCase(
        authRepository: AuthRepository,
    ): LogoutUseCase = LogoutUseCase(authRepository)

    @Provides
    @Singleton
    fun provideChangePasswordUseCase(
        authRepository: AuthRepository,
    ): ChangePasswordUseCase = ChangePasswordUseCase(authRepository)

    @Provides
    @Singleton
    fun provideRequestResetPasswordUseCase(
        authRepository: AuthRepository,
    ): RequestResetPasswordUseCase = RequestResetPasswordUseCase(authRepository)

    // -------------------------------------------------------------------------
    // Akun Use Cases
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideTambahMahasiswaUseCase(
        authRepository: AuthRepository,
        userRepository: UserRepository,
    ): TambahMahasiswaUseCase = TambahMahasiswaUseCase(authRepository, userRepository)

    @Provides
    @Singleton
    fun provideTambahDosenUseCase(
        authRepository: AuthRepository,
        userRepository: UserRepository,
    ): TambahDosenUseCase = TambahDosenUseCase(authRepository, userRepository)

    @Provides
    @Singleton
    fun provideEditMahasiswaUseCase(
        userRepository: UserRepository,
    ): EditMahasiswaUseCase = EditMahasiswaUseCase(userRepository)

    @Provides
    @Singleton
    fun provideEditDosenUseCase(
        userRepository: UserRepository,
    ): EditDosenUseCase = EditDosenUseCase(userRepository)

    @Provides
    @Singleton
    fun provideDeactivateMahasiswaUseCase(
        userRepository: UserRepository,
    ): DeactivateMahasiswaUseCase = DeactivateMahasiswaUseCase(userRepository)

    @Provides
    @Singleton
    fun provideDeactivateDosenUseCase(
        userRepository: UserRepository,
        dosenRepository: DosenRepository,
    ): DeactivateDosenUseCase = DeactivateDosenUseCase(userRepository, dosenRepository)

    @Provides
    @Singleton
    fun provideResetPasswordUseCase(
        authRepository: AuthRepository,
    ): ResetPasswordUseCase = ResetPasswordUseCase(authRepository)

    // -------------------------------------------------------------------------
    // Berkas Use Cases
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideUploadBerkasUseCase(
        storageRepository: StorageRepository,
        berkasRepository: BerkasRepository,
    ): UploadBerkasUseCase = UploadBerkasUseCase(storageRepository, berkasRepository)

    @Provides
    @Singleton
    fun provideDeleteBerkasUseCase(
        storageRepository: StorageRepository,
        berkasRepository: BerkasRepository,
    ): DeleteBerkasUseCase = DeleteBerkasUseCase(storageRepository, berkasRepository)

    @Provides
    @Singleton
    fun provideReplaceBerkasUseCase(
        storageRepository: StorageRepository,
        berkasRepository: BerkasRepository,
    ): ReplaceBerkasUseCase = ReplaceBerkasUseCase(storageRepository, berkasRepository)

    // -------------------------------------------------------------------------
    // Permohonan Use Cases
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideSubmitPendaftaranKPUseCase(
        permohonanRepository: PermohonanRepository,
    ): SubmitPendaftaranKPUseCase = SubmitPendaftaranKPUseCase(permohonanRepository)

    // -------------------------------------------------------------------------
    // Verifikasi Use Cases
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideOpenVerifikasiUseCase(
        permohonanRepository: PermohonanRepository,
    ): OpenVerifikasiUseCase = OpenVerifikasiUseCase(permohonanRepository)

    @Provides
    @Singleton
    fun provideVerifikasiBerkasUseCase(
        berkasRepository: BerkasRepository,
        permohonanRepository: PermohonanRepository,
    ): VerifikasiBerkasUseCase = VerifikasiBerkasUseCase(berkasRepository, permohonanRepository)

    @Provides
    @Singleton
    fun provideRequestRevisiBerkasUseCase(
        berkasRepository: BerkasRepository,
        permohonanRepository: PermohonanRepository,
    ): RequestRevisiBerkasUseCase = RequestRevisiBerkasUseCase(berkasRepository, permohonanRepository)

    @Provides
    @Singleton
    fun provideTolakBerkasUseCase(
        berkasRepository: BerkasRepository,
        permohonanRepository: PermohonanRepository,
    ): TolakBerkasUseCase = TolakBerkasUseCase(berkasRepository, permohonanRepository)

    // -------------------------------------------------------------------------
    // Plotting Use Cases
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideSavePlottingUseCase(
        permohonanRepository: PermohonanRepository,
    ): SavePlottingUseCase = SavePlottingUseCase(permohonanRepository)

    // -------------------------------------------------------------------------
    // Notifikasi Use Cases
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideSendNotifikasiUseCase(
        notifikasiRepository: NotifikasiRepository,
    ): SendNotifikasiUseCase = SendNotifikasiUseCase(notifikasiRepository)

    @Provides
    @Singleton
    fun provideObserveNotifikasiUseCase(
        notifikasiRepository: NotifikasiRepository,
    ): ObserveNotifikasiUseCase = ObserveNotifikasiUseCase(notifikasiRepository)

    @Provides
    @Singleton
    fun provideObserveUnreadCountUseCase(
        notifikasiRepository: NotifikasiRepository,
    ): ObserveUnreadCountUseCase = ObserveUnreadCountUseCase(notifikasiRepository)

    @Provides
    @Singleton
    fun provideMarkNotifikasiAsReadUseCase(
        notifikasiRepository: NotifikasiRepository,
    ): MarkNotifikasiAsReadUseCase = MarkNotifikasiAsReadUseCase(notifikasiRepository)

    // -------------------------------------------------------------------------
    // Profil Use Cases
    // -------------------------------------------------------------------------

    @Provides
    @Singleton
    fun provideUploadFotoProfilUseCase(
        storageRepository: StorageRepository,
        userRepository: UserRepository,
    ): UploadFotoProfilUseCase = UploadFotoProfilUseCase(storageRepository, userRepository)
}
