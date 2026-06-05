package com.sistemkp.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.sistemkp.data.firebase.dto.BerkasDto
import com.sistemkp.data.firebase.dto.PermohonanDto
import com.sistemkp.data.firebase.dto.toDomain
import com.sistemkp.data.firebase.dto.toDto
import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.BerkasLampiran
import com.sistemkp.domain.model.KategoriBerkas
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.model.PlottingDosbing
import com.sistemkp.domain.model.StatusPermohonan
import com.sistemkp.domain.repository.PermohonanRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementasi [PermohonanRepository] menggunakan Firebase Cloud Firestore.
 *
 * Koleksi utama: `permohonan_kp/{id}`
 * Sub-koleksi berkas: `permohonan_kp/{id}/berkas/{berkasId}`
 *
 * Real-time listeners dipetakan ke [callbackFlow] dengan [awaitClose] untuk
 * membersihkan listener saat Flow di-cancel (R24.1, R24.2).
 *
 * Paginasi Antrean Verifikasi dibatasi 20 dokumen per query (R9.1, R9.5).
 *
 * Requirements: 6.2, 8.1, 8.2, 9.1, 9.5, 10.6, 10.7, 11.1, 13.1, 14.1, 15.1,
 *               24.1, 24.2, 26.3, 28.2
 */
class FirestorePermohonanRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : PermohonanRepository {

    companion object {
        private const val COLLECTION = "permohonan_kp"
        private const val SUBCOLLECTION_BERKAS = "berkas"
        private const val PAGE_SIZE = 20L

        // Field names
        private const val FIELD_MAHASISWA_ID = "mahasiswaId"
        private const val FIELD_STATUS = "status"
        private const val FIELD_UPDATED_AT = "updatedAt"
        private const val FIELD_TENDIK_VERIFIKATOR_ID = "tendikVerifikatorId"
        private const val FIELD_DOSBING_UTAMA_ID = "dosbingUtamaId"
        private const val FIELD_DOSBING_PENDAMPING_ID = "dosbingPendampingId"
        private const val FIELD_PLOTTED_AT = "plottedAt"
        private const val FIELD_KOORDINATOR_PLOTTING_ID = "koordinatorPlottingId"
        private const val FIELD_CREATED_AT = "createdAt"
    }

    // -------------------------------------------------------------------------
    // createPermohonan — R6.2
    // -------------------------------------------------------------------------

