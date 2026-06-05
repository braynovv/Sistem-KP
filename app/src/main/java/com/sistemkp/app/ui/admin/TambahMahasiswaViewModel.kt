package com.sistemkp.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.Result
import com.sistemkp.domain.usecase.akun.TambahMahasiswaInput
import com.sistemkp.domain.usecase.akun.TambahMahasiswaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state untuk [TambahMahasiswaScreen].
 */
data class TambahMahasiswaUiState(
    val nim: String = "",
    val nama: String = "",
    val programStudi: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
)

/**
 * ViewModel untuk [TambahMahasiswaScreen].
 *
 * Mengelola state form tambah akun Mahasiswa dan memanggil [TambahMahasiswaUseCase].
 *
 * Requirements: 18.1, 18.2, 18.3, 18.4, 18.5, 18.6
 */
@HiltViewModel
class TambahMahasiswaViewModel @Inject constructor(
    private val tambahMahasiswaUseCase: TambahMahasiswaUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TambahMahasiswaUiState())

    /** State yang dapat diobservasi oleh [TambahMahasiswaScreen]. */
    val uiState: StateFlow<TambahMahasiswaUiState> = _uiState.asStateFlow()

    fun onNimChange(value: String) {
        _uiState.update { it.copy(nim = value, errorMessage = null) }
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

    /**
     * Dipanggil saat tombol "Tambah" ditekan.
     *
     * Memanggil [TambahMahasiswaUseCase] dengan data form saat ini.
     * Jika berhasil, [TambahMahasiswaUiState.isSuccess] diset true.
     */
    fun onSubmit() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val input = TambahMahasiswaInput(
                nim = state.nim.trim(),
                nama = state.nama.trim(),
                programStudi = state.programStudi.trim(),
                email = state.email.trim(),
                password = state.password,
            )

            when (val result = tambahMahasiswaUseCase(input)) {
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
