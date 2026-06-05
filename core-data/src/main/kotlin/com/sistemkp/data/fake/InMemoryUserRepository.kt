package com.sistemkp.data.fake

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Admin
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.model.Tendik
import com.sistemkp.domain.model.User
import com.sistemkp.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Implementasi in-memory [UserRepository] untuk Phase 4–5 (sebelum integrasi Firebase).
 *
 * Backing store adalah [MutableStateFlow]<Map<String, User>> (uid → User) sehingga
 * [observeAllMahasiswa] dan [observeAllDosen] bersifat reaktif seperti Firestore listener.
 *
 * Requirements: R16.1, R16.2, R17.1, R17.2, R20.5, R21.4
 */
class InMemoryUserRepository : UserRepository {

    /**
     * Backing store utama: map dari uid ke User.
     * Semua operasi tulis menggunakan [MutableStateFlow.update] untuk thread-safety.
     */
    private val _users = MutableStateFlow<Map<String, User>>(emptyMap())

    // -------------------------------------------------------------------------
    // Read operations
    // -------------------------------------------------------------------------

    /**
     * Mengambil profil pengguna berdasarkan UID.
     * Mengembalikan [AppError.NotFound] jika UID tidak ada di map.
     *
     * Requirements: R1.1, R20.6, R21.6
     */
    override suspend fun getUserById(uid: String): Result<User> {
        val user = _users.value[uid]
        return if (user != null) {
            Result.Success(user)
        } else {
            Result.Error(AppError.NotFound("Pengguna dengan id '$uid' tidak ditemukan"))
        }
    }

    // -------------------------------------------------------------------------
    // Create operations
    // -------------------------------------------------------------------------

    /**
     * Menyimpan profil [Mahasiswa] baru ke backing store.
     * Requirements: R18.2
     */
    override suspend fun createMahasiswa(mahasiswa: Mahasiswa): Result<Unit> {
        _users.update { current -> current + (mahasiswa.id to mahasiswa) }
        return Result.Success(Unit)
    }

    /**
     * Menyimpan profil [Dosen] baru ke backing store.
     * Requirements: R19.2
     */
    override suspend fun createDosen(dosen: Dosen): Result<Unit> {
        _users.update { current -> current + (dosen.id to dosen) }
        return Result.Success(Unit)
    }

    /**
     * Menyimpan profil [Tendik] baru ke backing store.
     */
    override suspend fun createTendik(tendik: Tendik): Result<Unit> {
        _users.update { current -> current + (tendik.id to tendik) }
        return Result.Success(Unit)
    }

    /**
     * Menyimpan profil [Admin] baru ke backing store.
     */
    override suspend fun createAdmin(admin: Admin): Result<Unit> {
        _users.update { current -> current + (admin.id to admin) }
        return Result.Success(Unit)
    }

    // -------------------------------------------------------------------------
    // Update operations
    // -------------------------------------------------------------------------

    /**
     * Mengganti record [Mahasiswa] di backing store dengan data terbaru.
     * Requirements: R20.1, R20.2
     */
    override suspend fun updateMahasiswa(mahasiswa: Mahasiswa): Result<Unit> {
        if (!_users.value.containsKey(mahasiswa.id)) {
            return Result.Error(AppError.NotFound("Mahasiswa dengan id '${mahasiswa.id}' tidak ditemukan"))
        }
        _users.update { current -> current + (mahasiswa.id to mahasiswa) }
        return Result.Success(Unit)
    }

    /**
     * Mengganti record [Dosen] di backing store dengan data terbaru.
     * Requirements: R21.1, R21.2
     */
    override suspend fun updateDosen(dosen: Dosen): Result<Unit> {
        if (!_users.value.containsKey(dosen.id)) {
            return Result.Error(AppError.NotFound("Dosen dengan id '${dosen.id}' tidak ditemukan"))
        }
        _users.update { current -> current + (dosen.id to dosen) }
        return Result.Success(Unit)
    }

    // -------------------------------------------------------------------------
    // Deactivate (soft delete) operations
    // -------------------------------------------------------------------------

    /**
     * Soft delete — menetapkan `aktif = false` pada record [Mahasiswa].
     * Record tidak dihapus; Permohonan KP terkait dipertahankan sebagai jejak audit.
     * Requirements: R20.5
     */
    override suspend fun deactivateMahasiswa(uid: String): Result<Unit> {
        val user = _users.value[uid]
            ?: return Result.Error(AppError.NotFound("Mahasiswa dengan id '$uid' tidak ditemukan"))
        if (user !is Mahasiswa) {
            return Result.Error(AppError.Validation("Pengguna dengan id '$uid' bukan Mahasiswa"))
        }
        _users.update { current -> current + (uid to user.copy(aktif = false)) }
        return Result.Success(Unit)
    }

