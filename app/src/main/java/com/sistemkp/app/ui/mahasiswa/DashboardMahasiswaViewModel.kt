package com.sistemkp.app.ui.mahasiswa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.usecase.notifikasi.ObserveUnreadCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel untuk [DashboardMahasiswaScreen].
 *
 * Mengekspos:
 * - [unreadCount]: jumlah notifikasi belum dibaca untuk badge ikon Notifikasi (R5.5).
 * - [currentUserId]: UID pengguna yang sedang login, atau null jika tidak ada sesi.
 *
 * Requirements: 5.1, 5.5
 */
@HiltViewModel
class DashboardMahasiswaViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val observeUnreadCountUseCase: ObserveUnreadCountUseCase,
) : ViewModel() {

    /**
     * UID pengguna yang sedang terautentikasi, atau null jika tidak ada sesi aktif.
     *
     * Requirement: 5.1
     */
    val currentUserId: String? = authRepository.getCurrentUserId()

    /**
     * Jumlah notifikasi yang belum dibaca milik pengguna saat ini.
     *
     * Jika tidak ada sesi aktif (currentUserId == null), meng-emit 0.
     * Badge pada ikon Notifikasi menggunakan nilai ini (R5.5).
     *
     * Requirement: 5.5
     */
    val unreadCount: StateFlow<Int> = (
        if (currentUserId != null) {
            observeUnreadCountUseCase(currentUserId)
        } else {
            flowOf(0)
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = 0,
    )
}
