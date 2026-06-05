package com.sistemkp.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.sistemkp.domain.Result
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.usecase.auth.LoginUseCase
import com.sistemkp.domain.usecase.auth.RoleDestination
import com.sistemkp.domain.usecase.auth.RoleRouter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * UI state untuk [LoginScreen].
 *
 * Requirements: 1.1, 1.2, 1.3, 1.4, 1.5
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: RoleDestination? = null,
)

/**
 * ViewModel untuk [LoginScreen].
 *
 * Mengelola state form login, validasi input, dan pemanggilan [LoginUseCase].
 * Setelah login berhasil, [LoginUiState.loginSuccess] diisi dengan
 * [RoleDestination] yang sesuai peran pengguna agar UI dapat bernavigasi.
 * FCM token diambil dan disimpan ke Firestore setelah login sukses (R1.5, R12.6).
 *
 * Requirements: 1.1, 1.2, 1.3, 1.4, 1.5
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())

    /** State yang dapat diobservasi oleh [LoginScreen]. */
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    /**
     * Tombol Login diaktifkan hanya jika email dan password tidak kosong
     * dan tidak sedang loading.
     *
     * Requirement 1.4
     */
    val isLoginEnabled: Boolean
        get() = _uiState.value.email.isNotBlank() &&
                _uiState.value.password.isNotBlank() &&
                !_uiState.value.isLoading

    /**
     * Dipanggil setiap kali nilai field email berubah.
     * Membersihkan pesan error yang mungkin masih tampil.
     *
     * Requirement 1.3, 1.4
     */
    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    /**
     * Dipanggil setiap kali nilai field password berubah.
     * Membersihkan pesan error yang mungkin masih tampil.
     *
     * Requirement 1.4
     */
    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    /**
     * Dipanggil saat tombol "Masuk" ditekan.
     *
     * Alur:
     * 1. Set [LoginUiState.isLoading] = true.
     * 2. Panggil [LoginUseCase] dengan email dan password saat ini.
     * 3. Jika sukses, set [LoginUiState.loginSuccess] = [RoleRouter.route].
     * 4. Jika gagal, set [LoginUiState.errorMessage] = pesan error.
     *
     * Requirements: 1.1, 1.2, 1.3, 1.5
     */
    fun onLoginClick() {
        val currentState = _uiState.value
        if (!isLoginEnabled) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = loginUseCase(currentState.email, currentState.password)) {
                is Result.Success -> {
                    val destination = RoleRouter.route(result.value)
                    // Ambil dan simpan FCM token setelah login berhasil (R1.5, R12.6)
                    val uid = result.value.id
                    try {
                        val token = FirebaseMessaging.getInstance().token.await()
                        authRepository.saveFcmToken(uid, token)
                    } catch (e: Exception) {
                        // Kegagalan pengambilan FCM token bersifat non-fatal — log dan lanjutkan
                    }
                    _uiState.update {
                        it.copy(isLoading = false, loginSuccess = destination)
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.cause.message)
                    }
                }
                is Result.Loading -> {
                    // Tidak diharapkan dari use case; abaikan.
                }
            }
        }
    }

    /**
     * Dipanggil oleh [LoginScreen] setelah navigasi berhasil dilakukan,
     * agar state [LoginUiState.loginSuccess] direset dan tidak memicu
     * navigasi ulang saat recomposition.
     */
    fun onLoginNavigated() {
        _uiState.update { it.copy(loginSuccess = null) }
    }
}
