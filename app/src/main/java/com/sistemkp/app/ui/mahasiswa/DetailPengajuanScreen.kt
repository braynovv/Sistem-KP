package com.sistemkp.app.ui.mahasiswa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.sistemkp.app.designsystem.SuccessLight
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpButton
import com.sistemkp.app.designsystem.components.KpStatusChip
import com.sistemkp.app.designsystem.components.StatusVerifikasiPlaceholder
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.StatusVerifikasi

/**
 * Halaman Detail Pengajuan berkas lampiran KP.
 *
 * Menampilkan tiga varian berdasarkan [StatusVerifikasi] berkas:
 * - **DIVERIFIKASI**: pesan sukses, tidak ada tombol aksi.
 * - **REVISI** atau **DITOLAK**: catatan revisi dari Tendik + tombol
 *   "Unggah Berkas Pengganti" yang menavigasi ke [UploadBerkasPenggantiScreen].
 * - **MENUNGGU**: informasi berkas tanpa aksi tambahan.
 *
 * Requirements: 7.7, 8.3, 8.4, 8.5
 */
@Composable
fun DetailPengajuanScreen(
    berkasId: String,
    onNavigateUp: () -> Unit,
    onNavigateToReplace: (String) -> Unit,
    viewModel: DetailPengajuanViewModel = hiltViewModel(),
) {
    val berkas by viewModel.berkas.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    // Muat berkas saat layar pertama kali ditampilkan
    LaunchedEffect(berkasId) {
        viewModel.loadBerkas(berkasId)
    }

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Detail Pengajuan",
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
                .padding(innerPadding),
        ) {
            when {
                errorMessage != null -> {
                    Text(
                        text = errorMessage ?: "Terjadi kesalahan",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(MaterialTheme.spacing.l),
                    )
                }

                berkas == null -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                else -> {
                    DetailPengajuanContent(
                        berkas = berkas!!,
                        onNavigateToReplace = { onNavigateToReplace(berkasId) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailPengajuanContent(
    berkas: BerkasMetadata,
    onNavigateToReplace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(spacing.l),
        verticalArrangement = Arrangement.spacedBy(spacing.l),
    ) {
        // ── Berkas info card ──────────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = spacing.xxs),
        ) {
            Column(
                modifier = Modifier.padding(spacing.l),
                verticalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                Text(
                    text = berkas.kategori.toDisplayString(),
                    style = MaterialTheme.typography.titleMedium,
                )
                KpStatusChip(status = berkas.statusVerifikasi.toPlaceholder())
            }
        }

        // ── Varian berdasarkan status ─────────────────────────────────────────
        when (berkas.statusVerifikasi) {
            StatusVerifikasi.DIVERIFIKASI -> {
                DiverifikasiContent()
            }

            StatusVerifikasi.REVISI, StatusVerifikasi.DITOLAK -> {
                RevisiDitolakContent(
                    catatanRevisi = berkas.catatanRevisi,
                    onUnggahClick = onNavigateToReplace,
                )
            }

            StatusVerifikasi.MENUNGGU -> {
                Text(
                    text = "Berkas sedang menunggu verifikasi dari Tendik.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DiverifikasiContent(modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.spacing

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = SuccessLight.copy(alpha = 0.1f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.s),
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = SuccessLight,
            )
            Text(
                text = "Berkas telah diverifikasi",
                style = MaterialTheme.typography.titleSmall,
                color = SuccessLight,
            )
            Text(
                text = "Berkas Anda telah diperiksa dan dinyatakan valid oleh Tendik.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RevisiDitolakContent(
    catatanRevisi: String?,
    onUnggahClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.l),
    ) {
        if (!catatanRevisi.isNullOrBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                ),
            ) {
                Column(modifier = Modifier.padding(spacing.l)) {
                    Text(
                        text = "Catatan dari Tendik",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                    Text(
                        text = catatanRevisi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(top = spacing.xs),
                    )
                }
            }
        }

        KpButton(
            text = "Unggah Berkas Pengganti",
            onClick = onUnggahClick,
        )
    }
}

// ── Mapping helpers ───────────────────────────────────────────────────────────

private fun StatusVerifikasi.toPlaceholder(): StatusVerifikasiPlaceholder = when (this) {
    StatusVerifikasi.MENUNGGU -> StatusVerifikasiPlaceholder.MENUNGGU
    StatusVerifikasi.DIVERIFIKASI -> StatusVerifikasiPlaceholder.DIVERIFIKASI
    StatusVerifikasi.DITOLAK -> StatusVerifikasiPlaceholder.DITOLAK
    StatusVerifikasi.REVISI -> StatusVerifikasiPlaceholder.REVISI
}

private fun com.sistemkp.domain.model.KategoriBerkas.toDisplayString(): String = when (this) {
    com.sistemkp.domain.model.KategoriBerkas.SURAT_PERSETUJUAN_MITRA -> "Surat Persetujuan Mitra"
    com.sistemkp.domain.model.KategoriBerkas.TRANSKRIP_NILAI -> "Transkrip Nilai"
    com.sistemkp.domain.model.KategoriBerkas.KTM -> "KTM"
    com.sistemkp.domain.model.KategoriBerkas.LAINNYA -> "Lainnya"
}
