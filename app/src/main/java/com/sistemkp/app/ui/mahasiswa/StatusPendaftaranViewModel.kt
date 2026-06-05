package com.sistemkp.app.ui.mahasiswa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.repository.PermohonanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel untuk [StatusPendaftaranScreen].
 *
 * Mengekspos:
 * - [activePermohonan]: permohonan KP aktif milik mahasiswa yang sedang login,
 *   diamati secara real-time via Firestore listener (R8.1, R8.2).
 * - [berkasList]: daftar berkas lampiran pada permohonan aktif, diamati
 *   secara real-time (R8.2, R24.1, R24.2).
 *
 * Requirements: 8.1, 8.2, 24.1, 24.2
 */
@HiltViewModel
class StatusPendaftaranViewModel @Inject constructor(
    private val permohonanRepository: PermohonanRepository,
    private val berkasRepository: BerkasRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val currentUserId: String? = authRepository.getCurrentUserId()

    /**
     * Permohonan KP aktif milik mahasiswa yang sedang login.
     *
     * Mengamati permohonan secara real-time via [PermohonanRepository.observePermohonanByMahasiswa]
     * dan memilih permohonan yang berstatus aktif (bukan DITOLAK atau SELESAI).
     *
     * Requirements: 8.1, 24.1
     */
    val activePermohonan: StateFlow<PermohonanKP?> = (
        if (currentUserId != null) {
            permohonanRepository.observePermohonanByMahasiswa(currentUserId)
                .map { list ->
                    list.firstOrNull { permohonan ->
                        permohonan.status !in setOf(
                            com.sistemkp.domain.model.StatusPermohonan.DITOLAK,
                            com.sistemkp.domain.model.StatusPermohonan.SELESAI,
                        )
                    }
                }
        } else {
            flowOf(null)
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    /**
     * Daftar berkas lampiran pada permohonan aktif, diamati secara real-time.
     *
     * Bergantung pada [activePermohonan]: jika tidak ada permohonan aktif,
     * meng-emit list kosong. Jika ada, mengamati berkas via
     * [BerkasRepository.observeBerkasByPermohonan].
     *
     * Requirements: 8.2, 24.2
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val berkasList: StateFlow<List<BerkasMetadata>> = activePermohonan
        .flatMapLatest { permohonan ->
            if (permohonan != null) {
                berkasRepository.observeBerkasByPermohonan(permohonan.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )
}
