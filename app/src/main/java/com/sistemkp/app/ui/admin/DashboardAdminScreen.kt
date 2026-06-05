package com.sistemkp.app.ui.admin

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpCard
import com.sistemkp.app.designsystem.spacing

/**
 * Dashboard Admin — menampilkan 5 tile navigasi dalam grid 2 kolom.
 *
 * Tidak memerlukan ViewModel karena seluruh aksi adalah navigasi statis.
 *
 * Requirements: 5.4
 */
@Composable
fun DashboardAdminScreen(
    onNavigateToListMahasiswa: () -> Unit,
    onNavigateToListDosen: () -> Unit,
    onNavigateToTambahMahasiswa: () -> Unit,
    onNavigateToTambahDosen: () -> Unit,
    onNavigateToProfil: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Scaffold(
        topBar = {
            KpAppBar(title = "Dashboard Admin")
        },
        modifier = modifier,
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(spacing.l),
            horizontalArrangement = Arrangement.spacedBy(spacing.l),
            verticalArrangement = Arrangement.spacedBy(spacing.l),
        ) {
            item {
                DashboardTile(
                    label = "List Akun Mahasiswa",
                    onClick = onNavigateToListMahasiswa,
                )
            }
            item {
                DashboardTile(
                    label = "List Dosen",
                    onClick = onNavigateToListDosen,
                )
            }
            item {
                DashboardTile(
                    label = "Tambah Mahasiswa",
                    onClick = onNavigateToTambahMahasiswa,
                )
            }
            item {
                DashboardTile(
                    label = "Tambah Dosen",
                    onClick = onNavigateToTambahDosen,
                )
            }
            item {
                DashboardTile(
                    label = "Profil",
                    onClick = onNavigateToProfil,
                )
            }
        }
    }
}

@Composable
private fun DashboardTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    KpCard(
        onClick = onClick,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = spacing.m),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}
