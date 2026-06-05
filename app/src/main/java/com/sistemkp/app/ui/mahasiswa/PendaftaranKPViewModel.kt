package com.sistemkp.app.ui.mahasiswa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sistemkp.domain.Result
import com.sistemkp.domain.model.JenisKP
import com.sistemkp.domain.repository.AuthRepository
import com.sistemkp.domain.repository.PermohonanRepository
import com.sistemkp.domain.usecase.permohonan.SubmitPendaftaranKPInput
import com.sistemkp.domain.usecase.permohonan.SubmitPendaftaranKPUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import javax.inject.Inject

/**
 * UI state untuk [PendaftaranKPScreen].
 *
 * [isSedangBerlangsung] diisi saat init — jika `true`, layar menampilkan
 * konten "Pendaftaran sedang berlangsung" dan menonaktifkan form baru (R6.5).
 *
 * Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7
 */
data class PendaftaranKPUiState(
    val namaMitra: String = "",
    val alamatMitra: String = "",
    val jenisKP: JenisKP = JenisKP.REGULER,
    val periodeMultai: LocalDate? = null,
    val periodeSelesai: LocalDate? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    /** Gate: ada permohonan aktif (status bukan DITOLAK/SELESAI). R6.5 */
    val isSedangBerlangsung: Boolean = false,
)

/**
 * ViewModel untuk [PendaftaranKPScreen].
 *
 * Pada init, memeriksa apakah Mahasiswa sudah memiliki permohonan KP aktif
 * melalui [PermohonanRepository.getActivePermohonan]. Jika ada, menetapkan
 * [PendaftaranKPUiState.isSedangBerlangsung] = true sehingga UI menampilkan
 * layar "Pendaftaran sedang berlangsung" (R6.5).
 *
 * [onSubmit] memanggil [SubmitPendaftaranKPUseCase] dengan data form saat ini.
 * Jika berhasil, [PendaftaranKPUiState.isSuccess] diset true agar UI bernavigasi.
 *
 * Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7
 */
@HiltViewModel
class PendaftaranKPViewModel @Inject constructor(
    private val submitPendaftaranKPUseCase: SubmitPendaftaranKPUseCase,
    private val permohonanRepository: PermohonanRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PendaftaranKPUiState())

    /** State yang dapat diobservasi oleh [PendaftaranKPScreen]. */
    val uiState: StateFlow<PendaftaranKPUiState> = _uiState.asStateFlow()

    init {
        checkActivePermohonan()
    }

    /**
     * Memeriksa apakah Mahasiswa sudah memiliki permohonan KP aktif.
     * Jika ada, menetapkan [PendaftaranKPUiState.isSedangBerlangsung] = true (R6.5).
     */
    private fun checkActivePermohonan() {
        val currentUserId = authRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            when (val result = permohonanRepository.getActivePermohonan(currentUserId)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isSedangBerlangsung = result.value != null) }
                }
                is Result.Error -> {
                    // Gagal cek — biarkan form tampil; use case akan menolak submit jika ada aktif
                }
                is Result.Loading -> Unit
            }
        }
    }

    // -------------------------------------------------------------------------
    // Field update functions
    // -------------------------------------------------------------------------

    /** Dipanggil setiap kali nilai field Nama Mitra berubah. R6.1, R6.3 */
    fun onNamaMitraChange(value: String) {
        _uiState.update { it.copy(namaMitra = value, errorMessage = null) }
    }

    /** Dipanggil setiap kali nilai field Alamat Mitra berubah. R6.1, R6.3 */
    fun onAlamatMitraChange(value: String) {
        _uiState.update { it.copy(alamatMitra = value, errorMessage = null) }
    }

    /** Dipanggil saat Mahasiswa memilih Jenis KP dari dropdown. R6.1, R6.7 */
    fun onJenisKPChange(value: JenisKP) {
        _uiState.update { it.copy(jenisKP = value, errorMessage = null) }
    }

    /** Dipanggil saat Mahasiswa memilih tanggal mulai periode. R6.1, R6.4 */
    fun onPeriodeMultaiChange(value: LocalDate?) {
        _uiState.update { it.copy(periodeMultai = value, errorMessage = null) }
    }

    /** Dipanggil saat Mahasiswa memilih tanggal selesai periode. R6.1, R6.4 */
    fun onPeriodeSelesaiChange(value: LocalDate?) {
        _uiState.update { it.copy(periodeSelesai = value, errorMessage = null) }
    }

    // -------------------------------------------------------------------------
    // Submit
    // -------------------------------------------------------------------------

    /**
     * Tombol "Daftar KP" diaktifkan hanya jika semua field wajib terisi
     * dan tidak sedang loading. R6.3
     */
    val isSubmitEnabled: Boolean
        get() = with(_uiState.value) {
            namaMitra.isNotBlank() &&
                alamatMitra.isNotBlank() &&
                periodeMultai != null &&
                periodeSelesai != null &&
                !isLoading
        }

    /**
     * Dipanggil saat tombol "Daftar KP" ditekan.
     *
     * Alur:
     * 1. Set [PendaftaranKPUiState.isLoading] = true.
     * 2. Panggil [SubmitPendaftaranKPUseCase] dengan data form saat ini.
     * 3. Jika sukses, set [PendaftaranKPUiState.isSuccess] = true.
     * 4. Jika gagal, set [PendaftaranKPUiState.errorMessage] = pesan error.
     *
     * Requirements: 6.2, 6.3, 6.4, 6.5, 6.6, 6.7
     */
    fun onSubmit() {
        val state = _uiState.value
        if (!isSubmitEnabled) return

        val currentUserId = authRepository.getCurrentUserId() ?: run {
            _uiState.update { it.copy(errorMessage = "Sesi tidak ditemukan, silakan login ulang") }
            return
        }

        val mulai = state.periodeMultai ?: return
        val selesai = state.periodeSelesai ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val input = SubmitPendaftaranKPInput(
                mahasiswaId = currentUserId,
                namaMitra = state.namaMitra.trim(),
                alamatMitra = state.alamatMitra.trim(),
                jenisKP = state.jenisKP,
                periodeMultai = mulai,
                periodeSelesai = selesai,
            )

            when (val result = submitPendaftaranKPUseCase(input)) {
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
     * Dipanggil oleh [PendaftaranKPScreen] setelah navigasi sukses dilakukan,
     * agar [PendaftaranKPUiState.isSuccess] direset dan tidak memicu navigasi ulang.
     */
    fun onSuccessNavigated() {
        _uiState.update { it.copy(isSuccess = false) }
    }
}
