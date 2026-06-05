package com.sistemkp.app.ui.notifikasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.model.Notifikasi
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.usecase.notifikasi.MarkNotifikasiAsReadUseCase
import com.sistemkp.domain.usecase.notifikasi.ObserveNotifikasiUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel untuk [NotifikasiScreen].
 *
 * Mengamati daftar notifikasi milik pengguna yang sedang login secara
 * real-time melalui [ObserveNotifikasiUseCase]. Saat pengguna mengetuk
 * sebuah notifikasi, menandainya sebagai sudah dibaca via
 * [MarkNotifikasiAsReadUseCase] dan menjalankan navigasi deep link jika
 * notifikasi memiliki [Notifikasi.deepLinkUrl].
 *
 * Requirements: 12.3, 12.4
 */
@HiltViewModel
class NotifikasiViewModel @Inject constructor(
    private val observeNotifikasiUseCase: ObserveNotifikasiUseCase,
    private val markNotifikasiAsReadUseCase: MarkNotifikasiAsReadUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    /**
     * Daftar notifikasi milik pengguna yang sedang login, diurutkan
     * berdasarkan timestamp secara menurun (R12.3).
     *
     * Menggunakan [flatMapLatest] agar Flow otomatis di-restart saat
     * [AuthRepository.currentUser] berubah (mis. setelah login/logout).
     * Jika tidak ada pengguna aktif, meng-emit list kosong.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val notifikasiList: StateFlow<List<Notifikasi>> = authRepository.currentUser
        .flatMapLatest { user ->
            if (user != null) {
                observeNotifikasiUseCase(user.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    /**
     * Dipanggil saat pengguna mengetuk sebuah item notifikasi.
     *
     * Menandai notifikasi sebagai sudah dibaca (R12.4) dan, jika notifikasi
     * memiliki deep link URL, memanggil [onDeepLink] untuk navigasi.
     *
     * @param notifikasi  Notifikasi yang diketuk.
     * @param onDeepLink  Callback navigasi yang menerima URL deep link.
     */
    fun onNotifikasiTap(notifikasi: Notifikasi, onDeepLink: (String) -> Unit) {
        viewModelScope.launch {
            markNotifikasiAsReadUseCase(notifikasi.id)
        }
        val deepLinkUrl = notifikasi.deepLinkUrl
        if (deepLinkUrl != null) {
            onDeepLink(deepLinkUrl)
        }
    }
}
