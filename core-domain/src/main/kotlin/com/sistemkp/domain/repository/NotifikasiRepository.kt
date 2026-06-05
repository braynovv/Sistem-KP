package com.sistemkp.domain.repository

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Notifikasi
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface untuk operasi notifikasi pengguna.
 *
 * Pada Phase 7 (Firebase), Cloud Function adalah penulis tunggal dokumen
 * notifikasi baru di Firestore. Client SDK hanya membaca dan menandai
 * notifikasi sebagai dibaca. Method [send] hanya dipakai oleh implementasi
 * InMemory pada Phase 4-5.
 *
 * Requirements: 12
 */
interface NotifikasiRepository {

    /**
     * Mengamati daftar notifikasi milik pengguna secara real-time.
     * Diurutkan berdasarkan timestamp secara menurun.
     *
     * Requirements: 12.2, 12.3
     */
    fun observeNotifikasiByUser(userId: String): Flow<List<Notifikasi>>

    /**
     * Mengamati jumlah notifikasi yang belum dibaca milik pengguna secara real-time.
     * Digunakan untuk badge pada ikon Notifikasi di Dashboard.
     *
     * Requirements: 5.5, 12.3
     */
    fun observeUnreadCount(userId: String): Flow<Int>

    /**
     * Menandai notifikasi sebagai sudah dibaca.
     *
     * Satu-satunya operasi tulis client-side yang diizinkan pada Phase 7.
     * Hanya boleh mengubah field `dibaca` pada notifikasi milik user yang
     * sedang sign-in (`penerimaUserId == currentUser.uid`). Penolakan oleh
     * Firestore Security Rules dipetakan ke [com.sistemkp.domain.AppError.Permission].
     *
     * Requirements: 12.4
     */
    suspend fun markAsRead(notifikasiId: String): Result<Unit>

    /**
     * Mengirim notifikasi baru.
     *
     * **HANYA dipakai oleh `InMemoryNotifikasiRepository` pada Phase 4-5**
     * untuk mensimulasikan penerimaan notifikasi sebelum integrasi Cloud Function.
     * Pada Phase 7 (Firebase impl), method ini TIDAK ditulis ke Firestore dari
     * client — Cloud Function adalah penulis tunggal dokumen notifikasi baru.
     *
     * Requirements: 12.1, 12.2
     */
    @Deprecated(
        message = "Only for InMemory fake. Phase 7 uses Cloud Functions as sole writer.",
        level = DeprecationLevel.WARNING
    )
    suspend fun send(notifikasi: Notifikasi): Result<Unit>
}
