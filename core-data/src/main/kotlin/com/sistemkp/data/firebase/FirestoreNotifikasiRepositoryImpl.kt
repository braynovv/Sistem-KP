package com.sistemkp.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.sistemkp.data.firebase.dto.NotifikasiDto
import com.sistemkp.data.firebase.dto.toDomain
import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Notifikasi
import com.sistemkp.domain.repository.NotifikasiRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementasi [NotifikasiRepository] menggunakan Firebase Cloud Firestore.
 *
 * Koleksi: `notifikasi/{notifikasiId}`
 *
 * Pada Phase 7, Cloud Function adalah penulis tunggal dokumen notifikasi baru.
 * Client SDK hanya membaca dan menandai notifikasi sebagai dibaca.
 * Method [send] melempar [UnsupportedOperationException] karena operasi ini
 * tidak diizinkan dari client pada Phase 7.
 *
 * Requirements: 12.1, 12.2, 12.3, 12.4, 12.6, 24.1
 */
class FirestoreNotifikasiRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : NotifikasiRepository {

    companion object {
        private const val COLLECTION_NOTIFIKASI = "notifikasi"
        private const val FIELD_PENERIMA_USER_ID = "penerimaUserId"
        private const val FIELD_IS_READ = "isRead"
        private const val FIELD_CREATED_AT = "createdAt"
    }

    /**
     * Mengamati daftar notifikasi milik pengguna secara real-time.
     *
     * Query: `notifikasi` where `penerimaUserId == userId`, diurutkan
     * berdasarkan `createdAt` secara menurun (terbaru di atas).
     *
     * Requirements: 12.2, 12.3
     */
    override fun observeNotifikasiByUser(userId: String): Flow<List<Notifikasi>> =
        callbackFlow {
            val listenerRegistration = firestore
                .collection(COLLECTION_NOTIFIKASI)
                .whereEqualTo(FIELD_PENERIMA_USER_ID, userId)
                .orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    val notifikasiList = snapshot?.documents
                        ?.mapNotNull { doc ->
                            doc.toObject(NotifikasiDto::class.java)?.toDomain()
                        }
                        ?: emptyList()
                    trySend(notifikasiList)
                }
            awaitClose { listenerRegistration.remove() }
        }

    /**
     * Mengamati jumlah notifikasi yang belum dibaca milik pengguna secara real-time.
     *
     * Menghitung dokumen di koleksi `notifikasi` where `penerimaUserId == userId`
     * AND `isRead == false`. Penghitungan dilakukan client-side dari snapshot
     * untuk menghindari kebutuhan Firestore count query (yang memerlukan SDK
     * versi tertentu).
     *
     * Requirements: 5.5, 12.3
     */
    override fun observeUnreadCount(userId: String): Flow<Int> =
        callbackFlow {
            val listenerRegistration = firestore
                .collection(COLLECTION_NOTIFIKASI)
                .whereEqualTo(FIELD_PENERIMA_USER_ID, userId)
                .whereEqualTo(FIELD_IS_READ, false)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    trySend(snapshot?.size() ?: 0)
                }
            awaitClose { listenerRegistration.remove() }
        }

    /**
     * Menandai notifikasi sebagai sudah dibaca.
     *
     * Hanya diizinkan jika `penerimaUserId` pada dokumen cocok dengan
     * `auth.currentUser?.uid`. Penolakan oleh Firestore Security Rules
     * dipetakan ke [AppError.Permission].
     *
     * Requirements: 12.4
     */
    override suspend fun markAsRead(notifikasiId: String): Result<Unit> {
        return try {
            val currentUid = auth.currentUser?.uid
                ?: return Result.Error(AppError.Auth.Unauthenticated())

            // Ambil dokumen untuk memvalidasi kepemilikan sebelum update
            val docRef = firestore
                .collection(COLLECTION_NOTIFIKASI)
                .document(notifikasiId)

            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                return Result.Error(AppError.NotFound("Notifikasi tidak ditemukan: $notifikasiId"))
            }

            val penerimaUserId = snapshot.getString(FIELD_PENERIMA_USER_ID)
            if (penerimaUserId != currentUid) {
                return Result.Error(AppError.Permission())
            }

            docRef.update(FIELD_IS_READ, true).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Operasi ini tidak didukung dari client pada Phase 7.
     *
     * Cloud Function adalah penulis tunggal dokumen notifikasi baru.
     * Method ini hanya tersedia pada `InMemoryNotifikasiRepository` untuk
     * keperluan simulasi pada Phase 4-5.
     *
     * Requirements: 12.1, 12.2
     */
    @Suppress("DEPRECATION")
    @Deprecated(
        message = "Only for InMemory fake. Phase 7 uses Cloud Functions as sole writer.",
        level = DeprecationLevel.WARNING
    )
    override suspend fun send(notifikasi: Notifikasi): Result<Unit> {
        throw UnsupportedOperationException("Phase 7: Cloud Functions is the sole writer")
    }
}