    /**
     * Membuat record Permohonan KP baru di Firestore.
     *
     * Jika [permohonan.id] kosong, Firestore auto-generate ID baru.
     * Mengembalikan ID dokumen yang digunakan.
     *
     * Requirements: 6.2
     */
    override suspend fun createPermohonan(permohonan: PermohonanKP): Result<String> {
        return try {
            val docRef = if (permohonan.id.isBlank()) {
                firestore.collection(COLLECTION).document()
            } else {
                firestore.collection(COLLECTION).document(permohonan.id)
            }

            val dto = permohonan.toDto().copy(id = docRef.id)
            docRef.set(dto).await()

            Result.Success(docRef.id)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // getPermohonanById — R8.1
    // -------------------------------------------------------------------------

    /**
     * Mengambil satu Permohonan KP berdasarkan [id] beserta sub-koleksi berkas.
     *
     * Requirements: 8.1
     */
    override suspend fun getPermohonanById(id: String): Result<PermohonanKP> {
        return try {
            val snapshot = firestore.collection(COLLECTION).document(id).get().await()
            val dto = snapshot.toObject(PermohonanDto::class.java)
                ?: return Result.Error(AppError.NotFound("Permohonan tidak ditemukan: $id"))

            val berkas = fetchBerkas(id)
            val domain = dto.toDomain().copy(berkas = berkas)

            Result.Success(domain)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // observePermohonanByMahasiswa — R8.2, R13.1
    // -------------------------------------------------------------------------

    /**
     * Mengamati seluruh Permohonan KP milik [mahasiswaId] secara real-time.
     *
     * Digunakan untuk Riwayat Permohonan Mahasiswa (R13.1) dan pelacakan
     * status real-time (R8.2).
     *
     * Requirements: 8.2, 13.1
     */
    override fun observePermohonanByMahasiswa(mahasiswaId: String): Flow<List<PermohonanKP>> =
        callbackFlow {
            val listener = firestore.collection(COLLECTION)
                .whereEqualTo(FIELD_MAHASISWA_ID, mahasiswaId)
                .orderBy(FIELD_CREATED_AT, com.google.firebase.firestore.Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents?.mapNotNull { doc ->
                        doc.toObject(PermohonanDto::class.java)?.toDomain()
                    } ?: emptyList()
                    trySend(list)
                }
            awaitClose { listener.remove() }
        }

    // -------------------------------------------------------------------------
    // observeAllPermohonan — R9.1, R9.5 (Antrean Verifikasi Tendik)
    // -------------------------------------------------------------------------

    /**
     * Mengamati Antrean Verifikasi secara real-time.
     *
     * Mengembalikan permohonan berstatus DIAJUKAN atau SEDANG_DIVERIFIKASI,
     * diurutkan berdasarkan timestamp pengajuan secara menaik, dibatasi 20
     * dokumen (paginasi awal).
     *
     * Requirements: 9.1, 9.5
     */
    override fun observeAllPermohonan(): Flow<List<PermohonanKP>> = callbackFlow {
        val listener = firestore.collection(COLLECTION)
            .whereIn(
                FIELD_STATUS,
                listOf(
                    StatusPermohonan.DIAJUKAN.name,
                    StatusPermohonan.SEDANG_DIVERIFIKASI.name
                )
            )
            .orderBy(FIELD_CREATED_AT, com.google.firebase.firestore.Query.Direction.ASCENDING)
            .limit(PAGE_SIZE)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(PermohonanDto::class.java)?.toDomain()
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    // -------------------------------------------------------------------------
    // observePermohonanSah — R11.1 (Daftar Permohonan Sah Koordinator)
    // -------------------------------------------------------------------------

    /**
     * Mengamati Daftar Permohonan Sah yang belum diplotting secara real-time.
     *
     * Filter: status == SAH AND dosbingUtamaId == null.
     *
     * Requirements: 11.1
     */
    override fun observePermohonanSah(): Flow<List<PermohonanKP>> = callbackFlow {
        val listener = firestore.collection(COLLECTION)
            .whereEqualTo(FIELD_STATUS, StatusPermohonan.SAH.name)
            .whereEqualTo(FIELD_DOSBING_UTAMA_ID, null)
            .orderBy(FIELD_UPDATED_AT, com.google.firebase.firestore.Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(PermohonanDto::class.java)?.toDomain()
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    // -------------------------------------------------------------------------
    // updateStatus — R9.4, R10.6, R10.7
    // -------------------------------------------------------------------------

    /**
     * Memperbarui field `status` dan `updatedAt` pada dokumen permohonan.
     *
     * Requirements: 9.4, 10.6, 10.7
     */
    override suspend fun updateStatus(id: String, status: StatusPermohonan): Result<Unit> {
        return try {
            firestore.collection(COLLECTION).document(id)
                .update(
                    FIELD_STATUS, status.name,
                    FIELD_UPDATED_AT, System.currentTimeMillis()
                )
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // updateTendikVerifikator — R9.4
    // -------------------------------------------------------------------------

    /**
     * Menetapkan Tendik verifikator pada permohonan KP.
     *
     * Requirements: 9.4
     */
    override suspend fun updateTendikVerifikator(id: String, tendikId: String): Result<Unit> {
        return try {
            firestore.collection(COLLECTION).document(id)
                .update(
                    FIELD_TENDIK_VERIFIKATOR_ID, tendikId,
                    FIELD_UPDATED_AT, System.currentTimeMillis()
                )
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // savePlotting — R11.4
    // -------------------------------------------------------------------------

    /**
     * Menyimpan keputusan plotting Dosen Pembimbing oleh Koordinator KP.
     *
     * Memperbarui field: dosbingUtamaId, dosbingPendampingId, plottedAt,
     * koordinatorPlottingId, status = DIPLOTTING, updatedAt.
     *
     * Requirements: 11.4
     */
    override suspend fun savePlotting(
        id: String,
        plotting: PlottingDosbing,
        koordinatorId: String
    ): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            firestore.collection(COLLECTION).document(id)
                .update(
                    FIELD_DOSBING_UTAMA_ID, plotting.dosbingUtamaId,
                    FIELD_DOSBING_PENDAMPING_ID, plotting.dosbingPendampingId,
                    FIELD_PLOTTED_AT, plotting.plottedAt.toEpochMilliseconds(),
                    FIELD_KOORDINATOR_PLOTTING_ID, koordinatorId,
                    FIELD_STATUS, StatusPermohonan.DIPLOTTING.name,
                    FIELD_UPDATED_AT, now
                )
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // getActivePermohonan — R6.5
    // -------------------------------------------------------------------------

    /**
     * Mengambil permohonan KP aktif (non-terminal) milik [mahasiswaId].
     *
     * "Aktif" berarti status bukan DITOLAK dan bukan SELESAI.
     *
     * Catatan: Firestore tidak mendukung operator NOT IN secara langsung pada
     * semua versi SDK. Strategi: query semua permohonan milik mahasiswaId,
     * lalu filter client-side untuk mengecualikan status terminal.
     *
     * Requirements: 6.5
     */
    override suspend fun getActivePermohonan(mahasiswaId: String): Result<PermohonanKP?> {
        return try {
            val snapshot = firestore.collection(COLLECTION)
                .whereEqualTo(FIELD_MAHASISWA_ID, mahasiswaId)
                .get()
                .await()

            val terminalStatuses = setOf(
                StatusPermohonan.DITOLAK.name,
                StatusPermohonan.SELESAI.name
            )

            val active = snapshot.documents
                .mapNotNull { doc -> doc.toObject(PermohonanDto::class.java)?.toDomain() }
                .firstOrNull { it.status.name !in terminalStatuses }

            Result.Success(active)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Mengambil seluruh dokumen dari sub-koleksi `berkas` pada permohonan [permohonanId]
     * dan memetakannya ke daftar [BerkasLampiran].
     *
     * Setiap [BerkasDto] dipetakan ke [BerkasLampiran] dengan [BerkasLampiran.metadata]
     * berisi data berkas yang sudah diunggah.
     */
    private suspend fun fetchBerkas(permohonanId: String): List<BerkasLampiran> {
        return try {
            val snapshot = firestore.collection(COLLECTION)
                .document(permohonanId)
                .collection(SUBCOLLECTION_BERKAS)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val dto = doc.toObject(BerkasDto::class.java) ?: return@mapNotNull null
                val metadata = dto.toDomain()
                BerkasLampiran(
                    kategori = KategoriBerkas.valueOf(dto.kategori),
                    metadata = metadata
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
