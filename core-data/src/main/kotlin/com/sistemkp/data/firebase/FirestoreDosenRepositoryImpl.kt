package com.sistemkp.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.sistemkp.data.firebase.dto.UserDto
import com.sistemkp.data.firebase.dto.toDomain
import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.repository.DosenRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementasi [DosenRepository] menggunakan Firebase Cloud Firestore.
 *
 * Koleksi: `users` (dokumen dengan `role IN ["DOSEN", "KOORDINATOR"]`)
 *
 * Requirements: 11.3, 21.5, 21.6
 */
class FirestoreDosenRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : DosenRepository {

    companion object {
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_PERMOHONAN = "permohonan_kp"
        private const val FIELD_ROLE = "role"
        private const val FIELD_AKTIF = "aktif"
        private const val FIELD_STATUS = "status"
        private const val FIELD_DOSBING_UTAMA_ID = "dosbingUtamaId"
        private const val FIELD_DOSBING_PENDAMPING_ID = "dosbingPendampingId"
        private const val STATUS_DIPLOTTING = "DIPLOTTING"
        private val ROLE_DOSEN_LIST = listOf("DOSEN", "KOORDINATOR")
    }

    /**
     * Mengamati daftar Dosen aktif secara real-time.
     *
     * Query: `users` where `role IN ["DOSEN", "KOORDINATOR"]`.
     * Filter `aktif == true` diterapkan client-side setelah snapshot diterima
     * untuk menghindari kebutuhan composite index Firestore pada field
     * `role` (array) + `aktif` (boolean).
     *
     * Requirements: 11.3, 21.6
     */
    override fun observeDosenAktif(): Flow<List<Dosen>> =
        callbackFlow {
            val listenerRegistration = firestore
                .collection(COLLECTION_USERS)
                .whereIn(FIELD_ROLE, ROLE_DOSEN_LIST)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    val dosenList = snapshot?.documents
                        ?.mapNotNull { doc ->
                            doc.toObject(UserDto::class.java)?.toDomain() as? Dosen
                        }
                        ?.filter { it.aktif }   // filter aktif client-side (R21.6)
                        ?: emptyList()
                    trySend(dosenList)
                }
            awaitClose { listenerRegistration.remove() }
        }

    /**
     * Memeriksa apakah Dosen sedang aktif membimbing KP.
     *
     * "Sedang membimbing" didefinisikan sebagai keberadaan permohonan KP
     * dengan `status == "DIPLOTTING"` di mana Dosen tersebut terdaftar sebagai
     * `dosbingUtamaId` atau `dosbingPendampingId`.
     *
     * Karena Firestore tidak mendukung OR query lintas field yang berbeda,
     * dua query terpisah dijalankan dan hasilnya digabungkan:
     * 1. `permohonan_kp` where `status == "DIPLOTTING"` AND `dosbingUtamaId == dosenId`
     * 2. `permohonan_kp` where `status == "DIPLOTTING"` AND `dosbingPendampingId == dosenId`
     *
     * Requirements: 21.4, 21.5
     */
    override suspend fun isDosenSedangMembimbing(dosenId: String): Result<Boolean> {
        return try {
            // Query 1: Dosen sebagai Dosbing Utama
            val queryUtama = firestore
                .collection(COLLECTION_PERMOHONAN)
                .whereEqualTo(FIELD_STATUS, STATUS_DIPLOTTING)
                .whereEqualTo(FIELD_DOSBING_UTAMA_ID, dosenId)
                .get()
                .await()

            if (!queryUtama.isEmpty) {
                return Result.Success(true)
            }

            // Query 2: Dosen sebagai Dosbing Pendamping
            val queryPendamping = firestore
                .collection(COLLECTION_PERMOHONAN)
                .whereEqualTo(FIELD_STATUS, STATUS_DIPLOTTING)
                .whereEqualTo(FIELD_DOSBING_PENDAMPING_ID, dosenId)
                .get()
                .await()

            Result.Success(!queryPendamping.isEmpty)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }
}
