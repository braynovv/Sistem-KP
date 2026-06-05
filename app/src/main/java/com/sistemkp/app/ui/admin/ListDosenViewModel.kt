package com.sistemkp.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel untuk [ListDosenScreen].
 *
 * Mengobservasi seluruh akun Dosen dari [UserRepository.observeAllDosen],
 * memfilter berdasarkan [searchQuery] (substring NIP/nama/email),
 * dan membatasi hasil ke 20 item pertama.
 *
 * Requirements: 17.1, 17.2, 17.3, 26.3
 */
@HiltViewModel
class ListDosenViewModel @Inject constructor(
    private val userRepository: UserRepository,
) : ViewModel() {

    /** Query pencarian yang diketik pengguna. Default kosong (tampilkan semua). */
    val searchQuery: MutableStateFlow<String> = MutableStateFlow("")

    /**
     * Daftar Dosen yang sudah difilter dan dibatasi 20 item.
     *
     * Filter dilakukan secara case-insensitive terhadap NIP, nama, dan email.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val dosenList: StateFlow<List<Dosen>> = combine(
        userRepository.observeAllDosen(),
        searchQuery,
    ) { allDosen, query ->
        if (query.isBlank()) {
            allDosen
        } else {
            val lower = query.lowercase()
            allDosen.filter { dosen ->
                dosen.nip.lowercase().contains(lower) ||
                    dosen.nama.lowercase().contains(lower) ||
                    dosen.email.lowercase().contains(lower)
            }
        }.take(20)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    /** Dipanggil setiap kali teks di search bar berubah. */
    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }
}
