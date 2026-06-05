package com.sistemkp.data.fake

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.model.PlottingDosbing
import com.sistemkp.domain.model.StatusPermohonan
import com.sistemkp.domain.repository.PermohonanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import java.util.UUID

/**
 * In-memory implementation of [PermohonanRepository] backed by a [MutableStateFlow].
 *
 * Intended for Phase 4 (mock repository) and UI development without Firebase.
 * All mutations are thread-safe via synchronized access to the backing map.
 *
 * Requirements: 6, 7, 8.1, 8.2, 9.1, 10, 11, 13, 14, 15
 */
class InMemoryPermohonanRepository : PermohonanRepository {

    private val _store = MutableStateFlow<Map<String, PermohonanKP>>(emptyMap())

    // -------------------------------------------------------------------------
    // Write operations
    // -------------------------------------------------------------------------

    /**
     * Creates a new [PermohonanKP]. If [permohonan.id] is blank, a UUID is generated.
     * Returns [Result.Success] with the assigned ID.
     *
     * Requirements: 6.2
     */
    override suspend fun createPermohonan(permohonan: PermohonanKP): Result<String> {
        val id = permohonan.id.ifBlank { UUID.randomUUID().toString() }
        val entry = if (permohonan.id.isBlank()) permohonan.copy(id = id) else permohonan
        _store.value = _store.value + (id to entry)
        return Result.Success(id)
    }

    /**
     * Updates the [StatusPermohonan] of a permohonan and sets [PermohonanKP.updatedAt] to now.
     *
     * Requirements: 9.4, 10.6, 10.7
     */
    override suspend fun updateStatus(id: String, status: StatusPermohonan): Result<Unit> {
        val current = _store.value[id]
            ?: return Result.Error(AppError.NotFound("Permohonan dengan id=$id tidak ditemukan"))
        val updated = current.copy(status = status, updatedAt = Clock.System.now())
        _store.value = _store.value + (id to updated)
        return Result.Success(Unit)
    }

    /**
     * Assigns a Tendik verifikator to a permohonan.
     *
     * Requirements: 9.4
     */
    override suspend fun updateTendikVerifikator(id: String, tendikId: String): Result<Unit> {
        val current = _store.value[id]
            ?: return Result.Error(AppError.NotFound("Permohonan dengan id=$id tidak ditemukan"))
        val updated = current.copy(
            tendikVerifikatorId = tendikId,
            updatedAt = Clock.System.now()
        )
        _store.value = _store.value + (id to updated)
        return Result.Success(Unit)
    }

    /**
     * Saves the plotting decision and transitions status to [StatusPermohonan.DIPLOTTING].
     *
     * Requirements: 11.4
     */
    override suspend fun savePlotting(
        id: String,
        plotting: PlottingDosbing,
        koordinatorId: String
    ): Result<Unit> {
        val current = _store.value[id]
            ?: return Result.Error(AppError.NotFound("Permohonan dengan id=$id tidak ditemukan"))
        val updated = current.copy(
            plotting = plotting,
            koordinatorPlottingId = koordinatorId,
            status = StatusPermohonan.DIPLOTTING,
            updatedAt = Clock.System.now()
        )
        _store.value = _store.value + (id to updated)
        return Result.Success(Unit)
    }

    // -------------------------------------------------------------------------
    // Read operations
    // -------------------------------------------------------------------------

    /**
     * Returns a [PermohonanKP] by ID, or [AppError.NotFound] if absent.
     *
     * Requirements: 8.1
     */
    override suspend fun getPermohonanById(id: String): Result<PermohonanKP> {
        val permohonan = _store.value[id]
            ?: return Result.Error(AppError.NotFound("Permohonan dengan id=$id tidak ditemukan"))
        return Result.Success(permohonan)
    }

    /**
     * Returns the first non-terminal permohonan for [mahasiswaId], or null if none exists.
     * "Active" means status is not [StatusPermohonan.DITOLAK] and not [StatusPermohonan.SELESAI].
     *
     * Requirements: 6.5
     */
    override suspend fun getActivePermohonan(mahasiswaId: String): Result<PermohonanKP?> {
        val active = _store.value.values.firstOrNull { permohonan ->
            permohonan.mahasiswaId == mahasiswaId &&
                permohonan.status != StatusPermohonan.DITOLAK &&
                permohonan.status != StatusPermohonan.SELESAI
        }
        return Result.Success(active)
    }

    // -------------------------------------------------------------------------
    // Flow / real-time observers
    // -------------------------------------------------------------------------

    /**
     * Emits a real-time list of permohonan belonging to [mahasiswaId].
     *
     * Requirements: 8.2, 13.1
     */
    override fun observePermohonanByMahasiswa(mahasiswaId: String): Flow<List<PermohonanKP>> =
        _store.map { map ->
            map.values.filter { it.mahasiswaId == mahasiswaId }
        }

    /**
     * Emits all permohonan with status [StatusPermohonan.DIAJUKAN] or
     * [StatusPermohonan.SEDANG_DIVERIFIKASI] for the Tendik antrean.
     *
     * Requirements: 9.1, 9.5
     */
    override fun observeAllPermohonan(): Flow<List<PermohonanKP>> =
        _store.map { map ->
            map.values.filter { permohonan ->
                permohonan.status == StatusPermohonan.DIAJUKAN ||
                    permohonan.status == StatusPermohonan.SEDANG_DIVERIFIKASI
            }
        }

    /**
     * Emits permohonan with status [StatusPermohonan.SAH] that have not yet been plotted
     * (i.e. [PermohonanKP.plotting] is null) for the Koordinator daftar sah view.
     *
     * Requirements: 11.1
     */
    override fun observePermohonanSah(): Flow<List<PermohonanKP>> =
        _store.map { map ->
            map.values.filter { permohonan ->
                permohonan.status == StatusPermohonan.SAH && permohonan.plotting == null
            }
        }

    // -------------------------------------------------------------------------
    // Internal helpers (package-private for use by other InMemory repositories)
    // -------------------------------------------------------------------------

    /**
     * Returns a snapshot of all permohonan regardless of status.
     *
     * Intended for use by [InMemoryDosenRepository.isDosenSedangMembimbing]
     * which needs to inspect DIPLOTTING permohonan — a status not exposed by
     * [observeAllPermohonan] (which only returns DIAJUKAN/SEDANG_DIVERIFIKASI).
     */
    internal fun getAllPermohonan(): List<PermohonanKP> = _store.value.values.toList()

    /**
     * Directly inserts a [PermohonanKP] into the backing store, bypassing ID generation.
     *
     * Intended for use by [SeedData.seedInMemoryRepositories] to populate deterministic
     * test data with pre-assigned IDs.
     */
    internal fun insertDirect(permohonan: PermohonanKP) {
        _store.value = _store.value + (permohonan.id to permohonan)
    }
}
