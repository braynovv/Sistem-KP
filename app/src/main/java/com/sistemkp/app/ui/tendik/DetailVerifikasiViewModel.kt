package com.sistemkp.app.ui.tendik

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.onSuccess
import com.sistemkp.domain.onError
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.repository.PermohonanRepository
import com.sistemkp.domain.usecase.verifikasi.OpenVerifikasiUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel untuk [DetailVerifikasiScreen].
 *
 * Saat [loadPermohonan] dipanggil, use case [OpenVerifikasiUseCase] dijalankan
 * untuk memicu transisi status DIAJUKAN → SEDANG_DIVERIFIKASI (R9.4).
 * Kemudian mengamati data permohonan dan daftar berkas secara real-time.
 *
 * Requirements: 9.3, 9.4
 */
@HiltViewModel
class DetailVerifikasiViewModel @Inject constructor(
    private val permohonanRepository: PermohonanRepository,
    private val berkasRepository: BerkasRepository,
    private val openVerifikasiUseCase: OpenVerifikasiUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _permohonan = MutableStateFlow<PermohonanKP?>(null)
    val permohonan: StateFlow<PermohonanKP?> = _permohonan.asStateFlow()

    private val _berkasList = MutableStateFlow<List<BerkasMetadata>>(emptyList())
    val berkasList: StateFlow<List<BerkasMetadata>> = _berkasList.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     * Memuat data permohonan dan berkas, serta memicu transisi status
     * DIAJUKAN → SEDANG_DIVERIFIKASI jika diperlukan.
     *
     * @param permohonanId ID permohonan yang akan dibuka.
     */
    fun loadPermohonan(permohonanId: String) {
        viewModelScope.launch {
            val tendikId = authRepository.getCurrentUserId() ?: return@launch

            // Picu transisi DIAJUKAN → SEDANG_DIVERIFIKASI (R9.4)
            openVerifikasiUseCase(permohonanId, tendikId)
                .onError { error -> _errorMessage.value = error.message }

            // Amati permohonan secara real-time
            launch {
                permohonanRepository.getPermohonanById(permohonanId)
                    .onSuccess { _permohonan.value = it }
                    .onError { _errorMessage.value = it.message }
            }

            // Amati berkas secara real-time
            launch {
                berkasRepository.observeBerkasByPermohonan(permohonanId)
                    .collect { list -> _berkasList.value = list }
            }
        }
    }
}
