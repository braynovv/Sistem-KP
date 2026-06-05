package com.sistemkp.app.ui.tendik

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
 * ViewModel untuk [AntreanVerifikasiScreen].
 *
 * Mengamati seluruh permohonan KP secara real-time, mengurutkan berdasarkan
 * [PermohonanKP.createdAt] secara menaik (ASC), dan membatasi tampilan ke
 * 20 item pertama sesuai spesifikasi paginasi.
 *
 * Requirements: 9.1, 9.2, 9.5, 24.1, 26.3
 */
@HiltViewModel
class AntreanVerifikasiViewModel @Inject constructor(
    private val permohonanRepository: PermohonanRepository,
) : ViewModel() {

    /**
     * Daftar permohonan KP yang menunggu verifikasi, diurutkan berdasarkan
     * [PermohonanKP.createdAt] ASC, dibatasi 20 item pertama.
     */
    val antreanList: StateFlow<List<PermohonanKP>> = permohonanRepository
        .observeAllPermohonan()
        .map { list ->
            list.sortedBy { it.createdAt }
                .take(20)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )
}
