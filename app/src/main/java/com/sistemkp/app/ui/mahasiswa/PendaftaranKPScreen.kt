package com.sistemkp.app.ui.mahasiswa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpButton
import com.sistemkp.app.designsystem.components.KpOutlinedButton
import com.sistemkp.app.designsystem.components.KpTextField
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.JenisKP
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/**
 * Layar Pendaftaran KP untuk Mahasiswa.
 *
 * Menampilkan dua kondisi berdasarkan [PendaftaranKPUiState.isSedangBerlangsung]:
 * - `true`  → [SedangBerlangsungContent]: informasi bahwa pendaftaran sedang berlangsung (R6.5).
 * - `false` → Form pendaftaran KP lengkap (R6.1, R6.2, R6.3, R6.4, R6.7).
 *
 * @param onSuccess       Callback dipanggil setelah submit berhasil (navigasi ke Status).
 * @param onNavigateUp    Callback dipanggil saat tombol kembali ditekan.
 * @param onViewStatus    Callback dipanggil saat tombol "Lihat Status" ditekan pada layar berlangsung.
 * @param viewModel       [PendaftaranKPViewModel] yang disediakan oleh Hilt.
 *
 * Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7
 */
@Composable
fun PendaftaranKPScreen(
    onSuccess: () -> Unit,
    onNavigateUp: () -> Unit,
    onViewStatus: () -> Unit = {},
    viewModel: PendaftaranKPViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Navigasi ke Status setelah submit berhasil (R6.2)
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onSuccess()
            viewModel.onSuccessNavigated()
        }
    }

    if (uiState.isSedangBerlangsung) {
        // R6.5 — tampilkan layar "Pendaftaran sedang berlangsung"
        SedangBerlangsungContent(
            onNavigateUp = onNavigateUp,
            onViewStatus = onViewStatus,
        )
    } else {
        // R6.1 — tampilkan form pendaftaran
        PendaftaranKPFormContent(
            uiState = uiState,
            onNavigateUp = onNavigateUp,
            onNamaMitraChange = viewModel::onNamaMitraChange,
            onAlamatMitraChange = viewModel::onAlamatMitraChange,
            onJenisKPChange = viewModel::onJenisKPChange,
            onPeriodeMultaiChange = viewModel::onPeriodeMultaiChange,
            onPeriodeSelesaiChange = viewModel::onPeriodeSelesaiChange,
            isSubmitEnabled = viewModel.isSubmitEnabled,
            onSubmit = viewModel::onSubmit,
        )
    }
}

// =============================================================================
// Sedang Berlangsung Content (R6.5)
// =============================================================================

/**
 * Konten yang ditampilkan ketika Mahasiswa sudah memiliki permohonan KP aktif.
 *
 * Menampilkan pesan informatif dan tombol untuk melihat status permohonan.
 * Form pendaftaran baru dinonaktifkan selama kondisi ini berlaku (R6.5).
 *
 * Requirements: 6.5
 */
