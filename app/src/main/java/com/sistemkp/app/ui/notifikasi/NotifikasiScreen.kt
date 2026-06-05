package com.sistemkp.app.ui.notifikasi

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpEmptyState
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.Notifikasi
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Layar daftar notifikasi pengguna.
 *
 * Menampilkan daftar notifikasi yang diurutkan berdasarkan timestamp secara
 * menurun (R12.3). Item yang belum dibaca ditampilkan dengan latar belakang
 * `primaryContainer` dan judul tebal. Mengetuk item menandainya sebagai sudah
 * dibaca dan menavigasi ke deep link terkait jika tersedia (R12.4).
 *
 * @param onNavigateUp  Callback untuk kembali ke layar sebelumnya.
 * @param onDeepLink    Callback navigasi deep link yang menerima URL.
 * @param viewModel     [NotifikasiViewModel] yang disediakan oleh Hilt.
 *
 * Requirements: 12.3, 12.4
 */
@Composable
fun NotifikasiScreen(
    onNavigateUp: () -> Unit,
    onDeepLink: (String) -> Unit,
    viewModel: NotifikasiViewModel = hiltViewModel(),
) {
    val notifikasiList by viewModel.notifikasiList.collectAsStateWithLifecycle()
    val spacing = MaterialTheme.spacing

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Notifikasi",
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
        if (notifikasiList.isEmpty()) {
            // Empty state — R12.3
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = spacing.l),
                contentAlignment = androidx.compose.ui.Alignment.Center,
            ) {
                KpEmptyState(message = "Belum ada notifikasi")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                items(
                    items = notifikasiList,
                    key = { it.id },
                ) { notifikasi ->
                    NotifikasiItem(
                        notifikasi = notifikasi,
                        onClick = {
                            viewModel.onNotifikasiTap(notifikasi, onDeepLink)
                        },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

/**
 * Item tunggal dalam daftar notifikasi.
 *
 * Item yang belum dibaca ([Notifikasi.isRead] == false) ditampilkan dengan
 * latar belakang `primaryContainer` dan judul tebal untuk membedakannya
 * secara visual dari item yang sudah dibaca (R12.3).
 *
 * @param notifikasi  Data notifikasi yang ditampilkan.
 * @param onClick     Callback saat item diketuk.
 */
@Composable
private fun NotifikasiItem(
    notifikasi: Notifikasi,
    onClick: () -> Unit,
) {
    val spacing = MaterialTheme.spacing
    val isUnread = !notifikasi.isRead

    val backgroundColor = if (isUnread) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.l, vertical = spacing.m),
    ) {
        // Judul — tebal jika belum dibaca (R12.3)
        Text(
            text = notifikasi.judul,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(spacing.xs))

        // Isi pesan notifikasi
        Text(
            text = notifikasi.pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(spacing.xs))

        // Timestamp diformat ke tanggal dan waktu lokal
        Text(
            text = notifikasi.createdAt.formatTimestamp(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Memformat [Instant] ke string tanggal dan waktu yang mudah dibaca
 * dalam zona waktu sistem lokal.
 *
 * Contoh output: "12 Jan 2025, 09:30"
 */
private fun Instant.formatTimestamp(): String {
    val localDateTime = toLocalDateTime(TimeZone.currentSystemDefault())
    val day = localDateTime.dayOfMonth.toString().padStart(2, '0')
    val month = localDateTime.month.name
        .lowercase()
        .replaceFirstChar { it.uppercase() }
        .take(3)
    val year = localDateTime.year
    val hour = localDateTime.hour.toString().padStart(2, '0')
    val minute = localDateTime.minute.toString().padStart(2, '0')
    return "$day $month $year, $hour:$minute"
}
