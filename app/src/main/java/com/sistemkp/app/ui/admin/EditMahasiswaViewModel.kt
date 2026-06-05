package com.sistemkp.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.repository.UserRepository
import com.sistemkp.domain.usecase.akun.DeactivateMahasiswaUseCase
import com.sistemkp.domain.usecase.akun.EditMahasiswaInput
import com.sistemkp.domain.usecase.akun.EditMahasiswaUseCase
import com.sistemkp.domain.usecase.akun.ResetPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state untuk [EditMahasiswaScreen].
 */
data class EditMahasiswaUiState(
    val nim: String = "",
    val nama: String = "",
    val programStudi: String = "",
    val email: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val showNonaktifkanDialog: Boolean = false,
)

/**
 * ViewModel untuk [EditMahasiswaScreen].
 *
 * Memuat data Mahasiswa berdasarkan UID, mengelola form edit,
 * reset password, dan penonaktifan akun.
 *
 * Requirements: 20.1, 20.2, 20.3, 20.4, 20.5
 */
@HiltViewModel
class EditMahasiswaViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val editMahasiswaUseCase: EditMahasiswaUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val deactivateMahasiswaUseCase: DeactivateMahasiswaUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditMahasiswaUiState())

    /** State yang dapat diobservasi oleh [EditMahasiswaScreen]. */
    val uiState: StateFlow<EditMahasiswaUiState> = _uiState.asStateFlow()

    private var currentUid: String = ""

    /**
     * Memuat data Mahasiswa berdasarkan UID dan mengisi form.
     *
     * Requirement 20.1
     */
    fun loadMahasiswa(uid: String) {
        currentUid = uid
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = userRepository.getUserById(uid)) {
                is Result.Success -> {
                    val mahasiswa = result.value as? Mahasiswa
                    if (mahasiswa != null) {
                        _uiState.update {
                            it.copy(
                                nim = mahasiswa.nim,
                                nama = mahasiswa.nama,
                                programStudi = mahasiswa.programStudi,
                                email = mahasiswa.email,
                                isLoading = false,
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Akun Mahasiswa tidak ditemukan",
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

    /**
     * Menyimpan perubahan data Mahasiswa.
     *
     * Requirements: 20.1, 20.2
     */
    fun onSimpanClick() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val input = EditMahasiswaInput(
                uid = currentUid,
                nama = state.nama.trim(),
                programStudi = state.programStudi.trim(),
                email = state.email.trim(),
            )

            when (val result = editMahasiswaUseCase(input)) {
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
     * Memicu pengiriman email reset password ke email Mahasiswa.
     *
     * Requirement 20.3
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
     * Menonaktifkan akun Mahasiswa setelah konfirmasi dialog.
     *
     * Requirements: 20.4, 20.5
     */
    fun onNonaktifkanClick() {
        _uiState.update { it.copy(showNonaktifkanDialog = false) }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = deactivateMahasiswaUseCase(currentUid)) {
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
