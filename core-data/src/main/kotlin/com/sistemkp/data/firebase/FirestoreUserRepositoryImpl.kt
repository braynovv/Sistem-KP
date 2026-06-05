package com.sistemkp.data.firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.sistemkp.data.firebase.dto.UserDto
import com.sistemkp.data.firebase.dto.toDomain
import com.sistemkp.data.firebase.dto.toDto
import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Admin
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.model.Tendik
import com.sistemkp.domain.model.User
import com.sistemkp.domain.repository.UserRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementasi [UserRepository] menggunakan Firebase Cloud Firestore.
 *
 * Koleksi: `users/{uid}` — setiap dokumen adalah [UserDto] yang di-map ke
 * domain model [User] via `toDomain()`.
 *
 * Pencarian Mahasiswa/Dosen dilakukan client-side karena Firestore tidak
 * mendukung substring search secara native (R16.2, R17.2).
 *
 * Real-time listener untuk `observeAllMahasiswa` dan `observeAllDosen`
 * menggunakan `callbackFlow` + `awaitClose` (R24).
 *
 * Requirements: 16, 17, 18, 19, 20, 21, 22, 25.7, 28.2
 */
class FirestoreUserRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : UserRepository {

    // -------------------------------------------------------------------------
    // Read — single document
    // -------------------------------------------------------------------------

