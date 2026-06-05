package com.sistemkp.app.ui.koordinator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.DosenRepository
import com.sistemkp.domain.usecase.plotting.SavePlottingInput
import com.sistemkp.domain.usecase.plotting.SavePlottingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state untuk [PlottingDosbingScreen].
 *
 * Requirements: 11.2, 11.3, 11.4, 11.5, 11.6, 21.6
 */
data class PlottingDosbingUiState(
    val dosbingUtamaId: String = "",
    val dosbingPendampingId: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
)

/**
 * ViewModel untuk [PlottingDosbingScreen].
 *
 * Mengelola pemilihan Dosen Pembimbing Utama dan Pendamping, validasi,
 * dan penyimpanan keputusan plotting melalui [SavePlottingUseCase].
 *
 * Requirements: 11.2, 11.3, 11.4, 11.5, 11.6, 21.6
 */
@HiltViewModel
class PlottingDosbingViewModel @Inject constructor(
    private val dosenRepository: DosenRepository,
    private val savePlottingUseCase: SavePlottingUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    /**
     * Daftar Dosen aktif yang tersedia untuk dipilih sebagai Dosbing.
     * Filter aktif == true dilakukan oleh repository (R21.6).
     */
    val dosenAktifList: StateFlow<List<Dosen>> = dosenRepository
        .observeDosenAktif()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val _uiState = MutableStateFlow(PlottingDosbingUiState())
    val uiState: StateFlow<PlottingDosbingUiState> = _uiState.asStateFlow()

    /**
     * Memperbarui pilihan Dosen Pembimbing Utama dan menghapus pesan error.
     */
    fun onDosbingUtamaSelected(dosenId: String) {
        _uiState.update { it.copy(dosbingUtamaId = dosenId, errorMessage = null) }
    }

    /**
     * Memperbarui pilihan Dosen Pembimbing Pendamping dan menghapus pesan error.
     */
    fun onDosbingPendampingSelected(dosenId: String) {
        _uiState.update { it.copy(dosbingPendampingId = dosenId, errorMessage = null) }
    }

    /**
     * Memvalidasi pilihan dan menyimpan keputusan plotting.
     *
     * Validasi:
     * 1. Dosbing Utama ≠ Dosbing Pendamping (R11.5)
     * 2. Keduanya tidak boleh kosong (R11.3)
     * 3. Memanggil [SavePlottingUseCase] dengan data yang valid
     *
     * @param permohonanId ID permohonan KP yang akan diplotting.
     */
    fun onSimpanClick(permohonanId: String) {
        val state = _uiState.value

        // Validasi keduanya tidak kosong
        if (state.dosbingUtamaId.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Dosen Pembimbing Utama harus dipilih") }
            return
        }
        if (state.dosbingPendampingId.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Dosen Pembimbing Pendamping harus dipilih") }
            return
        }

        // Validasi Dosbing Utama ≠ Dosbing Pendamping (R11.5)
        if (state.dosbingUtamaId == state.dosbingPendampingId) {
            _uiState.update {
                it.copy(errorMessage = "Dosen Pembimbing Utama dan Pendamping harus berbeda")
            }
            return
        }

        val koordinatorId = authRepository.getCurrentUserId() ?: return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = savePlottingUseCase(
                SavePlottingInput(
                    permohonanId = permohonanId,
                    dosbingUtamaId = state.dosbingUtamaId,
                    dosbingPendampingId = state.dosbingPendampingId,
                    koordinatorId = koordinatorId,
                )
            )
            when (result) {
                is Result.Success -> _uiState.update {
                    it.copy(isLoading = false, isSuccess = true)
                }
                is Result.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.cause.message)
                }
                Result.Loading -> Unit
            }
        }
    }
}
