package com.sistemkp.app.ui.mahasiswa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.PermohonanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel untuk [RiwayatPermohonanScreen].
 *
 * Mengekspos [permohonanList] — daftar seluruh [PermohonanKP] milik pengguna
 * yang sedang login, diurutkan berdasarkan [PermohonanKP.createdAt] secara
 * menurun (terbaru di atas), sesuai R13.1.
 *
 * Filter `mahasiswaId == currentUser.id` diterapkan melalui
 * [PermohonanRepository.observePermohonanByMahasiswa].
 *
 * Requirements: 13.1, 13.2, 13.3
 */
@HiltViewModel
class RiwayatPermohonanViewModel @Inject constructor(
    private val permohonanRepository: PermohonanRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val currentUserId: String? = authRepository.getCurrentUserId()

    /**
     * Daftar permohonan KP milik pengguna saat ini, diurutkan berdasarkan
     * [PermohonanKP.createdAt] secara menurun (R13.1).
     *
     * Jika tidak ada sesi aktif, meng-emit daftar kosong.
     */
    val permohonanList: StateFlow<List<PermohonanKP>> = (
        if (currentUserId != null) {
            permohonanRepository
                .observePermohonanByMahasiswa(currentUserId)
                .map { list -> list.sortedByDescending { it.createdAt } }
        } else {
            flowOf(emptyList())
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )
}
