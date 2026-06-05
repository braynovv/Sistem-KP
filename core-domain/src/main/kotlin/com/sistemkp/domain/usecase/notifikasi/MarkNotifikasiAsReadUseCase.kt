package com.sistemkp.domain.usecase.notifikasi

import com.sistemkp.domain.Result
import com.sistemkp.domain.repository.NotifikasiRepository

/**
 * Use case untuk menandai notifikasi sebagai sudah dibaca.
 *
 * Dipanggil saat pengguna menekan sebuah notifikasi di [NotifikasiScreen]
 * (R12.4). Mendelegasikan ke [NotifikasiRepository.markAsRead] yang
 * memodifikasi field `dibaca` pada notifikasi milik pengguna yang sedang
 * sign-in.
 *
 * Pada Phase 7 (Firebase), operasi ini adalah satu-satunya operasi tulis
 * client-side yang diizinkan pada koleksi `notifikasi/`. Penolakan oleh
 * Firestore Security Rules dipetakan ke [com.sistemkp.domain.AppError.Permission].
 *
 * Validates: Requirements 12.4
 */
class MarkNotifikasiAsReadUseCase(
    private val notifikasiRepository: NotifikasiRepository
) {

    /**
     * Menandai notifikasi sebagai sudah dibaca.
     *
     * @param notifikasiId ID notifikasi yang akan ditandai sudah dibaca.
     * @return [Result.Success] jika berhasil, atau [Result.Error] jika
     *         terjadi kegagalan (mis. notifikasi tidak ditemukan atau
     *         akses ditolak oleh Security Rules).
     */
    suspend operator fun invoke(notifikasiId: String): Result<Unit> =
        notifikasiRepository.markAsRead(notifikasiId)
}
