package com.sistemkp.app.ui.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
 * Layar edit data akun Mahasiswa.
 *
 * Menampilkan form prefilled dengan data terkini, tombol Simpan,
 * Reset Password, dan Nonaktifkan Akun (dengan dialog konfirmasi).
 *
 * Requirements: 20.1, 20.2, 20.3, 20.4, 20.5
 */
@Composable
fun EditMahasiswaScreen(
    uid: String,
    onSuccess: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditMahasiswaViewModel = hiltViewModel(),
) {
    val spacing = MaterialTheme.spacing
    val uiState by viewModel.uiState.collectAsState()

    // Muat data Mahasiswa saat layar pertama kali ditampilkan
    LaunchedEffect(uid) {
        viewModel.loadMahasiswa(uid)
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
                title = "Edit Mahasiswa",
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
            // NIM — read-only
            KpTextField(
                value = uiState.nim,
                onValueChange = {},
                label = "NIM",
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
