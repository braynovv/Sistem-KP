package com.sistemkp.domain.usecase.notifikasi

import com.sistemkp.domain.repository.NotifikasiRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case untuk mengamati jumlah notifikasi yang belum dibaca secara real-time.
 *
 * Digunakan untuk menampilkan badge pada ikon Notifikasi di Dashboard (R5.5).
 * Mendelegasikan ke [NotifikasiRepository.observeUnreadCount] yang mengembalikan
 * [Flow] berisi jumlah notifikasi dengan `isRead == false` milik pengguna.
 *
 * Validates: Requirements 5.5, 12.3
 */
class ObserveUnreadCountUseCase(
    private val notifikasiRepository: NotifikasiRepository
) {

    /**
     * Mengamati jumlah notifikasi yang belum dibaca milik pengguna secara real-time.
     *
     * @param userId ID pengguna yang jumlah notifikasi belum dibacanya ingin diamati.
     * @return [Flow] yang meng-emit jumlah notifikasi belum dibaca setiap kali
     *         ada perubahan.
     */
    operator fun invoke(userId: String): Flow<Int> =
        notifikasiRepository.observeUnreadCount(userId)
}
