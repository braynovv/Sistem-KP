package com.sistemkp.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.Result
import com.sistemkp.domain.usecase.auth.ChangePasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state untuk layar Ganti Kata Sandi.
 *
 * @param kataKandiLama           Nilai field kata sandi lama.
 * @param kataKandiBaru           Nilai field kata sandi baru.
 * @param konfirmasiKataKandiBaru Nilai field konfirmasi kata sandi baru.
 * @param isLoading               True saat operasi ganti kata sandi sedang berjalan.
 * @param errorMessage            Pesan error spesifik yang ditampilkan di UI, atau null.
 * @param isSuccess               True ketika kata sandi berhasil diperbarui (R4.5).
 */
data class GantiKataSandiUiState(
    val kataKandiLama: String = "",
    val kataKandiBaru: String = "",
    val konfirmasiKataKandiBaru: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
)

/**
 * ViewModel untuk [GantiKataSandiScreen].
 *
 * Mengelola validasi lokal (panjang kata sandi baru ≥ 8 karakter dan
 * kecocokan konfirmasi) sebelum mendelegasikan ke [ChangePasswordUseCase].
 *
 * Validates: Requirements 4.1, 4.2, 4.3, 4.4, 4.5
 */
@HiltViewModel
class GantiKataSandiViewModel @Inject constructor(
    private val changePasswordUseCase: ChangePasswordUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GantiKataSandiUiState())
    val uiState: StateFlow<GantiKataSandiUiState> = _uiState.asStateFlow()

    /** Dipanggil setiap kali field kata sandi lama berubah. Menghapus error aktif. */
    fun onKataKandiLamaChange(value: String) {
        _uiState.update { it.copy(kataKandiLama = value, errorMessage = null) }
    }

    /** Dipanggil setiap kali field kata sandi baru berubah. Menghapus error aktif. */
    fun onKataKandiBaruChange(value: String) {
        _uiState.update { it.copy(kataKandiBaru = value, errorMessage = null) }
    }

    /** Dipanggil setiap kali field konfirmasi kata sandi baru berubah. Menghapus error aktif. */
    fun onKonfirmasiChange(value: String) {
        _uiState.update { it.copy(konfirmasiKataKandiBaru = value, errorMessage = null) }
    }

    /**
     * Dipanggil saat tombol Simpan ditekan.
     *
     * Urutan validasi:
     * 1. Kata sandi baru minimal 8 karakter (R4.3).
     * 2. Konfirmasi kata sandi baru harus cocok dengan kata sandi baru (R4.4).
     * 3. Delegasi ke [ChangePasswordUseCase] untuk re-autentikasi dan pembaruan
     *    kata sandi di Firebase Authentication (R4.1, R4.2).
     */
    fun onSimpanClick() {
        val state = _uiState.value

        // Validasi 1: panjang kata sandi baru (R4.3)
        if (state.kataKandiBaru.length < 8) {
            _uiState.update { it.copy(errorMessage = "Kata sandi minimal 8 karakter") }
            return
        }

        // Validasi 2: konfirmasi harus cocok (R4.4)
        if (state.kataKandiBaru != state.konfirmasiKataKandiBaru) {
            _uiState.update { it.copy(errorMessage = "Konfirmasi kata sandi tidak cocok") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = changePasswordUseCase(state.kataKandiLama, state.kataKandiBaru)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.cause.message)
                    }
                }
                is Result.Loading -> {
                    // Tidak diharapkan dari suspend use case; abaikan.
                }
            }
        }
    }
}