@Composable
private fun SedangBerlangsungContent(
    onNavigateUp: () -> Unit,
    onViewStatus: () -> Unit,
) {
    val spacing = MaterialTheme.spacing

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Pendaftaran KP",
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = spacing.l),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.l),
            ) {
                Text(
                    text = "Pendaftaran KP Anda sedang berlangsung",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = "Anda sudah memiliki permohonan KP yang aktif. " +
                        "Pantau status permohonan Anda melalui halaman Status Pendaftaran.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(spacing.s))

                KpButton(
                    text = "Lihat Status Pendaftaran",
                    onClick = onViewStatus,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

// =============================================================================
// Form Content (R6.1)
// =============================================================================

/**
 * Form pendaftaran KP lengkap.
 *
 * Berisi:
 * - KpTextField untuk Nama Mitra (R6.1, R6.3)
 * - KpTextField untuk Alamat Mitra (R6.1, R6.3)
 * - ExposedDropdownMenuBox untuk Jenis KP: REGULER / KONVERSI (R6.1, R6.7)
 * - Date picker untuk Periode Mulai (R6.1, R6.4)
 * - Date picker untuk Periode Selesai (R6.1, R6.4)
 * - Daftar berkas wajib yang harus diunggah (R6.1)
 * - KpButton "Daftar KP" — disabled jika field kosong atau loading (R6.3)
 * - Pesan error (R6.4)
 *
 * Requirements: 6.1, 6.2, 6.3, 6.4, 6.7
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PendaftaranKPFormContent(
    uiState: PendaftaranKPUiState,
    onNavigateUp: () -> Unit,
    onNamaMitraChange: (String) -> Unit,
    onAlamatMitraChange: (String) -> Unit,
    onJenisKPChange: (JenisKP) -> Unit,
    onPeriodeMultaiChange: (LocalDate?) -> Unit,
    onPeriodeSelesaiChange: (LocalDate?) -> Unit,
    isSubmitEnabled: Boolean,
    onSubmit: () -> Unit,
) {
    val spacing = MaterialTheme.spacing

    // State untuk dropdown Jenis KP
    var jenisKPExpanded by remember { mutableStateOf(false) }

    // State untuk dialog date picker
    var showDatePickerMultai by remember { mutableStateOf(false) }
    var showDatePickerSelesai by remember { mutableStateOf(false) }

    // Date picker states (Material 3)
    val datePickerStateMultai = rememberDatePickerState(
        initialSelectedDateMillis = uiState.periodeMultai?.toEpochMillis(),
    )
    val datePickerStateSelesai = rememberDatePickerState(
        initialSelectedDateMillis = uiState.periodeSelesai?.toEpochMillis(),
    )

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Pendaftaran KP",
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.l, vertical = spacing.xl),
        ) {

            // ----------------------------------------------------------------
            // Nama Mitra (R6.1, R6.3)
            // ----------------------------------------------------------------
            KpTextField(
                value = uiState.namaMitra,
                onValueChange = onNamaMitraChange,
                label = "Nama Mitra Industri",
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(spacing.l))

            // ----------------------------------------------------------------
            // Alamat Mitra (R6.1, R6.3)
            // ----------------------------------------------------------------
            KpTextField(
                value = uiState.alamatMitra,
                onValueChange = onAlamatMitraChange,
                label = "Alamat Mitra",
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(spacing.l))

            // ----------------------------------------------------------------
            // Jenis KP Dropdown (R6.1, R6.7)
            // ----------------------------------------------------------------
            ExposedDropdownMenuBox(
                expanded = jenisKPExpanded,
                onExpandedChange = { jenisKPExpanded = it },
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = uiState.jenisKP.toDisplayName(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Jenis KP") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = jenisKPExpanded)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    enabled = !uiState.isLoading,
                )
                ExposedDropdownMenu(
                    expanded = jenisKPExpanded,
                    onDismissRequest = { jenisKPExpanded = false },
                ) {
                    JenisKP.entries.forEach { jenis ->
                        DropdownMenuItem(
                            text = { Text(jenis.toDisplayName()) },
                            onClick = {
                                onJenisKPChange(jenis)
                                jenisKPExpanded = false
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.l))

            // ----------------------------------------------------------------
            // Periode Mulai (R6.1, R6.4)
            // ----------------------------------------------------------------
            OutlinedTextField(
                value = uiState.periodeMultai?.formatDisplay() ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Tanggal Mulai KP") },
                placeholder = { Text("Pilih tanggal") },
                trailingIcon = {
                    IconButton(
                        onClick = { showDatePickerMultai = true },
                        enabled = !uiState.isLoading,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Pilih tanggal mulai",
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(spacing.l))

            // ----------------------------------------------------------------
            // Periode Selesai (R6.1, R6.4)
            // ----------------------------------------------------------------
            OutlinedTextField(
                value = uiState.periodeSelesai?.formatDisplay() ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Tanggal Selesai KP") },
                placeholder = { Text("Pilih tanggal") },
                trailingIcon = {
                    IconButton(
                        onClick = { showDatePickerSelesai = true },
                        enabled = !uiState.isLoading,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Pilih tanggal selesai",
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(spacing.l))

            // ----------------------------------------------------------------
            // Daftar Berkas Wajib (R6.1)
            // ----------------------------------------------------------------
            BerkasWajibSection()

            Spacer(modifier = Modifier.height(spacing.xl))

            // ----------------------------------------------------------------
            // Tombol Daftar KP (R6.2, R6.3)
            // ----------------------------------------------------------------
            KpButton(
                text = "Daftar KP",
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                enabled = isSubmitEnabled,
                isLoading = uiState.isLoading,
            )

            // ----------------------------------------------------------------
            // Pesan error (R6.4)
            // ----------------------------------------------------------------
            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(spacing.s))
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // Date Picker Dialog — Periode Mulai
    // -------------------------------------------------------------------------
    if (showDatePickerMultai) {
        DatePickerDialog(
            onDismissRequest = { showDatePickerMultai = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerStateMultai.selectedDateMillis
                        onPeriodeMultaiChange(millis?.toLocalDate())
                        showDatePickerMultai = false
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerMultai = false }) {
                    Text("Batal")
                }
            },
        ) {
            DatePicker(state = datePickerStateMultai)
        }
    }

    // -------------------------------------------------------------------------
    // Date Picker Dialog — Periode Selesai
    // -------------------------------------------------------------------------
    if (showDatePickerSelesai) {
        DatePickerDialog(
            onDismissRequest = { showDatePickerSelesai = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerStateSelesai.selectedDateMillis
                        onPeriodeSelesaiChange(millis?.toLocalDate())
                        showDatePickerSelesai = false
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerSelesai = false }) {
                    Text("Batal")
                }
            },
        ) {
            DatePicker(state = datePickerStateSelesai)
        }
    }
}

// =============================================================================
// Berkas Wajib Section (R6.1)
// =============================================================================

/**
 * Menampilkan daftar berkas lampiran yang wajib diunggah oleh Mahasiswa.
 *
 * Berkas wajib sesuai [KategoriBerkas]: Surat Persetujuan Mitra, Transkrip Nilai, KTM.
 * Komponen ini bersifat informatif — upload berkas dilakukan di layar terpisah
 * setelah permohonan berhasil dibuat.
 *
 * Requirements: 6.1
 */
@Composable
private fun BerkasWajibSection() {
    val spacing = MaterialTheme.spacing

    val berkasWajib = listOf(
        "Surat Persetujuan Mitra",
        "Transkrip Nilai",
        "Kartu Tanda Mahasiswa (KTM)",
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Berkas Wajib",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(spacing.s))

        Text(
            text = "Berkas berikut wajib diunggah setelah pendaftaran berhasil:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(spacing.s))

        berkasWajib.forEachIndexed { index, nama ->
            Text(
                text = "${index + 1}. $nama",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical = spacing.xxs),
            )
        }
    }
}

// =============================================================================
// Helper extensions
// =============================================================================

/**
 * Mengembalikan nama tampilan Bahasa Indonesia untuk [JenisKP].
 * Hanya dua nilai yang valid: REGULER dan KONVERSI (R6.7).
 */
private fun JenisKP.toDisplayName(): String = when (this) {
    JenisKP.REGULER  -> "Reguler"
    JenisKP.KONVERSI -> "Konversi"
}

/**
 * Memformat [LocalDate] ke string tampilan "dd/MM/yyyy".
 */
private fun LocalDate.formatDisplay(): String =
    "${dayOfMonth.toString().padStart(2, '0')}/" +
        "${monthNumber.toString().padStart(2, '0')}/" +
        "$year"

/**
 * Mengonversi [LocalDate] ke epoch milliseconds (UTC) untuk Material 3 DatePicker.
 */
private fun LocalDate.toEpochMillis(): Long {
    val instant = kotlinx.datetime.LocalDateTime(year, monthNumber, dayOfMonth, 0, 0, 0)
        .toInstant(TimeZone.UTC)
    return instant.toEpochMilliseconds()
}

/**
 * Mengonversi epoch milliseconds dari Material 3 DatePicker ke [LocalDate] (UTC).
 */
private fun Long.toLocalDate(): LocalDate {
    val instant = Instant.fromEpochMilliseconds(this)
    return instant.toLocalDateTime(TimeZone.UTC).date
}
