package com.sistemkp.app.ui.koordinator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.usecase.notifikasi.ObserveUnreadCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel untuk [DashboardKoordinatorScreen].
 *
 * Mengamati jumlah notifikasi yang belum dibaca milik Koordinator yang sedang
 * login dan mengeksposnya sebagai [unreadCount] StateFlow.
 *
 * Requirements: 5.3, 5.5
 */
@HiltViewModel
class DashboardKoordinatorViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val observeUnreadCountUseCase: ObserveUnreadCountUseCase,
) : ViewModel() {

    /**
     * Jumlah notifikasi yang belum dibaca milik Koordinator yang sedang login.
     * Bernilai 0 jika tidak ada sesi aktif.
     */
    val unreadCount: StateFlow<Int> = authRepository.currentUser
        .flatMapLatest { user ->
            if (user != null) observeUnreadCountUseCase(user.id)
            else flowOf(0)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0,
        )
}
