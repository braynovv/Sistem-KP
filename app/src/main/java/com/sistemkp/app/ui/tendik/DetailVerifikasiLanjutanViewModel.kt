package com.sistemkp.app.ui.tendik

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.onSuccess
import com.sistemkp.domain.onError
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.usecase.verifikasi.RequestRevisiBerkasUseCase
import com.sistemkp.domain.usecase.verifikasi.TolakBerkasUseCase
import com.sistemkp.domain.usecase.verifikasi.VerifikasiBerkasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel untuk [DetailVerifikasiLanjutanScreen].
 *
 * Mengelola aksi verifikasi, minta revisi, dan tolak berkas lampiran.
 * Memvalidasi bahwa catatan revisi tidak kosong sebelum memanggil use case
 * yang membutuhkannya (R10.3).
 *
 * Requirements: 10.1, 10.2, 10.3, 10.4, 10.5
 */
@HiltViewModel
class DetailVerifikasiLanjutanViewModel @Inject constructor(
    private val berkasRepository: BerkasRepository,
    private val verifikasiBerkasUseCase: VerifikasiBerkasUseCase,
    private val requestRevisiBerkasUseCase: RequestRevisiBerkasUseCase,
    private val tolakBerkasUseCase: TolakBerkasUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _berkas = MutableStateFlow<BerkasMetadata?>(null)
    val berkas: StateFlow<BerkasMetadata?> = _berkas.asStateFlow()

    var catatanRevisi by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSuccess by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    /**
     * Memuat metadata berkas berdasarkan [berkasId].
     */
    fun loadBerkas(berkasId: String) {
        viewModelScope.launch {
            berkasRepository.getBerkasById(berkasId)
                .onSuccess { _berkas.value = it }
                .onError { errorMessage = it.message }
        }
    }

    /**
     * Memperbarui nilai catatan revisi dari input pengguna.
     */
    fun onCatatanRevisiChange(value: String) {
        catatanRevisi = value
    }

    /**
     * Memverifikasi berkas — mengubah status menjadi DIVERIFIKASI (R10.2).
     */
    fun onVerifikasiClick(berkasId: String, permohonanId: String) {
        val tendikId = authRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            verifikasiBerkasUseCase(berkasId, permohonanId, tendikId)
                .onSuccess { isSuccess = true }
                .onError { errorMessage = it.message }
            isLoading = false
        }
    }

    /**
     * Meminta revisi berkas — memvalidasi catatan non-blank, lalu mengubah
     * status menjadi REVISI (R10.3, R10.5).
     */
    fun onMintaRevisiClick(berkasId: String, permohonanId: String) {
        if (catatanRevisi.isBlank()) {
            errorMessage = "Catatan revisi wajib diisi"
            return
        }
        val tendikId = authRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            requestRevisiBerkasUseCase(berkasId, permohonanId, tendikId, catatanRevisi)
                .onSuccess { isSuccess = true }
                .onError { errorMessage = it.message }
            isLoading = false
        }
    }

    /**
     * Menolak berkas — memvalidasi catatan non-blank, lalu mengubah status
     * menjadi DITOLAK (R10.3, R10.4).
     */
    fun onTolakClick(berkasId: String, permohonanId: String) {
        if (catatanRevisi.isBlank()) {
            errorMessage = "Catatan revisi wajib diisi"
            return
        }
        val tendikId = authRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            tolakBerkasUseCase(berkasId, permohonanId, tendikId, catatanRevisi)
                .onSuccess { isSuccess = true }
                .onError { errorMessage = it.message }
            isLoading = false
        }
    }
}
