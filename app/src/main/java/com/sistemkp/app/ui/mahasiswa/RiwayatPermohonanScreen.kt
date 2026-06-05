package com.sistemkp.app.ui.mahasiswa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpCard
import com.sistemkp.app.designsystem.components.KpEmptyState
import com.sistemkp.app.designsystem.components.KpStatusChip
import com.sistemkp.app.designsystem.components.StatusPermohonanPlaceholder
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.JenisKP
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.model.PeriodeKP
import com.sistemkp.domain.model.StatusPermohonan

/**
 * Layar Riwayat Pendaftaran KP untuk Mahasiswa.
 *
 * Menampilkan daftar seluruh [PermohonanKP] milik pengguna yang sedang login,
 * diurutkan berdasarkan [PermohonanKP.createdAt] secara menurun (R13.1).
 *
 * Setiap item menampilkan:
 * - Nama mitra industri (R13.2)
 * - Jenis KP (R13.2)
 * - Periode pelaksanaan (R13.2)
 * - Status permohonan via [KpStatusChip] (R13.2)
 *
 * Jika daftar kosong, [KpEmptyState] ditampilkan.
 *
 * @param onNavigateUp Callback untuk tombol kembali di app bar.
 * @param viewModel    [RiwayatPermohonanViewModel] disediakan oleh Hilt.
 *
 * Requirements: 13.1, 13.2, 13.3
 */
@Composable
fun RiwayatPermohonanScreen(
    onNavigateUp: () -> Unit,
    viewModel: RiwayatPermohonanViewModel = hiltViewModel(),
) {
    val permohonanList by viewModel.permohonanList.collectAsStateWithLifecycle()
    val spacing = MaterialTheme.spacing

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Riwayat Pendaftaran KP",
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
        if (permohonanList.isEmpty()) {
            // Empty state (R13.1 — daftar kosong)
            KpEmptyState(
                message = "Belum ada riwayat pendaftaran KP.",
                icon = Icons.Default.Inbox,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(spacing.xl),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = spacing.l),
                verticalArrangement = Arrangement.spacedBy(spacing.l),
            ) {
                item { Spacer(modifier = Modifier.height(spacing.s)) }

                items(
                    items = permohonanList,
                    key = { it.id },
                ) { permohonan ->
                    PermohonanRiwayatItem(permohonan = permohonan)
                }

                item { Spacer(modifier = Modifier.height(spacing.s)) }
            }
        }
    }
}

/**
 * Satu item dalam daftar riwayat permohonan.
 *
 * Menampilkan nama mitra, jenis KP, periode, dan status permohonan (R13.2).
 *
 * @param permohonan Data [PermohonanKP] yang ditampilkan.
 */
@Composable
private fun PermohonanRiwayatItem(
    permohonan: PermohonanKP,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    KpCard(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Baris atas: nama mitra + status chip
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

            Spacer(modifier = Modifier.height(spacing.xs))

            // Jenis KP
            Text(
                text = "Jenis: ${permohonan.jenis.toLabel()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(spacing.xxs))

            // Periode pelaksanaan
            Text(
                text = "Periode: ${permohonan.periode.toLabel()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ── Mapping helpers ───────────────────────────────────────────────────────────

/**
 * Memetakan [StatusPermohonan] domain ke [StatusPermohonanPlaceholder] design system.
 *
 * TODO: Hapus mapping ini setelah [KpStatusChip] menerima [StatusPermohonan]
 *       langsung dari core-domain (setelah task 3.2 selesai).
 */
private fun StatusPermohonan.toPlaceholder(): StatusPermohonanPlaceholder = when (this) {
    StatusPermohonan.DIAJUKAN -> StatusPermohonanPlaceholder.DIAJUKAN
    StatusPermohonan.SEDANG_DIVERIFIKASI -> StatusPermohonanPlaceholder.SEDANG_DIVERIFIKASI
    StatusPermohonan.REVISI -> StatusPermohonanPlaceholder.REVISI
    StatusPermohonan.DITOLAK -> StatusPermohonanPlaceholder.DITOLAK
    StatusPermohonan.SAH -> StatusPermohonanPlaceholder.SAH
    StatusPermohonan.DIPLOTTING -> StatusPermohonanPlaceholder.DIPLOTTING
    StatusPermohonan.SELESAI -> StatusPermohonanPlaceholder.SELESAI
}

/** Label tampilan untuk [JenisKP]. */
private fun JenisKP.toLabel(): String = when (this) {
    JenisKP.REGULER -> "Reguler"
    JenisKP.KONVERSI -> "Konversi"
}

/** Label tampilan untuk [PeriodeKP] dalam format "DD/MM/YYYY – DD/MM/YYYY". */
private fun PeriodeKP.toLabel(): String {
    fun pad(n: Int) = n.toString().padStart(2, '0')
    val mulaiStr = "${pad(mulai.dayOfMonth)}/${pad(mulai.monthNumber)}/${mulai.year}"
    val selesaiStr = "${pad(selesai.dayOfMonth)}/${pad(selesai.monthNumber)}/${selesai.year}"
    return "$mulaiStr – $selesaiStr"
}
