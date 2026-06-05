package com.sistemkp.domain.usecase.notifikasi

import com.sistemkp.domain.model.Notifikasi
import com.sistemkp.domain.repository.NotifikasiRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case untuk mengamati daftar notifikasi milik pengguna secara real-time.
 *
 * Mendelegasikan ke [NotifikasiRepository.observeNotifikasiByUser] yang
 * mengembalikan [Flow] berisi daftar notifikasi diurutkan berdasarkan
 * timestamp secara menurun (R12.3).
 *
 * Validates: Requirements 12.2, 12.3
 */
class ObserveNotifikasiUseCase(
    private val notifikasiRepository: NotifikasiRepository
) {

    /**
     * Mengamati daftar notifikasi milik pengguna secara real-time.
     *
     * @param userId ID pengguna yang notifikasinya ingin diamati.
     * @return [Flow] yang meng-emit daftar [Notifikasi] setiap kali ada
     *         perubahan, diurutkan berdasarkan timestamp secara menurun.
     */
    operator fun invoke(userId: String): Flow<List<Notifikasi>> =
        notifikasiRepository.observeNotifikasiByUser(userId)
}
