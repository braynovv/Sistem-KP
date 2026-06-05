package com.sistemkp.app.ui.profil

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.User
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.usecase.auth.LogoutUseCase
import com.sistemkp.domain.usecase.profil.UploadFotoProfilInput
import com.sistemkp.domain.usecase.profil.UploadFotoProfilUseCase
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
 * UI state untuk [ProfilScreen].
 *
 * @param isUploadingFoto Apakah sedang dalam proses unggah foto profil.
 * @param uploadError     Pesan error unggah foto profil, atau null jika tidak ada error.
 * @param isLoggedOut     True setelah logout berhasil; memicu navigasi ke Login.
 */
data class ProfilUiState(
    val isUploadingFoto: Boolean = false,
    val uploadError: String? = null,
    val isLoggedOut: Boolean = false,
)

/**
 * ViewModel untuk [ProfilScreen].
 *
 * Mengelola tampilan profil pengguna, unggah foto profil, dan logout.
 *
 * Requirements: 22.1, 22.2, 22.3, 22.4, 2.1
 */
@HiltViewModel
class ProfilViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val uploadFotoProfilUseCase: UploadFotoProfilUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    /**
     * Pengguna yang sedang terautentikasi, atau null jika tidak ada sesi aktif.
     * Digunakan oleh [ProfilScreen] untuk menampilkan data profil sesuai peran.
     *
     * Requirements: 22.1, 22.2, 22.3
     */
    val currentUser: StateFlow<User?> = authRepository.currentUser
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    private val _uiState = MutableStateFlow(ProfilUiState())

    /** State yang dapat diobservasi oleh [ProfilScreen]. */
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    /**
     * Dipanggil saat pengguna memilih foto profil baru dari file picker.
     *
     * Membaca byte dari URI, lalu memanggil [UploadFotoProfilUseCase].
     *
     * Requirements: 22.4
     */
    fun onFotoProfilPicked(uri: Uri, context: Context) {
        val userId = authRepository.getCurrentUserId() ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingFoto = true, uploadError = null) }

            try {
                // Baca byte dari URI menggunakan ContentResolver
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes == null) {
                    _uiState.update {
                        it.copy(
                            isUploadingFoto = false,
                            uploadError = "Gagal membaca berkas",
                        )
                    }
                    return@launch
                }

                // Tentukan MIME type dari URI
                val mime = context.contentResolver.getType(uri) ?: "image/jpeg"

                val input = UploadFotoProfilInput(
                    userId = userId,
                    bytes = bytes,
                    mime = mime,
                    onProgress = null,
                )

                when (val result = uploadFotoProfilUseCase(input)) {
                    is Result.Success -> {
                        _uiState.update { it.copy(isUploadingFoto = false, uploadError = null) }
                    }
                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                                isUploadingFoto = false,
                                uploadError = result.cause.message,
                            )
                        }
                    }
                    is Result.Loading -> Unit
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isUploadingFoto = false,
                        uploadError = e.message ?: "Terjadi kesalahan saat mengunggah foto",
                    )
                }
            }
        }
    }

    /**
     * Dipanggil saat pengguna menekan tombol Keluar.
     *
     * Memanggil [LogoutUseCase] yang menghapus Token_FCM dan mengakhiri sesi
     * Firebase Auth (R2.1, R2.2, R2.3). Setelah berhasil, menetapkan
     * [ProfilUiState.isLoggedOut] = true untuk memicu navigasi ke Login.
     *
     * Requirements: 2.1, 2.2, 2.3
     */
    fun onLogout() {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.update { it.copy(isLoggedOut = true) }
        }
    }
}
