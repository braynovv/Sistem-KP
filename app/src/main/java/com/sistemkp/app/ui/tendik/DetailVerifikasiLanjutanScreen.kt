package com.sistemkp.app.ui.tendik

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpButton
import com.sistemkp.app.designsystem.components.KpFilePreview
import com.sistemkp.app.designsystem.components.KpOutlinedButton
import com.sistemkp.app.designsystem.components.KpStatusChip
import com.sistemkp.app.designsystem.components.KpTextField
import com.sistemkp.app.designsystem.components.StatusVerifikasiPlaceholder
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.KategoriBerkas
import com.sistemkp.domain.model.StatusVerifikasi

/**
 * Layar Detail Verifikasi Lanjutan untuk Tendik.
 *
 * Menampilkan pratinjau berkas dan tombol aksi Verifikasi, Minta Revisi, dan Tolak.
 * Catatan revisi wajib diisi sebelum aksi Minta Revisi atau Tolak dapat dieksekusi.
 * Navigasi kembali otomatis saat aksi berhasil.
 *
 * Requirements: 10.1, 10.2, 10.3, 10.4, 10.5
 */
@Composable
fun DetailVerifikasiLanjutanScreen(
    berkasId: String,
    permohonanId: String,
    onSuccess: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailVerifikasiLanjutanViewModel = hiltViewModel(),
) {
    val berkas by viewModel.berkas.collectAsState()
    val spacing = MaterialTheme.spacing

    // Muat berkas saat layar pertama kali dibuka
    LaunchedEffect(berkasId) {
        viewModel.loadBerkas(berkasId)
    }

    // Navigasi kembali saat aksi berhasil
    LaunchedEffect(viewModel.isSuccess) {
        if (viewModel.isSuccess) onSuccess()
    }

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Verifikasi Berkas",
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
                .padding(horizontal = spacing.l)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            // Info berkas
            berkas?.let { b ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = spacing.l),
                    verticalArrangement = Arrangement.spacedBy(spacing.s),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = b.kategori.toLabel(),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        KpStatusChip(status = b.statusVerifikasi.toPlaceholder())
                    }

                    HorizontalDivider()

                    // Pratinjau berkas
                    KpFilePreview(
                        downloadUrl = b.downloadUrl,
                        mime = b.mime,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Kolom catatan revisi
            KpTextField(
                value = viewModel.catatanRevisi,
                onValueChange = viewModel::onCatatanRevisiChange,
                label = "Catatan Revisi",
                modifier = Modifier.fillMaxWidth(),
                isError = viewModel.errorMessage != null && viewModel.catatanRevisi.isBlank(),
                errorMessage = if (viewModel.catatanRevisi.isBlank()) "Catatan revisi wajib diisi untuk Tolak / Minta Revisi" else null,
            )

            // Pesan error umum
            viewModel.errorMessage?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            // Tombol aksi
            KpButton(
                text = "Verifikasi",
                onClick = { viewModel.onVerifikasiClick(berkasId, permohonanId) },
                isLoading = viewModel.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )

            KpOutlinedButton(
                text = "Minta Revisi",
                onClick = { viewModel.onMintaRevisiClick(berkasId, permohonanId) },
                enabled = !viewModel.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )

            KpOutlinedButton(
                text = "Tolak",
                onClick = { viewModel.onTolakClick(berkasId, permohonanId) },
                enabled = !viewModel.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = spacing.l),
            )
        }
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

private fun StatusVerifikasi.toPlaceholder(): StatusVerifikasiPlaceholder = when (this) {
    StatusVerifikasi.MENUNGGU -> StatusVerifikasiPlaceholder.MENUNGGU
    StatusVerifikasi.DIVERIFIKASI -> StatusVerifikasiPlaceholder.DIVERIFIKASI
    StatusVerifikasi.DITOLAK -> StatusVerifikasiPlaceholder.DITOLAK
    StatusVerifikasi.REVISI -> StatusVerifikasiPlaceholder.REVISI
}

private fun KategoriBerkas.toLabel(): String = when (this) {
    KategoriBerkas.SURAT_PERSETUJUAN_MITRA -> "Surat Persetujuan Mitra"
    KategoriBerkas.TRANSKRIP_NILAI -> "Transkrip Nilai"
    KategoriBerkas.KTM -> "KTM"
    KategoriBerkas.LAINNYA -> "Lainnya"
}
