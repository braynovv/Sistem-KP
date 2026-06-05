package com.sistemkp.data.fake

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Notifikasi
import com.sistemkp.domain.repository.NotifikasiRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Implementasi in-memory [NotifikasiRepository] untuk Phase 4–5 (sebelum integrasi Firebase).
 *
 * Backing store adalah [MutableStateFlow]<List<Notifikasi>> sehingga semua observer
 * bersifat reaktif seperti Firestore listener. Method [send] digunakan untuk
 * mensimulasikan penerimaan notifikasi dari Cloud Function pada fase ini.
 *
 * Requirements: 12.1, 12.2
 */
class InMemoryNotifikasiRepository : NotifikasiRepository {

    /**
     * Backing store utama: daftar seluruh notifikasi di sistem.
     * Semua operasi tulis menggunakan [MutableStateFlow.update] untuk thread-safety.
     */
    private val _notifikasi = MutableStateFlow<List<Notifikasi>>(emptyList())

    // -------------------------------------------------------------------------
    // Observe operations
    // -------------------------------------------------------------------------

    /**
     * Memancarkan daftar notifikasi milik [userId] secara real-time,
     * diurutkan berdasarkan [Notifikasi.createdAt] secara menurun (terbaru di atas).
     *
     * Requirements: 12.2, 12.3
     */
    override fun observeNotifikasiByUser(userId: String): Flow<List<Notifikasi>> =
        _notifikasi.map { list ->
            list
                .filter { it.penerimaUserId == userId }
                .sortedByDescending { it.createdAt }
        }

    /**
     * Memancarkan jumlah notifikasi yang belum dibaca milik [userId] secara real-time.
     * Digunakan untuk badge pada ikon Notifikasi di Dashboard (R5.5).
     *
     * Requirements: 5.5, 12.3
     */
    override fun observeUnreadCount(userId: String): Flow<Int> =
        _notifikasi.map { list ->
            list.count { it.penerimaUserId == userId && !it.isRead }
        }

    // -------------------------------------------------------------------------
    // Write operations
    // -------------------------------------------------------------------------

    /**
     * Menandai notifikasi dengan [notifikasiId] sebagai sudah dibaca.
     *
     * Mengembalikan [AppError.NotFound] jika notifikasi tidak ditemukan.
     *
     * Requirements: 12.4
     */
    override suspend fun markAsRead(notifikasiId: String): Result<Unit> {
        val current = _notifikasi.value.find { it.id == notifikasiId }
            ?: return Result.Error(AppError.NotFound("Notifikasi dengan id '$notifikasiId' tidak ditemukan"))

        _notifikasi.update { list ->
            list.map { notif ->
                if (notif.id == notifikasiId) notif.copy(isRead = true) else notif
            }
        }
        return Result.Success(Unit)
    }

    /**
     * Menambahkan [notifikasi] baru ke backing store.
     *
     * **HANYA dipakai oleh implementasi InMemory pada Phase 4-5** untuk
     * mensimulasikan penerimaan notifikasi sebelum integrasi Cloud Function.
     * Pada Phase 7 (Firebase impl), Cloud Function adalah penulis tunggal
     * dokumen notifikasi baru.
     *
     * Requirements: 12.1, 12.2
     */
    @Suppress("DEPRECATION")
    override suspend fun send(notifikasi: Notifikasi): Result<Unit> {
        _notifikasi.update { current -> current + notifikasi }
        return Result.Success(Unit)
    }
}
