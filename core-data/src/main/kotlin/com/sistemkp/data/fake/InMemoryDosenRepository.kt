package com.sistemkp.data.fake

import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.model.StatusPermohonan
import com.sistemkp.domain.repository.DosenRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementasi in-memory [DosenRepository] untuk Phase 4–5 (sebelum integrasi Firebase).
 *
 * Mendelegasikan data Dosen ke [InMemoryUserRepository] dan data permohonan ke
 * [InMemoryPermohonanRepository] agar tidak ada duplikasi state.
 *
 * Requirements: 11.3, 21.5, 21.6
 */
class InMemoryDosenRepository(
    private val userRepository: InMemoryUserRepository,
    private val permohonanRepository: InMemoryPermohonanRepository
) : DosenRepository {

    /**
     * Mengamati daftar Dosen aktif secara real-time.
     *
     * "Aktif" berarti [Dosen.aktif] == true. Mencakup Dosen biasa maupun Koordinator.
     *
     * Requirements: 11.3, 21.6
     */
    override fun observeDosenAktif(): Flow<List<Dosen>> =
        userRepository.observeAllDosen().map { dosenList ->
            dosenList.filter { it.aktif }
        }

    /**
     * Memeriksa apakah Dosen sedang aktif membimbing KP.
     *
     * "Sedang membimbing" didefinisikan sebagai keberadaan permohonan KP
     * dengan [StatusPermohonan.DIPLOTTING] di mana Dosen tersebut terdaftar
     * sebagai [com.sistemkp.domain.model.PlottingDosbing.dosbingUtamaId] atau
     * [com.sistemkp.domain.model.PlottingDosbing.dosbingPendampingId].
     *
     * Requirements: 21.4, 21.5
     */
    override suspend fun isDosenSedangMembimbing(dosenId: String): Result<Boolean> {
        // Collect current snapshot from the permohonan store
        val allPermohonan = permohonanRepository.getAllPermohonan()
        val sedangMembimbing = allPermohonan.any { permohonan ->
            val plotting = permohonan.plotting
            permohonan.status == StatusPermohonan.DIPLOTTING &&
                plotting != null &&
                (plotting.dosbingUtamaId == dosenId ||
                    plotting.dosbingPendampingId == dosenId)
        }
        return Result.Success(sedangMembimbing)
    }
}
