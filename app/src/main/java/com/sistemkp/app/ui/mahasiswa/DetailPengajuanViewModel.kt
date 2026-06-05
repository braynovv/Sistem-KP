package com.sistemkp.app.ui.mahasiswa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.onSuccess
import com.sistemkp.domain.onError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel untuk [DetailPengajuanScreen].
 *
 * Memuat metadata berkas berdasarkan ID dan mengeksposnya sebagai [StateFlow].
 *
 * Requirements: 8.3, 8.4, 8.5
 */
@HiltViewModel
class DetailPengajuanViewModel @Inject constructor(
    private val berkasRepository: BerkasRepository,
) : ViewModel() {

    private val _berkas = MutableStateFlow<BerkasMetadata?>(null)

    /**
     * Metadata berkas yang sedang ditampilkan, atau null jika belum dimuat.
     *
     * Requirements: 8.3, 8.4, 8.5
     */
    val berkas: StateFlow<BerkasMetadata?> = _berkas.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)

    /** Pesan error jika pemuatan berkas gagal. */
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     * Memuat metadata berkas berdasarkan [berkasId].
     * Dipanggil dari [DetailPengajuanScreen] saat layar pertama kali ditampilkan.
     */
    fun loadBerkas(berkasId: String) {
        viewModelScope.launch {
            val result = berkasRepository.getBerkasById(berkasId)
            result
                .onSuccess { metadata -> _berkas.value = metadata }
                .onError { error -> _errorMessage.value = error.message }
        }
    }
}
