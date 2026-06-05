package com.sistemkp.app.ui.mahasiswa

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpButton
import com.sistemkp.app.designsystem.components.KpFilePicker
import com.sistemkp.app.designsystem.spacing

/**
 * Halaman Unggah Berkas Pengganti.
 *
 * Memungkinkan Mahasiswa mengganti berkas lampiran yang berstatus REVISI atau
 * DITOLAK dengan berkas baru. Setelah berhasil:
 * - Berkas fisik lama dihapus dari Firebase Storage.
 * - Metadata berkas diperbarui di Firestore.
 * - Status verifikasi direset ke MENUNGGU (R7.7).
 * - Layar menavigasi kembali via [onSuccess].
 *
 * Requirements: 7.7, 8.3, 8.4, 8.5
 */
@Composable
fun UploadBerkasPenggantiScreen(
    berkasId: String,
    onSuccess: () -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: UploadBerkasPenggantiViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Muat berkas saat layar pertama kali ditampilkan
    LaunchedEffect(berkasId) {
        viewModel.loadBerkas(berkasId)
    }

    // Navigasi kembali saat unggah berhasil
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onSuccess()
        }
    }

    // Tampilkan snackbar saat ada error
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Unggah Berkas Pengganti",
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
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            UploadBerkasPenggantiContent(
                selectedFileName = uiState.selectedFileName,
                isLoading = uiState.isLoading,
                onFilePicked = { uri: Uri -> viewModel.onFilePicked(uri, context) },
                onUploadClick = { viewModel.uploadBerkasPengganti() },
                modifier = Modifier.fillMaxSize(),
            )

            // Overlay progress indicator saat sedang mengunggah
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }
}

@Composable
private fun UploadBerkasPenggantiContent(
    selectedFileName: String?,
    isLoading: Boolean,
    onFilePicked: (Uri) -> Unit,
    onUploadClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Column(
        modifier = modifier.padding(spacing.l),
        verticalArrangement = Arrangement.spacedBy(spacing.l),
    ) {
        Text(
            text = "Pilih berkas pengganti (PDF, JPG, atau PNG, maks. 5 MB)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        KpFilePicker(
            label = "Pilih Berkas",
            onFilePicked = onFilePicked,
            mimeType = "*/*",
            enabled = !isLoading,
            selectedFileName = selectedFileName,
            modifier = Modifier.fillMaxWidth(),
        )

        KpButton(
            text = "Unggah",
            onClick = onUploadClick,
            enabled = selectedFileName != null && !isLoading,
            isLoading = isLoading,
        )
    }
}
