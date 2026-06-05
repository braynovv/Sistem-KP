package com.sistemkp.app.ui.koordinator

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
 * Layar Riwayat Plotting untuk Koordinator KP.
 *
 * Menampilkan daftar permohonan KP yang telah diplotting oleh Koordinator yang
 * sedang login, diurutkan berdasarkan timestamp plotting secara menurun.
 *
 * Requirements: 15.1, 15.2, 15.3
 */
@Composable
fun RiwayatKoordinatorScreen(
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RiwayatKoordinatorViewModel = hiltViewModel(),
) {
    val riwayatList by viewModel.riwayatList.collectAsState()
    val spacing = MaterialTheme.spacing

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Riwayat Plotting",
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
        if (riwayatList.isEmpty()) {
            KpEmptyState(
                message = "Belum ada riwayat plotting",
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
                    items = riwayatList,
                    key = { it.id },
                ) { permohonan ->
                    RiwayatKoordinatorItem(permohonan = permohonan)
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun RiwayatKoordinatorItem(
    permohonan: PermohonanKP,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val plotting = permohonan.plotting

    Column(
        modifier = modifier
            .fillMaxWidth()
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
            text = "Jenis: ${permohonan.jenis.toLabel()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (plotting != null) {
            Text(
                text = "Dosbing Utama: ${plotting.dosbingUtamaId}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = "Dosbing Pendamping: ${plotting.dosbingPendampingId}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = "Diplotting: ${plotting.plottedAt.toFormattedDate()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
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
