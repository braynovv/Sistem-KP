package com.sistemkp.app.ui.tendik

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.sistemkp.app.designsystem.components.KpCard
import com.sistemkp.app.designsystem.components.KpStatusChip
import com.sistemkp.app.designsystem.components.StatusPermohonanPlaceholder
import com.sistemkp.app.designsystem.components.StatusVerifikasiPlaceholder
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.KategoriBerkas
import com.sistemkp.domain.model.StatusVerifikasi

/**
 * Layar Detail Verifikasi untuk Tendik.
 *
 * Menampilkan informasi permohonan KP dan daftar berkas lampiran.
 * Saat layar dibuka, memicu transisi status DIAJUKAN → SEDANG_DIVERIFIKASI (R9.4).
 * Tap pada berkas membuka [DetailVerifikasiLanjutanScreen].
 *
 * Requirements: 9.3, 9.4
 */
@Composable
fun DetailVerifikasiScreen(
    permohonanId: String,
    onNavigateToLanjutan: (String, String) -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailVerifikasiViewModel = hiltViewModel(),
) {
    val permohonan by viewModel.permohonan.collectAsState()
    val berkasList by viewModel.berkasList.collectAsState()
    val spacing = MaterialTheme.spacing

    // Muat data dan picu transisi status saat layar pertama kali dibuka
    LaunchedEffect(permohonanId) {
        viewModel.loadPermohonan(permohonanId)
    }

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Detail Verifikasi",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = spacing.l),
            verticalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            // Info permohonan
            item {
                permohonan?.let { p ->
                    KpCard(modifier = Modifier.padding(top = spacing.l)) {
                        Text(
                            text = "Informasi Permohonan",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = spacing.s))

                        InfoRow(label = "Mitra", value = p.namaMitra)
                        InfoRow(
                            label = "Jenis KP",
                            value = p.jenis.toLabel(),
                        )
                        InfoRow(
                            label = "Periode",
                            value = "${p.periode.mulai} – ${p.periode.selesai}",
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = spacing.s),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Status",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            KpStatusChip(status = p.status.toPlaceholder())
                        }
                    }
                }
            }

            // Header daftar berkas
            item {
                Text(
                    text = "Berkas Lampiran",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = spacing.s),
                )
            }

            // Daftar berkas
            items(
                items = berkasList,
                key = { it.id },
            ) { berkas ->
                BerkasVerifikasiItem(
                    berkas = berkas,
                    onClick = { onNavigateToLanjutan(permohonanId, berkas.id) },
                )
            }
        }
    }
}

@Composable
private fun BerkasVerifikasiItem(
    berkas: BerkasMetadata,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = spacing.m),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = berkas.kategori.toLabel(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = berkas.mime,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        KpStatusChip(status = berkas.statusVerifikasi.toPlaceholder())
    }
    HorizontalDivider()
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

private fun com.sistemkp.domain.model.StatusPermohonan.toPlaceholder(): StatusPermohonanPlaceholder =
    when (this) {
        com.sistemkp.domain.model.StatusPermohonan.DIAJUKAN -> StatusPermohonanPlaceholder.DIAJUKAN
        com.sistemkp.domain.model.StatusPermohonan.SEDANG_DIVERIFIKASI -> StatusPermohonanPlaceholder.SEDANG_DIVERIFIKASI
        com.sistemkp.domain.model.StatusPermohonan.REVISI -> StatusPermohonanPlaceholder.REVISI
        com.sistemkp.domain.model.StatusPermohonan.DITOLAK -> StatusPermohonanPlaceholder.DITOLAK
        com.sistemkp.domain.model.StatusPermohonan.SAH -> StatusPermohonanPlaceholder.SAH
        com.sistemkp.domain.model.StatusPermohonan.DIPLOTTING -> StatusPermohonanPlaceholder.DIPLOTTING
        com.sistemkp.domain.model.StatusPermohonan.SELESAI -> StatusPermohonanPlaceholder.SELESAI
    }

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

private fun com.sistemkp.domain.model.JenisKP.toLabel(): String = when (this) {
    com.sistemkp.domain.model.JenisKP.REGULER -> "Reguler"
    com.sistemkp.domain.model.JenisKP.KONVERSI -> "Konversi"
}
