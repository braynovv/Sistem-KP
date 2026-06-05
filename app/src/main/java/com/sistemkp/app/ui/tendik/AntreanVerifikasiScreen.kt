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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpEmptyState
import com.sistemkp.app.designsystem.components.KpStatusChip
import com.sistemkp.app.designsystem.components.StatusPermohonanPlaceholder
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.JenisKP
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.model.StatusPermohonan
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Layar Antrean Verifikasi untuk Tendik.
 *
 * Menampilkan daftar permohonan KP berstatus DIAJUKAN atau SEDANG_DIVERIFIKASI
 * secara real-time, diurutkan berdasarkan timestamp pengajuan secara menaik.
 *
 * Requirements: 9.1, 9.2, 9.5, 24.1, 26.3
 */
@Composable
fun AntreanVerifikasiScreen(
    onNavigateToDetail: (String) -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AntreanVerifikasiViewModel = hiltViewModel(),
) {
    val antreanList by viewModel.antreanList.collectAsState()
    val spacing = MaterialTheme.spacing

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Antrean Verifikasi",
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
        if (antreanList.isEmpty()) {
            KpEmptyState(
                message = "Tidak ada permohonan dalam antrean",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(spacing.l),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                items(
                    items = antreanList,
                    key = { it.id },
                ) { permohonan ->
                    AntreanVerifikasiItem(
                        permohonan = permohonan,
                        onClick = { onNavigateToDetail(permohonan.id) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun AntreanVerifikasiItem(
    permohonan: PermohonanKP,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.l, vertical = spacing.m),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = permohonan.namaMitra,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            KpStatusChip(status = permohonan.status.toPlaceholder())
        }

        Text(
            text = "NIM: ${permohonan.mahasiswaId}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            text = "Jenis: ${permohonan.jenis.toLabel()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            text = "Diajukan: ${permohonan.createdAt.toFormattedDate()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

private fun StatusPermohonan.toPlaceholder(): StatusPermohonanPlaceholder = when (this) {
    StatusPermohonan.DIAJUKAN -> StatusPermohonanPlaceholder.DIAJUKAN
    StatusPermohonan.SEDANG_DIVERIFIKASI -> StatusPermohonanPlaceholder.SEDANG_DIVERIFIKASI
    StatusPermohonan.REVISI -> StatusPermohonanPlaceholder.REVISI
    StatusPermohonan.DITOLAK -> StatusPermohonanPlaceholder.DITOLAK
    StatusPermohonan.SAH -> StatusPermohonanPlaceholder.SAH
    StatusPermohonan.DIPLOTTING -> StatusPermohonanPlaceholder.DIPLOTTING
    StatusPermohonan.SELESAI -> StatusPermohonanPlaceholder.SELESAI
}

private fun JenisKP.toLabel(): String = when (this) {
    JenisKP.REGULER -> "Reguler"
    JenisKP.KONVERSI -> "Konversi"
}

private fun Instant.toFormattedDate(): String {
    val local = toLocalDateTime(TimeZone.currentSystemDefault())
    return "%02d/%02d/%04d %02d:%02d".format(
        local.dayOfMonth,
        local.monthNumber,
        local.year,
        local.hour,
        local.minute,
    )
}
