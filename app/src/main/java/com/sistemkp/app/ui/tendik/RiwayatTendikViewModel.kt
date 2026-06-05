package com.sistemkp.app.ui.tendik

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.PermohonanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel untuk [RiwayatTendikScreen].
 *
 * Mengamati seluruh permohonan KP, memfilter berdasarkan
 * [PermohonanKP.tendikVerifikatorId] == ID Tendik yang sedang login,
 * dan mengurutkan berdasarkan [PermohonanKP.updatedAt] secara menurun (DESC).
 *
 * Requirements: 14.1, 14.2, 14.3
 */
@HiltViewModel
class RiwayatTendikViewModel @Inject constructor(
    private val permohonanRepository: PermohonanRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    /**
     * Daftar permohonan KP yang pernah diverifikasi oleh Tendik yang sedang login,
     * diurutkan berdasarkan [PermohonanKP.updatedAt] DESC.
     */
    val riwayatList: StateFlow<List<PermohonanKP>> = authRepository.currentUser
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(emptyList())
            } else {
                permohonanRepository.observeAllPermohonan()
                    .map { list ->
                        list.filter { it.tendikVerifikatorId == user.id }
                            .sortedByDescending { it.updatedAt }
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )
}
