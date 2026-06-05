package com.sistemkp.app.ui.mahasiswa

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpEmptyState
import com.sistemkp.app.designsystem.components.KpStatusChip
import com.sistemkp.app.designsystem.components.StatusPermohonanPlaceholder
import com.sistemkp.app.designsystem.components.StatusVerifikasiPlaceholder
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.JenisKP
import com.sistemkp.domain.model.KategoriBerkas
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.model.StatusPermohonan
import com.sistemkp.domain.model.StatusVerifikasi
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Halaman Status Pendaftaran KP untuk Mahasiswa.
 *
 * Menampilkan:
 * - Informasi permohonan aktif (namaMitra, jenis, periode, status keseluruhan)
 * - Daftar berkas lampiran beserta status verifikasi masing-masing
 * - Catatan revisi jika ada
 * - Timestamp pembaruan terakhir
 * - Empty state jika tidak ada permohonan aktif
 *
 * Tap pada berkas berstatus REVISI atau DITOLAK akan menavigasi ke
 * [DetailPengajuanScreen] via [onNavigateToDetail].
 *
 * Requirements: 8.1, 8.2, 24.1, 24.2
 */
@Composable
fun StatusPendaftaranScreen(
    onNavigateUp: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    viewModel: StatusPendaftaranViewModel = hiltViewModel(),
) {
    val activePermohonan by viewModel.activePermohonan.collectAsState()
    val berkasList by viewModel.berkasList.collectAsState()

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Status Pendaftaran KP",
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
        if (activePermohonan == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(MaterialTheme.spacing.l),
                contentAlignment = Alignment.Center,
            ) {
                KpEmptyState(
                    message = "Belum ada permohonan KP aktif.\nSilakan ajukan permohonan terlebih dahulu.",
                    icon = Icons.Default.Assignment,
                )
            }
        } else {
            StatusPendaftaranContent(
                permohonan = activePermohonan!!,
                berkasList = berkasList,
                onBerkasClick = { berkasId -> onNavigateToDetail(berkasId) },
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun StatusPendaftaranContent(
    permohonan: PermohonanKP,
    berkasList: List<BerkasMetadata>,
    onBerkasClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.l),
        verticalArrangement = Arrangement.spacedBy(spacing.m),
    ) {
        // ── Permohonan info card ──────────────────────────────────────────────
        item {
            PermohonanInfoCard(permohonan = permohonan)
        }

        // ── Berkas section header ─────────────────────────────────────────────
        item {
            Text(
                text = "Berkas Lampiran",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = spacing.s),
            )
        }

        // ── Berkas items ──────────────────────────────────────────────────────
        if (berkasList.isEmpty()) {
            item {
                KpEmptyState(
                    message = "Belum ada berkas yang diunggah.",
                    modifier = Modifier.padding(vertical = spacing.xl),
                )
            }
        } else {
            items(berkasList, key = { it.id }) { berkas ->
                BerkasItemCard(
                    berkas = berkas,
                    onClick = {
                        if (berkas.statusVerifikasi == StatusVerifikasi.REVISI ||
                            berkas.statusVerifikasi == StatusVerifikasi.DITOLAK
                        ) {
                            onBerkasClick(berkas.id)
                        }
                    },
                )
            }
        }

        // ── Timestamp pembaruan ───────────────────────────────────────────────
        item {
            Text(
                text = "Terakhir diperbarui: ${formatInstant(permohonan.updatedAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = spacing.s),
            )
        }
    }
}

@Composable
private fun PermohonanInfoCard(
    permohonan: PermohonanKP,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = spacing.xxs),
    ) {
        Column(
            modifier = Modifier.padding(spacing.l),
            verticalArrangement = Arrangement.spacedBy(spacing.s),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = permohonan.namaMitra,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                KpStatusChip(status = permohonan.status.toPlaceholder())
            }

            HorizontalDivider()

            LabelValueRow(
                label = "Jenis KP",
                value = permohonan.jenis.toDisplayString(),
            )
            LabelValueRow(
                label = "Periode",
                value = "${permohonan.periode.mulai} – ${permohonan.periode.selesai}",
            )
        }
    }
}

@Composable
private fun BerkasItemCard(
    berkas: BerkasMetadata,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val isClickable = berkas.statusVerifikasi == StatusVerifikasi.REVISI ||
        berkas.statusVerifikasi == StatusVerifikasi.DITOLAK

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isClickable) Modifier.clickable(onClick = onClick) else Modifier),
        elevation = CardDefaults.cardElevation(defaultElevation = spacing.xxs),
    ) {
        Column(
            modifier = Modifier.padding(spacing.l),
            verticalArrangement = Arrangement.spacedBy(spacing.s),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = berkas.kategori.toDisplayString(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                KpStatusChip(status = berkas.statusVerifikasi.toPlaceholder())
            }

            if (!berkas.catatanRevisi.isNullOrBlank()) {
                Text(
                    text = "Catatan: ${berkas.catatanRevisi}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            if (isClickable) {
                Text(
                    text = "Ketuk untuk mengunggah berkas pengganti",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun LabelValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(0.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

// ── Mapping helpers ───────────────────────────────────────────────────────────

private fun StatusPermohonan.toPlaceholder(): StatusPermohonanPlaceholder = when (this) {
    StatusPermohonan.DIAJUKAN -> StatusPermohonanPlaceholder.DIAJUKAN
    StatusPermohonan.SEDANG_DIVERIFIKASI -> StatusPermohonanPlaceholder.SEDANG_DIVERIFIKASI
    StatusPermohonan.REVISI -> StatusPermohonanPlaceholder.REVISI
    StatusPermohonan.DITOLAK -> StatusPermohonanPlaceholder.DITOLAK
    StatusPermohonan.SAH -> StatusPermohonanPlaceholder.SAH
    StatusPermohonan.DIPLOTTING -> StatusPermohonanPlaceholder.DIPLOTTING
    StatusPermohonan.SELESAI -> StatusPermohonanPlaceholder.SELESAI
}

private fun StatusVerifikasi.toPlaceholder(): StatusVerifikasiPlaceholder = when (this) {
    StatusVerifikasi.MENUNGGU -> StatusVerifikasiPlaceholder.MENUNGGU
    StatusVerifikasi.DIVERIFIKASI -> StatusVerifikasiPlaceholder.DIVERIFIKASI
    StatusVerifikasi.DITOLAK -> StatusVerifikasiPlaceholder.DITOLAK
    StatusVerifikasi.REVISI -> StatusVerifikasiPlaceholder.REVISI
}

private fun JenisKP.toDisplayString(): String = when (this) {
    JenisKP.REGULER -> "Reguler"
    JenisKP.KONVERSI -> "Konversi"
}

private fun KategoriBerkas.toDisplayString(): String = when (this) {
    KategoriBerkas.SURAT_PERSETUJUAN_MITRA -> "Surat Persetujuan Mitra"
    KategoriBerkas.TRANSKRIP_NILAI -> "Transkrip Nilai"
    KategoriBerkas.KTM -> "KTM"
    KategoriBerkas.LAINNYA -> "Lainnya"
}

private fun formatInstant(instant: Instant): String {
    val localDateTime = instant.toLocalDateTime(TimeZone.of("Asia/Jakarta"))
    return "%02d/%02d/%04d %02d:%02d".format(
        localDateTime.dayOfMonth,
        localDateTime.monthNumber,
        localDateTime.year,
        localDateTime.hour,
        localDateTime.minute,
    )
}
