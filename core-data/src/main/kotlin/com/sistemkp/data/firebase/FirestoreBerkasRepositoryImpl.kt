package com.sistemkp.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.sistemkp.data.firebase.dto.BerkasDto
import com.sistemkp.data.firebase.dto.toDomain
import com.sistemkp.data.firebase.dto.toDto
import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.StatusVerifikasi
import com.sistemkp.domain.repository.BerkasRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementasi [BerkasRepository] menggunakan Firebase Cloud Firestore.
 *
 * Berkas metadata disimpan di sub-koleksi:
 *   `permohonan_kp/{permohonanId}/berkas/{berkasId}`
 *
 * Operasi yang memerlukan pencarian berdasarkan `berkasId` saja (tanpa
 * `permohonanId`) menggunakan `collectionGroup("berkas")` dengan filter
 * `whereEqualTo("id", berkasId)`.
 *
 * Requirements: 7.1, 23.3
 */
class FirestoreBerkasRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : BerkasRepository {

    companion object {
        private const val COLLECTION_PERMOHONAN = "permohonan_kp"
        private const val SUBCOLLECTION_BERKAS = "berkas"
        private const val FIELD_ID = "id"
        private const val FIELD_STATUS_VERIFIKASI = "statusVerifikasi"
        private const val FIELD_CATATAN_REVISI = "catatanRevisi"
        private const val FIELD_VERIFIED_BY = "verifiedBy"
        private const val FIELD_VERIFIED_AT = "verifiedAt"
    }

    /**
     * Menyimpan metadata berkas ke sub-koleksi Firestore.
     *
     * Path: `permohonan_kp/{metadata.permohonanId}/berkas/{metadata.id}`
     *
     * Requirements: 7.1
     */
    override suspend fun saveBerkasMetadata(metadata: BerkasMetadata): Result<Unit> {
        return try {
            val dto = metadata.toDto()
            firestore
                .collection(COLLECTION_PERMOHONAN)
                .document(metadata.permohonanId)
                .collection(SUBCOLLECTION_BERKAS)
                .document(metadata.id)
                .set(dto)
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Memperbarui status verifikasi berkas beserta catatan revisi dan ID verifikator.
     *
     * Menggunakan `collectionGroup("berkas")` untuk menemukan dokumen berdasarkan
     * `berkasId` tanpa memerlukan `permohonanId`.
     *
     * Requirements: 10.2, 10.4, 10.5
     */
    override suspend fun updateBerkasStatus(
        berkasId: String,
        status: StatusVerifikasi,
        catatanRevisi: String?,
        verifiedBy: String?
    ): Result<Unit> {
        return try {
            val snapshot = firestore
                .collectionGroup(SUBCOLLECTION_BERKAS)
                .whereEqualTo(FIELD_ID, berkasId)
                .get()
                .await()

            val doc = snapshot.documents.firstOrNull()
                ?: return Result.Error(AppError.NotFound("Berkas tidak ditemukan: $berkasId"))

            val updates = mutableMapOf<String, Any?>(
                FIELD_STATUS_VERIFIKASI to status.name,
                FIELD_CATATAN_REVISI to catatanRevisi,
                FIELD_VERIFIED_BY to verifiedBy,
                FIELD_VERIFIED_AT to System.currentTimeMillis(),
            )

            doc.reference.update(updates).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Menghapus metadata berkas dari Firestore.
     *
     * Menggunakan `collectionGroup("berkas")` untuk menemukan dokumen berdasarkan
     * `berkasId`. Dipanggil setelah berkas fisik berhasil dihapus dari Firebase
     * Storage (early-abort strategy, Requirements 23.4, 23.5).
     *
     * Requirements: 23.3
     */
    override suspend fun deleteBerkasMetadata(berkasId: String): Result<Unit> {
        return try {
            val snapshot = firestore
                .collectionGroup(SUBCOLLECTION_BERKAS)
                .whereEqualTo(FIELD_ID, berkasId)
                .get()
                .await()

            val doc = snapshot.documents.firstOrNull()
                ?: return Result.Error(AppError.NotFound("Berkas tidak ditemukan: $berkasId"))

            doc.reference.delete().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Mengamati daftar berkas lampiran pada sebuah permohonan secara real-time.
     *
     * Menggunakan Firestore snapshot listener pada sub-koleksi
     * `permohonan_kp/{permohonanId}/berkas`.
     *
     * Requirements: 8.2, 10.1
     */
    override fun observeBerkasByPermohonan(permohonanId: String): Flow<List<BerkasMetadata>> =
        callbackFlow {
            val listenerRegistration = firestore
                .collection(COLLECTION_PERMOHONAN)
                .document(permohonanId)
                .collection(SUBCOLLECTION_BERKAS)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    val berkasList = snapshot?.documents
                        ?.mapNotNull { doc ->
                            doc.toObject(BerkasDto::class.java)?.toDomain()
                        }
                        ?: emptyList()
                    trySend(berkasList)
                }
            awaitClose { listenerRegistration.remove() }
        }

    /**
     * Mengambil metadata berkas berdasarkan ID menggunakan collectionGroup query.
     *
     * Requirements: 7.1, 23.1
     */
    override suspend fun getBerkasById(berkasId: String): Result<BerkasMetadata> {
        return try {
            val snapshot = firestore
                .collectionGroup(SUBCOLLECTION_BERKAS)
                .whereEqualTo(FIELD_ID, berkasId)
                .get()
                .await()

            val dto = snapshot.documents
                .firstOrNull()
                ?.toObject(BerkasDto::class.java)
                ?: return Result.Error(AppError.NotFound("Berkas tidak ditemukan: $berkasId"))

            Result.Success(dto.toDomain())
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }
}
