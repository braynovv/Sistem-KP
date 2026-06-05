package com.sistemkp.app.ui.mahasiswa

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.BerkasRepository
import com.sistemkp.domain.onSuccess
import com.sistemkp.domain.onError
import com.sistemkp.domain.usecase.berkas.ReplaceBerkasInput
import com.sistemkp.domain.usecase.berkas.ReplaceBerkasUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state untuk [UploadBerkasPenggantiScreen].
 *
 * @param isLoading     True saat proses unggah sedang berlangsung.
 * @param errorMessage  Pesan error jika unggah gagal, atau null jika tidak ada error.
 * @param isSuccess     True jika unggah berhasil; memicu navigasi kembali.
 * @param selectedFileName Nama file yang dipilih pengguna, atau null jika belum ada.
 */
data class UploadBerkasPenggantiUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val selectedFileName: String? = null,
)

/**
 * ViewModel untuk [UploadBerkasPenggantiScreen].
 *
 * Mengelola alur penggantian berkas lampiran KP:
 * 1. Pengguna memilih file baru via [onFilePicked].
 * 2. Pengguna menekan tombol Unggah yang memanggil [uploadBerkasPengganti].
 * 3. [ReplaceBerkasUseCase] menghapus berkas lama, mengunggah berkas baru,
 *    dan mereset status verifikasi ke MENUNGGU (R7.7).
 *
 * Requirements: 7.7, 8.3, 8.4, 8.5
 */
@HiltViewModel
class UploadBerkasPenggantiViewModel @Inject constructor(
    private val replaceBerkasUseCase: ReplaceBerkasUseCase,
    private val berkasRepository: BerkasRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadBerkasPenggantiUiState())

    /**
     * UI state yang diekspos ke [UploadBerkasPenggantiScreen].
     */
    val uiState: StateFlow<UploadBerkasPenggantiUiState> = _uiState.asStateFlow()

    // Berkas yang sedang ditampilkan (dimuat dari repository)
    private var currentBerkas: BerkasMetadata? = null

    // Bytes file yang dipilih pengguna
    private var selectedFileBytes: ByteArray? = null
    private var selectedFileMime: String? = null

    /**
     * Memuat metadata berkas yang akan diganti berdasarkan [berkasId].
     * Dipanggil saat layar pertama kali ditampilkan.
     */
    fun loadBerkas(berkasId: String) {
        viewModelScope.launch {
            berkasRepository.getBerkasById(berkasId)
                .onSuccess { metadata -> currentBerkas = metadata }
                .onError { error ->
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
        }
    }

    /**
     * Dipanggil saat pengguna memilih file dari penyimpanan perangkat.
     *
     * Membaca bytes dari [uri] menggunakan [context] dan menyimpannya
     * untuk digunakan saat [uploadBerkasPengganti] dipanggil.
     *
     * @param uri     URI file yang dipilih dari system file picker.
     * @param context Context Android untuk membaca konten URI.
     */
    fun onFilePicked(uri: Uri, context: Context) {
        viewModelScope.launch {
            try {
                val contentResolver = context.contentResolver
                val mime = contentResolver.getType(uri) ?: "application/octet-stream"
                val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@launch

                val fileName = resolveFileName(uri, context)

                selectedFileBytes = bytes
                selectedFileMime = mime
                _uiState.update {
                    it.copy(
                        selectedFileName = fileName,
                        errorMessage = null,
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "Gagal membaca file: ${e.message}")
                }
            }
        }
    }

    /**
     * Mengunggah berkas pengganti menggunakan [ReplaceBerkasUseCase].
     *
     * Prasyarat: [onFilePicked] sudah dipanggil dan [currentBerkas] sudah dimuat.
     * Setelah berhasil, [uiState.isSuccess] menjadi true dan layar akan
     * menavigasi kembali via [LaunchedEffect] di [UploadBerkasPenggantiScreen].
     *
     * Requirements: 7.7
     */
    fun uploadBerkasPengganti() {
        val berkas = currentBerkas ?: run {
            _uiState.update { it.copy(errorMessage = "Data berkas tidak tersedia") }
            return
        }
        val bytes = selectedFileBytes ?: run {
            _uiState.update { it.copy(errorMessage = "Pilih file terlebih dahulu") }
            return
        }
        val mime = selectedFileMime ?: "application/octet-stream"
        val ownerId = authRepository.getCurrentUserId() ?: run {
            _uiState.update { it.copy(errorMessage = "Sesi tidak valid, silakan login ulang") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val input = ReplaceBerkasInput(
                existingBerkasId = berkas.id,
                existingStoragePath = berkas.storagePath,
                permohonanId = berkas.permohonanId,
                ownerId = ownerId,
                kategori = berkas.kategori,
                bytes = bytes,
                mime = mime,
            )

            replaceBerkasUseCase(input)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                .onError { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message)
                    }
                }
        }
    }

    /**
     * Menghapus pesan error dari UI state.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /**
     * Mencoba mendapatkan nama file yang dapat dibaca manusia dari [uri].
     * Fallback ke nama path terakhir jika query cursor gagal.
     */
    private fun resolveFileName(uri: Uri, context: Context): String {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                cursor.moveToFirst()
                if (nameIndex >= 0) cursor.getString(nameIndex) else null
            } ?: uri.lastPathSegment ?: "berkas"
        } catch (e: Exception) {
            uri.lastPathSegment ?: "berkas"
        }
    }
}
