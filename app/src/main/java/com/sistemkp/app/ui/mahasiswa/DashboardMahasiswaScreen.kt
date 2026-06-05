package com.sistemkp.app.ui.mahasiswa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpCard
import com.sistemkp.app.designsystem.components.KpNotificationBadge
import com.sistemkp.app.designsystem.spacing

/**
 * Dashboard utama untuk pengguna berperan Mahasiswa.
 *
 * Menampilkan:
 * - Salam kepada pengguna.
 * - Grid 2×2 tile navigasi: Status Pendaftaran, Daftar KP, Notifikasi (dengan
 *   badge unread), dan Profil.
 *
 * Setiap tile menggunakan [KpCard] dari design system. Badge notifikasi
 * menggunakan [KpNotificationBadge] yang menampilkan jumlah notifikasi belum
 * dibaca (R5.5). Jika count ≤ 0 badge tidak ditampilkan.
 *
 * @param onNavigateToStatus      Callback navigasi ke halaman Status Pendaftaran.
 * @param onNavigateToPendaftaran Callback navigasi ke halaman Pendaftaran KP.
 * @param onNavigateToNotifikasi  Callback navigasi ke halaman Notifikasi.
 * @param onNavigateToProfil      Callback navigasi ke halaman Profil.
 * @param viewModel               [DashboardMahasiswaViewModel] disediakan oleh Hilt.
 *
 * Requirements: 5.1, 5.5
 */
@Composable
fun DashboardMahasiswaScreen(
    onNavigateToStatus: () -> Unit,
    onNavigateToPendaftaran: () -> Unit,
    onNavigateToNotifikasi: () -> Unit,
    onNavigateToProfil: () -> Unit,
    viewModel: DashboardMahasiswaViewModel = hiltViewModel(),
) {
    val unreadCount by viewModel.unreadCount.collectAsStateWithLifecycle()
    val spacing = MaterialTheme.spacing

    Scaffold(
        topBar = {
            KpAppBar(title = "Dashboard")
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = spacing.l, vertical = spacing.xl),
        ) {
            // Greeting
            Text(
                text = "Selamat datang,",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Mahasiswa",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(spacing.xl))

            // Row 1: Status Pendaftaran | Daftar KP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.l),
            ) {
                // Tile: Status Pendaftaran
                KpCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToStatus,
                ) {
                    DashboardTile(
                        label = "Status Pendaftaran",
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Assignment,
                                contentDescription = "Status Pendaftaran",
                                modifier = Modifier.size(36.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                }

                // Tile: Daftar KP
                KpCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToPendaftaran,
                ) {
                    DashboardTile(
                        label = "Daftar KP",
                        icon = {
                            Icon(
                                imageVector = Icons.Default.PostAdd,
                                contentDescription = "Daftar KP",
                                modifier = Modifier.size(36.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.l))

            // Row 2: Notifikasi | Profil
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.l),
            ) {
                // Tile: Notifikasi dengan unread badge (R5.5)
                KpCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToNotifikasi,
                ) {
                    DashboardTile(
                        label = "Notifikasi",
                        icon = {
                            KpNotificationBadge(count = unreadCount) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifikasi",
                                    modifier = Modifier.size(36.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        },
                    )
                }

                // Tile: Profil
                KpCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToProfil,
                ) {
                    DashboardTile(
                        label = "Profil",
                        icon = {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Profil",
                                modifier = Modifier.size(36.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                }
            }
        }
    }
}

/**
 * Konten dalam setiap tile dashboard: ikon di atas, label di bawah.
 *
 * @param label Label teks tile.
 * @param icon  Composable ikon tile.
 */
@Composable
private fun DashboardTile(
    label: String,
    icon: @Composable () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        icon()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
