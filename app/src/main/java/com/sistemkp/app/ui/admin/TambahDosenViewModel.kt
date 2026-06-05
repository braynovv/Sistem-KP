package com.sistemkp.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.Result
import com.sistemkp.domain.usecase.akun.TambahDosenInput
import com.sistemkp.domain.usecase.akun.TambahDosenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state untuk [TambahDosenScreen].
 */
data class TambahDosenUiState(
    val nip: String = "",
    val nama: String = "",
    val programStudi: String = "",
    val email: String = "",
    val password: String = "",
    val kuotaBimbingan: String = "",
    val isKoordinator: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
)

/**
 * ViewModel untuk [TambahDosenScreen].
 *
 * Mengelola state form tambah akun Dosen dan memanggil [TambahDosenUseCase].
 * Validasi kuota dilakukan di sini sebelum memanggil use case.
 *
 * Requirements: 19.1, 19.2, 19.3, 19.4, 19.5, 19.6
 */
@HiltViewModel
class TambahDosenViewModel @Inject constructor(
    private val tambahDosenUseCase: TambahDosenUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TambahDosenUiState())

    /** State yang dapat diobservasi oleh [TambahDosenScreen]. */
    val uiState: StateFlow<TambahDosenUiState> = _uiState.asStateFlow()

    fun onNipChange(value: String) {
        _uiState.update { it.copy(nip = value, errorMessage = null) }
    }

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, errorMessage = null) }
    }

    fun onProgramStudiChange(value: String) {
        _uiState.update { it.copy(programStudi = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onKuotaBimbinganChange(value: String) {
        _uiState.update { it.copy(kuotaBimbingan = value, errorMessage = null) }
    }

    fun onIsKoordinatorChange(value: Boolean) {
        _uiState.update { it.copy(isKoordinator = value) }
    }

    /**
     * Dipanggil saat tombol "Tambah" ditekan.
     *
     * Memvalidasi kuota adalah Int ≥ 1, lalu memanggil [TambahDosenUseCase].
     * Jika berhasil, [TambahDosenUiState.isSuccess] diset true.
     */
    fun onSubmit() {
        val state = _uiState.value

        // Validasi kuota bimbingan
        val kuota = state.kuotaBimbingan.trim().toIntOrNull()
        if (kuota == null || kuota < 1) {
            _uiState.update {
                it.copy(errorMessage = "Kuota bimbingan minimal 1")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val input = TambahDosenInput(
                nip = state.nip.trim(),
                nama = state.nama.trim(),
                programStudi = state.programStudi.trim(),
                email = state.email.trim(),
                password = state.password,
                kuotaBimbingan = kuota,
                isKoordinator = state.isKoordinator,
            )

            when (val result = tambahDosenUseCase(input)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.cause.message)
                    }
                }
                is Result.Loading -> Unit
            }
        }
    }
}