    /**
     * Mengambil profil pengguna berdasarkan UID dari Firestore.
     *
     * Requirements: 1.1, 20.6, 21.6
     */
    override suspend fun getUserById(uid: String): Result<User> {
        return try {
            val snapshot = firestore.collection(COLLECTION_USERS).document(uid).get().await()
            val dto = snapshot.toObject(UserDto::class.java)
                ?: return Result.Error(AppError.NotFound("Profil pengguna tidak ditemukan: $uid"))
            Result.Success(dto.toDomain())
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // Create
    // -------------------------------------------------------------------------

    /**
     * Menulis profil [Mahasiswa] baru ke `users/{mahasiswa.id}` di Firestore.
     *
     * Dipanggil setelah `AuthRepository.createAuthUser` sukses (R18.2).
     * Jika method ini gagal, Use Case pemanggil WAJIB memanggil
     * `AuthRepository.deleteAuthUser` sebagai kompensasi rollback (R18.6).
     *
     * Requirements: 18.2, 18.6
     */
    override suspend fun createMahasiswa(mahasiswa: Mahasiswa): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(mahasiswa.id)
                .set(mahasiswa.toDto())
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Menulis profil [Dosen] baru ke `users/{dosen.id}` di Firestore.
     *
     * Dipanggil setelah `AuthRepository.createAuthUser` sukses (R19.2).
     * Jika method ini gagal, Use Case pemanggil WAJIB memanggil
     * `AuthRepository.deleteAuthUser` sebagai kompensasi rollback (R19.6).
     *
     * Requirements: 19.2, 19.6
     */
    override suspend fun createDosen(dosen: Dosen): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(dosen.id)
                .set(dosen.toDto(), SetOptions.merge())
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Menulis profil [Tendik] baru ke `users/{tendik.id}` di Firestore.
     */
    override suspend fun createTendik(tendik: Tendik): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(tendik.id)
                .set(tendik.toDto(), SetOptions.merge())
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Menulis profil [Admin] baru ke `users/{admin.id}` di Firestore.
     */
    override suspend fun createAdmin(admin: Admin): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(admin.id)
                .set(admin.toDto(), SetOptions.merge())
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // Update
    // -------------------------------------------------------------------------

    /**
     * Memperbarui field profil [Mahasiswa] di Firestore (overwrite dokumen).
     *
     * Requirements: 20.1, 20.2
     */
    override suspend fun updateMahasiswa(mahasiswa: Mahasiswa): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(mahasiswa.id)
                .set(mahasiswa.toDto(), SetOptions.merge())
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Memperbarui field profil [Dosen] di Firestore (merge dengan dokumen yang sudah ada).
     *
     * Requirements: 21.1, 21.2
     */
    override suspend fun updateDosen(dosen: Dosen): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(dosen.id)
                .set(dosen.toDto(), SetOptions.merge())
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // Soft delete (deactivate)
    // -------------------------------------------------------------------------

    /**
     * Soft delete — menetapkan `aktif = false` pada record Mahasiswa (R20.5).
     *
     * Tidak menghapus dokumen; seluruh record Permohonan KP terkait
     * dipertahankan sebagai jejak audit.
     *
     * Requirements: 20.5, 20.6
     */
    override suspend fun deactivateMahasiswa(uid: String): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(uid)
                .update(FIELD_AKTIF, false)
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Soft delete — menetapkan `aktif = false` pada record Dosen (R21.4).
     *
     * Use Case pemanggil WAJIB memvalidasi bahwa Dosen tidak sedang
     * membimbing KP berstatus "Diplotting" sebelum memanggil method ini
     * (R21.5).
     *
     * Requirements: 21.4, 21.5, 21.6
     */
    override suspend fun deactivateDosen(uid: String): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(uid)
                .update(FIELD_AKTIF, false)
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // Search (client-side substring filter)
    // -------------------------------------------------------------------------

    /**
     * Mencari akun Mahasiswa berdasarkan kecocokan substring pada NIM atau nama.
     *
     * Firestore tidak mendukung substring search secara native; seluruh
     * dokumen MAHASISWA diambil lalu difilter di sisi klien (R16.2).
     *
     * Requirements: 16.2
     */
    override suspend fun searchMahasiswa(query: String): Result<List<Mahasiswa>> {
        return try {
            val snapshot = firestore.collection(COLLECTION_USERS)
                .whereEqualTo(FIELD_ROLE, ROLE_MAHASISWA)
                .get()
                .await()

            val lowerQuery = query.lowercase()
            val results = snapshot.documents
                .mapNotNull { it.toObject(UserDto::class.java)?.toDomain() }
                .filterIsInstance<Mahasiswa>()
                .filter { mahasiswa ->
                    mahasiswa.nim.lowercase().contains(lowerQuery) ||
                        mahasiswa.nama.lowercase().contains(lowerQuery)
                }
            Result.Success(results)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    /**
     * Mencari akun Dosen berdasarkan kecocokan substring pada NIP atau nama.
     *
     * Mengambil semua dokumen dengan role DOSEN atau KOORDINATOR lalu
     * memfilter client-side (R17.2).
     *
     * Requirements: 17.2
     */
    override suspend fun searchDosen(query: String): Result<List<Dosen>> {
        return try {
            val snapshot = firestore.collection(COLLECTION_USERS)
                .whereIn(FIELD_ROLE, listOf(ROLE_DOSEN, ROLE_KOORDINATOR))
                .get()
                .await()

            val lowerQuery = query.lowercase()
            val results = snapshot.documents
                .mapNotNull { it.toObject(UserDto::class.java)?.toDomain() }
                .filterIsInstance<Dosen>()
                .filter { dosen ->
                    dosen.nip.lowercase().contains(lowerQuery) ||
                        dosen.nama.lowercase().contains(lowerQuery)
                }
            Result.Success(results)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // Real-time observers (callbackFlow)
    // -------------------------------------------------------------------------

    /**
     * Memancarkan daftar seluruh akun [Mahasiswa] secara real-time melalui
     * Firestore snapshot listener (R16.1, R24).
     *
     * Requirements: 16.1, 24.1
     */
    override fun observeAllMahasiswa(): Flow<List<Mahasiswa>> = callbackFlow {
        val listenerRegistration = firestore.collection(COLLECTION_USERS)
            .whereEqualTo(FIELD_ROLE, ROLE_MAHASISWA)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { it.toObject(UserDto::class.java)?.toDomain() }
                    ?.filterIsInstance<Mahasiswa>()
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listenerRegistration.remove() }
    }

    /**
     * Memancarkan daftar seluruh akun [Dosen] (termasuk Koordinator) secara
     * real-time melalui Firestore snapshot listener (R17.1, R24).
     *
     * Requirements: 17.1, 24.1
     */
    override fun observeAllDosen(): Flow<List<Dosen>> = callbackFlow {
        val listenerRegistration = firestore.collection(COLLECTION_USERS)
            .whereIn(FIELD_ROLE, listOf(ROLE_DOSEN, ROLE_KOORDINATOR))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { it.toObject(UserDto::class.java)?.toDomain() }
                    ?.filterIsInstance<Dosen>()
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { listenerRegistration.remove() }
    }

    // -------------------------------------------------------------------------
    // Foto profil
    // -------------------------------------------------------------------------

    /**
     * Memperbarui metadata foto profil pengguna di Firestore.
     *
     * Berkas fisik sudah diunggah ke Firebase Storage sebelum method ini
     * dipanggil; method ini hanya menyimpan [BerkasMetadata] ke field
     * `fotoProfil*` pada record pengguna.
     *
     * Requirements: 22.4
     */
    override suspend fun updateProfilPhoto(uid: String, fotoProfil: BerkasMetadata): Result<Unit> {
        return try {
            val updates = mapOf(
                FIELD_FOTO_PROFIL_STORAGE_PATH to fotoProfil.storagePath,
                FIELD_FOTO_PROFIL_DOWNLOAD_URL to fotoProfil.downloadUrl,
                FIELD_FOTO_PROFIL_MIME to fotoProfil.mime,
                FIELD_FOTO_PROFIL_UKURAN_BYTE to fotoProfil.ukuranByte,
                FIELD_FOTO_PROFIL_UPLOADED_AT to fotoProfil.uploadedAt.toEpochMilliseconds()
            )
            firestore.collection(COLLECTION_USERS)
                .document(uid)
                .update(updates)
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e))
        }
    }

    // -------------------------------------------------------------------------
    // Constants
    // -------------------------------------------------------------------------

    private companion object {
        const val COLLECTION_USERS = "users"
        const val FIELD_ROLE = "role"
        const val FIELD_AKTIF = "aktif"
        const val FIELD_FCM_TOKEN = "fcmToken"
        const val FIELD_FOTO_PROFIL_STORAGE_PATH = "fotoProfilStoragePath"
        const val FIELD_FOTO_PROFIL_DOWNLOAD_URL = "fotoProfilDownloadUrl"
        const val FIELD_FOTO_PROFIL_MIME = "fotoProfilMime"
        const val FIELD_FOTO_PROFIL_UKURAN_BYTE = "fotoProfilUkuranByte"
        const val FIELD_FOTO_PROFIL_UPLOADED_AT = "fotoProfilUploadedAt"

        const val ROLE_MAHASISWA = "MAHASISWA"
        const val ROLE_DOSEN = "DOSEN"
        const val ROLE_KOORDINATOR = "KOORDINATOR"
    }
}