    /**
     * Soft delete — menetapkan `aktif = false` pada record [Dosen].
     * Use Case pemanggil WAJIB memvalidasi terlebih dahulu bahwa Dosen tidak
     * sedang membimbing KP berstatus "Diplotting" (R21.5).
     * Requirements: R21.4
     */
    override suspend fun deactivateDosen(uid: String): Result<Unit> {
        val user = _users.value[uid]
            ?: return Result.Error(AppError.NotFound("Dosen dengan id '$uid' tidak ditemukan"))
        if (user !is Dosen) {
            return Result.Error(AppError.Validation("Pengguna dengan id '$uid' bukan Dosen"))
        }
        _users.update { current -> current + (uid to user.copy(aktif = false)) }
        return Result.Success(Unit)
    }

    // -------------------------------------------------------------------------
    // Search operations
    // -------------------------------------------------------------------------

    /**
     * Mencari [Mahasiswa] berdasarkan kecocokan substring (case-insensitive) pada
     * NIM, nama, atau email.
     * Requirements: R16.2
     */
    override suspend fun searchMahasiswa(query: String): Result<List<Mahasiswa>> {
        val results = _users.value.values
            .filterIsInstance<Mahasiswa>()
            .filter { mahasiswa ->
                mahasiswa.nim.contains(query, ignoreCase = true) ||
                    mahasiswa.nama.contains(query, ignoreCase = true) ||
                    mahasiswa.email.contains(query, ignoreCase = true)
            }
        return Result.Success(results)
    }

    /**
     * Mencari [Dosen] berdasarkan kecocokan substring (case-insensitive) pada
     * NIP, nama, atau email.
     * Requirements: R17.2
     */
    override suspend fun searchDosen(query: String): Result<List<Dosen>> {
        val results = _users.value.values
            .filterIsInstance<Dosen>()
            .filter { dosen ->
                dosen.nip.contains(query, ignoreCase = true) ||
                    dosen.nama.contains(query, ignoreCase = true) ||
                    dosen.email.contains(query, ignoreCase = true)
            }
        return Result.Success(results)
    }

    // -------------------------------------------------------------------------
    // Observe (reactive) operations
    // -------------------------------------------------------------------------

    /**
     * Memancarkan daftar seluruh [Mahasiswa] secara reaktif.
     * Setiap perubahan pada backing store akan otomatis dipancarkan ke kolektor.
     * Requirements: R16.1
     */
    override fun observeAllMahasiswa(): Flow<List<Mahasiswa>> =
        _users.map { usersMap ->
            usersMap.values.filterIsInstance<Mahasiswa>()
        }

    /**
     * Memancarkan daftar seluruh [Dosen] secara reaktif.
     * Setiap perubahan pada backing store akan otomatis dipancarkan ke kolektor.
     * Requirements: R17.1
     */
    override fun observeAllDosen(): Flow<List<Dosen>> =
        _users.map { usersMap ->
            usersMap.values.filterIsInstance<Dosen>()
        }

    // -------------------------------------------------------------------------
    // Profile photo update
    // -------------------------------------------------------------------------

    /**
     * Memperbarui field [BerkasMetadata] foto profil pada record pengguna.
     * Mendukung semua subtype [User] (Mahasiswa, Dosen, Tendik, Admin).
     */
    override suspend fun updateProfilPhoto(uid: String, fotoProfil: BerkasMetadata): Result<Unit> {
        val user = _users.value[uid]
            ?: return Result.Error(AppError.NotFound("Pengguna dengan id '$uid' tidak ditemukan"))

        val updated: User = when (user) {
            is Mahasiswa -> user.copy(fotoProfil = fotoProfil)
            is Dosen     -> user.copy(fotoProfil = fotoProfil)
            is Tendik    -> user.copy(fotoProfil = fotoProfil)
            is Admin     -> user.copy(fotoProfil = fotoProfil)
        }
        _users.update { current -> current + (uid to updated) }
        return Result.Success(Unit)
    }

    // -------------------------------------------------------------------------
    // Internal helpers (package-private for use by SeedData)
    // -------------------------------------------------------------------------

    /**
     * Directly inserts a [User] into the backing store.
     *
     * Intended for use by [SeedData.seedInMemoryRepositories] to populate
     * deterministic test data with pre-assigned IDs without going through
     * the create* methods (which are designed for the Admin use-case flow).
     */
    internal fun insertDirect(user: User) {
        _users.update { current -> current + (user.id to user) }
    }
}
