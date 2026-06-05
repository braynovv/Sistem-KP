package com.sistemkp.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel untuk [ListAkunMahasiswaScreen].
 *
 * Mengobservasi seluruh akun Mahasiswa dari [UserRepository.observeAllMahasiswa],
 * memfilter berdasarkan [searchQuery] (substring NIM/nama/email),
 * dan membatasi hasil ke 20 item pertama.
 *
 * Requirements: 16.1, 16.2, 16.3, 26.3
 */
@HiltViewModel
class ListAkunMahasiswaViewModel @Inject constructor(
    private val userRepository: UserRepository,
) : ViewModel() {

    /** Query pencarian yang diketik pengguna. Default kosong (tampilkan semua). */
    val searchQuery: MutableStateFlow<String> = MutableStateFlow("")

    /**
     * Daftar Mahasiswa yang sudah difilter dan dibatasi 20 item.
     *
     * Filter dilakukan secara case-insensitive terhadap NIM, nama, dan email.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val mahasiswaList: StateFlow<List<Mahasiswa>> = combine(
        userRepository.observeAllMahasiswa(),
        searchQuery,
    ) { allMahasiswa, query ->
        if (query.isBlank()) {
            allMahasiswa
        } else {
            val lower = query.lowercase()
            allMahasiswa.filter { mahasiswa ->
                mahasiswa.nim.lowercase().contains(lower) ||
                    mahasiswa.nama.lowercase().contains(lower) ||
                    mahasiswa.email.lowercase().contains(lower)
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
