package com.sistemkp.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.repository.UserRepository
import com.sistemkp.domain.usecase.akun.DeactivateDosenUseCase
import com.sistemkp.domain.usecase.akun.EditDosenInput
import com.sistemkp.domain.usecase.akun.EditDosenUseCase
import com.sistemkp.domain.usecase.akun.ResetPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state untuk [EditDosenScreen].
 */
data class EditDosenUiState(
    val nip: String = "",
    val nama: String = "",
    val programStudi: String = "",
    val email: String = "",
    val kuotaBimbingan: String = "",
    val isKoordinator: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val showNonaktifkanDialog: Boolean = false,
)

/**
 * ViewModel untuk [EditDosenScreen].
 *
 * Memuat data Dosen berdasarkan UID, mengelola form edit,
 * reset password, dan penonaktifan akun dengan validasi
 * [DeactivateDosenUseCase] (cek apakah Dosen sedang membimbing).
 *
 * Requirements: 21.1, 21.2, 21.3, 21.4, 21.5
 */
@HiltViewModel
class EditDosenViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val editDosenUseCase: EditDosenUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val deactivateDosenUseCase: DeactivateDosenUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditDosenUiState())

    /** State yang dapat diobservasi oleh [EditDosenScreen]. */
    val uiState: StateFlow<EditDosenUiState> = _uiState.asStateFlow()

    private var currentUid: String = ""

    /**
     * Memuat data Dosen berdasarkan UID dan mengisi form.
     *
     * Requirement 21.1
     */
    fun loadDosen(uid: String) {
        currentUid = uid
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = userRepository.getUserById(uid)) {
                is Result.Success -> {
                    val dosen = result.value as? Dosen
                    if (dosen != null) {
                        _uiState.update {
                            it.copy(
                                nip = dosen.nip,
                                nama = dosen.nama,
                                programStudi = dosen.programStudi,
                                email = dosen.email,
                                kuotaBimbingan = dosen.kuotaBimbinganMaks.toString(),
                                isKoordinator = dosen.isKoordinator,
                                isLoading = false,
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Akun Dosen tidak ditemukan",
                            )
                        }
                    }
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

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, errorMessage = null) }
    }

    fun onProgramStudiChange(value: String) {
        _uiState.update { it.copy(programStudi = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onKuotaBimbinganChange(value: String) {
        _uiState.update { it.copy(kuotaBimbingan = value, errorMessage = null) }
    }

    fun onIsKoordinatorChange(value: Boolean) {
        _uiState.update { it.copy(isKoordinator = value) }
    }

    /**
     * Menyimpan perubahan data Dosen.
     *
     * Requirements: 21.1, 21.2
     */
    fun onSimpanClick() {
        val state = _uiState.value

        val kuota = state.kuotaBimbingan.trim().toIntOrNull()
        if (kuota == null || kuota < 1) {
            _uiState.update { it.copy(errorMessage = "Kuota bimbingan minimal 1") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val input = EditDosenInput(
                uid = currentUid,
                nama = state.nama.trim(),
                programStudi = state.programStudi.trim(),
                email = state.email.trim(),
                kuotaBimbingan = kuota,
                isKoordinator = state.isKoordinator,
            )

            when (val result = editDosenUseCase(input)) {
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

    /**
     * Memicu pengiriman email reset password ke email Dosen.
     *
     * Requirement 21.3
     */
    fun onResetPasswordClick() {
        val email = _uiState.value.email
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = resetPasswordUseCase(email)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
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

    /** Menampilkan dialog konfirmasi penonaktifan. */
    fun onShowNonaktifkanDialog() {
        _uiState.update { it.copy(showNonaktifkanDialog = true) }
    }

    /** Menutup dialog konfirmasi penonaktifan. */
    fun onDismissNonaktifkanDialog() {
        _uiState.update { it.copy(showNonaktifkanDialog = false) }
    }

    /**
     * Menonaktifkan akun Dosen setelah konfirmasi dialog.
     *
     * [DeactivateDosenUseCase] memvalidasi secara internal apakah Dosen
     * sedang membimbing KP aktif (R21.5). Jika ya, error ditampilkan
     * sebagai pesan (bukan dialog) sesuai spesifikasi task 14.7.
     *
     * Requirements: 21.4, 21.5
     */
    fun onNonaktifkanClick() {
        _uiState.update { it.copy(showNonaktifkanDialog = false) }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = deactivateDosenUseCase(currentUid)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is Result.Error -> {
                    // Error ditampilkan sebagai pesan, bukan dialog (R21.5)
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.cause.message)
                    }
                }
                is Result.Loading -> Unit
            }
        }
    }
}
