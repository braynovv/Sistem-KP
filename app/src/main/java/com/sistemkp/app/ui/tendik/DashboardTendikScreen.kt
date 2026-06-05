package com.sistemkp.app.ui.tendik

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpCard
import com.sistemkp.app.designsystem.spacing

/**
 * Dashboard utama untuk pengguna berperan Tendik.
 *
 * Menampilkan tile navigasi ke Antrean Verifikasi, Riwayat Verifikasi, dan Profil.
 *
 * Requirements: 5.2
 */
@Composable
fun DashboardTendikScreen(
    onNavigateToAntrean: () -> Unit,
    onNavigateToRiwayat: () -> Unit,
    onNavigateToProfil: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardTendikViewModel = hiltViewModel(),
) {
    val unreadCount by viewModel.unreadCount.collectAsState()
    val spacing = MaterialTheme.spacing

    Scaffold(
        topBar = {
            KpAppBar(title = "Dashboard Tendik")
        },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = spacing.l, vertical = spacing.l),
            verticalArrangement = Arrangement.spacedBy(spacing.l),
        ) {
            Text(
                text = "Selamat datang, Tendik",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(vertical = spacing.s),
                horizontalArrangement = Arrangement.spacedBy(spacing.m),
                verticalArrangement = Arrangement.spacedBy(spacing.m),
            ) {
                item {
                    KpCard(onClick = onNavigateToAntrean) {
                        Text(
                            text = "Antrean Verifikasi",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (unreadCount > 0) {
                            Text(
                                text = "$unreadCount baru",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = spacing.xs),
                            )
                        }
                    }
                }

                item {
                    KpCard(onClick = onNavigateToRiwayat) {
                        Text(
                            text = "Riwayat Verifikasi",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                item {
                    KpCard(onClick = onNavigateToProfil) {
                        Text(
                            text = "Profil",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}
