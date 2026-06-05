package com.sistemkp.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.AppError
import com.sistemkp.domain.Result
import com.sistemkp.domain.usecase.auth.RequestResetPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for [LupaKataSandiScreen].
 *
 * @param email         Current value of the email input field.
 * @param isLoading     Whether a reset-email request is in flight.
 * @param errorMessage  Validation or network error to display, or null if none.
 * @param isEmailSent   True once the reset email has been successfully triggered;
 *                      drives the transition from form state to confirmation state.
 *
 * Requirements: 3.1, 3.2, 3.3, 3.4
 */
data class LupaKataSandiUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isEmailSent: Boolean = false,
)

/**
 * ViewModel for the Lupa Kata Sandi (Forgot Password) screen.
 *
 * Handles two states:
 * - **Form state** (`isEmailSent == false`): user enters their email and taps
 *   "Kirim Email Reset". On success the state transitions to confirmation state.
 * - **Confirmation state** (`isEmailSent == true`): shows a success message and
 *   a "Kembali ke Login" button.
 *
 * Requirements: 3.1, 3.2, 3.3, 3.4
 */
@HiltViewModel
class LupaKataSandiViewModel @Inject constructor(
    private val requestResetPasswordUseCase: RequestResetPasswordUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LupaKataSandiUiState())
    val uiState: StateFlow<LupaKataSandiUiState> = _uiState.asStateFlow()

    /**
     * Called whenever the user edits the email field.
     * Clears any existing error so stale messages don't persist while typing.
     *
     * Requirements: 3.1
     */
    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    /**
     * Called when the user taps "Kirim Email Reset".
     *
     * Delegates to [RequestResetPasswordUseCase] which validates the email
     * format and calls [AuthRepository.sendPasswordResetEmail].
     *
     * - On success: sets [LupaKataSandiUiState.isEmailSent] to `true` (R3.3).
     * - On [AppError.Validation]: shows the validation message (R3.2 — format
     *   check; the use case also surfaces "Email tidak ditemukan" from the
     *   repository when the email is not registered).
     * - On any other error: shows a generic error message.
     *
     * Requirements: 3.1, 3.2, 3.3
     */
    fun onKirimClick() {
        val email = _uiState.value.email.trim()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            when (val result = requestResetPasswordUseCase(email)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, isEmailSent = true) }
                }
                is Result.Error -> {
                    val message = when (val error = result.cause) {
                        is AppError.Validation -> error.message
                        is AppError.Auth.AccountDeactivated ->
                            "Akun Anda telah dinonaktifkan, silakan hubungi Admin"
                        is AppError.Network -> "Gagal terhubung ke server, periksa koneksi internet Anda"
                        else -> "Terjadi kesalahan, silakan coba lagi"
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = message) }
                }
                is Result.Loading -> { /* Handled by initial state update */ }
            }
        }
    }
}
