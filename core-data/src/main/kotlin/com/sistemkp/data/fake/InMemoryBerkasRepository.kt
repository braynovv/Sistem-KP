package com.sistemkp.data.fake

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.StatusVerifikasi
import com.sistemkp.domain.repository.BerkasRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock

/**
 * In-memory implementation of [BerkasRepository] backed by a [MutableStateFlow].
 *
 * Intended for Phase 4 (mock repository) and UI development without Firebase.
 * All mutations are thread-safe via atomic replacement of the backing map.
 *
 * Requirements: 7, 8.1, 8.2, 10
 */
class InMemoryBerkasRepository : BerkasRepository {

    private val _store = MutableStateFlow<Map<String, BerkasMetadata>>(emptyMap())

    // -------------------------------------------------------------------------
    // Write operations
    // -------------------------------------------------------------------------

    /**
     * Adds or replaces a [BerkasMetadata] entry keyed by [BerkasMetadata.id].
     *
     * Requirements: 7.1
     */
    override suspend fun saveBerkasMetadata(metadata: BerkasMetadata): Result<Unit> {
        _store.value = _store.value + (metadata.id to metadata)
        return Result.Success(Unit)
    }

    /**
     * Updates the verification status of a berkas, setting [BerkasMetadata.catatanRevisi],
     * [BerkasMetadata.verifiedBy], and [BerkasMetadata.verifiedAt] to now.
     *
     * Requirements: 10.2, 10.4, 10.5
     */
    override suspend fun updateBerkasStatus(
        berkasId: String,
        status: StatusVerifikasi,
        catatanRevisi: String?,
        verifiedBy: String?
    ): Result<Unit> {
        val current = _store.value[berkasId]
            ?: return Result.Error(AppError.NotFound("Berkas dengan id=$berkasId tidak ditemukan"))
        val updated = current.copy(
            statusVerifikasi = status,
            catatanRevisi = catatanRevisi,
            verifiedBy = verifiedBy,
            verifiedAt = Clock.System.now()
        )
        _store.value = _store.value + (berkasId to updated)
        return Result.Success(Unit)
    }

    /**
     * Removes a [BerkasMetadata] entry from the store.
     * Returns [Result.Success] even if the entry did not exist (idempotent delete).
     *
     * Requirements: 23.3, 23.4, 23.5
     */
    override suspend fun deleteBerkasMetadata(berkasId: String): Result<Unit> {
        _store.value = _store.value - berkasId
        return Result.Success(Unit)
    }

    // -------------------------------------------------------------------------
    // Read operations
    // -------------------------------------------------------------------------

    /**
     * Returns a [BerkasMetadata] by ID, or [AppError.NotFound] if absent.
     *
     * Requirements: 7.1, 23.1
     */
    override suspend fun getBerkasById(berkasId: String): Result<BerkasMetadata> {
        val berkas = _store.value[berkasId]
            ?: return Result.Error(AppError.NotFound("Berkas dengan id=$berkasId tidak ditemukan"))
        return Result.Success(berkas)
    }

    // -------------------------------------------------------------------------
    // Flow / real-time observers
    // -------------------------------------------------------------------------

    /**
     * Emits a real-time list of [BerkasMetadata] belonging to [permohonanId].
     *
     * Requirements: 8.2, 10.1
     */
    override fun observeBerkasByPermohonan(permohonanId: String): Flow<List<BerkasMetadata>> =
        _store.map { map ->
            map.values.filter { it.permohonanId == permohonanId }
        }
}
