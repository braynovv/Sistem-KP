package com.sistemkp.app.ui.koordinator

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
 * ViewModel untuk [RiwayatKoordinatorScreen].
 *
 * Mengamati seluruh permohonan KP, memfilter berdasarkan
 * [PermohonanKP.koordinatorPlottingId] == ID Koordinator yang sedang login
 * dan hanya yang memiliki data plotting, kemudian mengurutkan berdasarkan
 * [PermohonanKP.plotting.plottedAt] secara menurun (DESC).
 *
 * Requirements: 15.1, 15.2, 15.3
 */
@HiltViewModel
class RiwayatKoordinatorViewModel @Inject constructor(
    private val permohonanRepository: PermohonanRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    /**
     * Daftar permohonan KP yang telah diplotting oleh Koordinator yang sedang login,
     * diurutkan berdasarkan [PermohonanKP.plotting.plottedAt] DESC.
     */
    val riwayatList: StateFlow<List<PermohonanKP>> = authRepository.currentUser
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(emptyList())
            } else {
                permohonanRepository.observeAllPermohonan()
                    .map { list ->
                        list.filter { permohonan ->
                            permohonan.koordinatorPlottingId == user.id &&
                                permohonan.plotting != null
                        }
                            .sortedByDescending { it.plotting!!.plottedAt }
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )
}
