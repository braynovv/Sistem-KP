package com.sistemkp.app.ui.koordinator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpButton
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.Dosen

/**
 * Layar Plotting Dosen Pembimbing untuk Koordinator KP.
 *
 * Menampilkan dua dropdown untuk memilih Dosen Pembimbing Utama dan Pendamping
 * dari daftar Dosen aktif, memvalidasi bahwa keduanya berbeda, dan menyimpan
 * keputusan plotting.
 *
 * Requirements: 11.2, 11.3, 11.4, 11.5, 11.6, 21.6
 */
@Composable
fun PlottingDosbingScreen(
    permohonanId: String,
    onSuccess: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlottingDosbingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val dosenAktifList by viewModel.dosenAktifList.collectAsState()
    val spacing = MaterialTheme.spacing

    // Navigasi kembali setelah plotting berhasil disimpan
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onSuccess()
        }
    }

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Plotting Dosen Pembimbing",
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
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = spacing.l, vertical = spacing.l),
            verticalArrangement = Arrangement.spacedBy(spacing.l),
        ) {
            // Dropdown Dosbing Utama
            DosbingDropdown(
                label = "Dosen Pembimbing Utama",
                selectedDosenId = uiState.dosbingUtamaId,
                dosenList = dosenAktifList,
                onDosenSelected = viewModel::onDosbingUtamaSelected,
            )

            // Dropdown Dosbing Pendamping
            DosbingDropdown(
                label = "Dosen Pembimbing Pendamping",
                selectedDosenId = uiState.dosbingPendampingId,
                dosenList = dosenAktifList,
                onDosenSelected = viewModel::onDosbingPendampingSelected,
            )

            // Pesan error
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            // Tombol simpan
            KpButton(
                text = "Simpan Plotting",
                onClick = { viewModel.onSimpanClick(permohonanId) },
                enabled = uiState.dosbingUtamaId.isNotBlank() &&
                    uiState.dosbingPendampingId.isNotBlank() &&
                    !uiState.isLoading,
                isLoading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * Dropdown untuk memilih satu Dosen dari daftar Dosen aktif.
 *
 * @param label           Label yang ditampilkan di atas dropdown.
 * @param selectedDosenId ID Dosen yang saat ini dipilih, atau string kosong jika belum dipilih.
 * @param dosenList       Daftar Dosen aktif yang tersedia.
 * @param onDosenSelected Callback yang dipanggil saat pengguna memilih Dosen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DosbingDropdown(
    label: String,
    selectedDosenId: String,
    dosenList: List<Dosen>,
    onDosenSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedDosen = dosenList.find { it.id == selectedDosenId }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = selectedDosen?.nama ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(text = label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(type = MenuAnchorType.PrimaryNotEditable),
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            dosenList.forEach { dosen ->
                DropdownMenuItem(
                    text = { Text(text = dosen.nama) },
                    onClick = {
                        onDosenSelected(dosen.id)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}
