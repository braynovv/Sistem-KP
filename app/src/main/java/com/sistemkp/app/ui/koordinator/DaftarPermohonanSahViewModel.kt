package com.sistemkp.app.ui.koordinator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.repository.PermohonanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel untuk [DaftarPermohonanSahScreen].
 *
 * Mengamati permohonan KP berstatus SAH yang belum diplotting secara real-time
 * dan mengurutkannya berdasarkan [PermohonanKP.updatedAt] secara menaik (ASC).
 *
 * Filter: status == SAH && plotting == null (dilakukan oleh repository).
 *
 * Requirements: 11.1, 24.1
 */
@HiltViewModel
class DaftarPermohonanSahViewModel @Inject constructor(
    private val permohonanRepository: PermohonanRepository,
) : ViewModel() {

    /**
     * Daftar permohonan KP berstatus SAH yang belum diplotting,
     * diurutkan berdasarkan [PermohonanKP.updatedAt] ASC.
     */
    val permohonanSahList: StateFlow<List<PermohonanKP>> = permohonanRepository
        .observePermohonanSah()
        .map { list ->
            list.sortedBy { it.updatedAt }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )
}
