package com.sistemkp.app.ui.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpButton
import com.sistemkp.app.designsystem.components.KpDialog
import com.sistemkp.app.designsystem.components.KpOutlinedButton
import com.sistemkp.app.designsystem.components.KpTextField
import com.sistemkp.app.designsystem.spacing

/**
 * Layar edit data akun Dosen.
 *
 * Menampilkan form prefilled dengan data terkini, tombol Simpan,
 * Reset Password, dan Nonaktifkan Akun (dengan dialog konfirmasi).
 * Jika Dosen sedang membimbing KP aktif, penonaktifan akan gagal
 * dan error ditampilkan sebagai pesan (bukan dialog).
 *
 * Requirements: 21.1, 21.2, 21.3, 21.4, 21.5
 */
@Composable
fun EditDosenScreen(
    uid: String,
    onSuccess: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditDosenViewModel = hiltViewModel(),
) {
    val spacing = MaterialTheme.spacing
    val uiState by viewModel.uiState.collectAsState()

    // Muat data Dosen saat layar pertama kali ditampilkan
    LaunchedEffect(uid) {
        viewModel.loadDosen(uid)
    }

    // Navigasi kembali setelah berhasil
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onSuccess()
        }
    }

    // Dialog konfirmasi penonaktifan
    if (uiState.showNonaktifkanDialog) {
        KpDialog(
            title = "Nonaktifkan Akun",
            message = "Apakah Anda yakin ingin menonaktifkan akun ini?",
            confirmText = "Nonaktifkan",
            dismissText = "Batal",
            onConfirm = viewModel::onNonaktifkanClick,
            onDismiss = viewModel::onDismissNonaktifkanDialog,
        )
    }

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Edit Dosen",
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.l, vertical = spacing.m),
        ) {
            // NIP — read-only
            KpTextField(
                value = uiState.nip,
                onValueChange = {},
                label = "NIP",
                enabled = false,
            )

            Spacer(modifier = Modifier.height(spacing.m))

            KpTextField(
                value = uiState.nama,
                onValueChange = viewModel::onNamaChange,
                label = "Nama",
            )

            Spacer(modifier = Modifier.height(spacing.m))

            KpTextField(
                value = uiState.programStudi,
                onValueChange = viewModel::onProgramStudiChange,
                label = "Program Studi",
            )

            Spacer(modifier = Modifier.height(spacing.m))

            KpTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                label = "Email",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )

            Spacer(modifier = Modifier.height(spacing.m))

            KpTextField(
                value = uiState.kuotaBimbingan,
                onValueChange = viewModel::onKuotaBimbinganChange,
                label = "Kuota Bimbingan",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )

            Spacer(modifier = Modifier.height(spacing.m))

            // Toggle Koordinator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Koordinator KP",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = uiState.isKoordinator,
                    onCheckedChange = viewModel::onIsKoordinatorChange,
                )
            }

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(spacing.m))
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            KpButton(
                text = "Simpan",
                onClick = viewModel::onSimpanClick,
                enabled = !uiState.isLoading,
                isLoading = uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(spacing.m))

            KpOutlinedButton(
                text = "Reset Password",
                onClick = viewModel::onResetPasswordClick,
                enabled = !uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(spacing.m))

            KpOutlinedButton(
                text = "Nonaktifkan Akun",
                onClick = viewModel::onShowNonaktifkanDialog,
                enabled = !uiState.isLoading,
            )
        }
    }
}
