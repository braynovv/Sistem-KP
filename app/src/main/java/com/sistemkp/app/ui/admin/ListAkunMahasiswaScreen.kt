package com.sistemkp.app.ui.admin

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
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpEmptyState
import com.sistemkp.app.designsystem.components.KpStatusChip
import com.sistemkp.app.designsystem.components.KpTextField
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.Mahasiswa

/**
 * Layar daftar akun Mahasiswa dengan fitur pencarian.
 *
 * Requirements: 16.1, 16.2, 16.3, 26.3
 */
@Composable
fun ListAkunMahasiswaScreen(
    onNavigateToEdit: (String) -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ListAkunMahasiswaViewModel = hiltViewModel(),
) {
    val spacing = MaterialTheme.spacing
    val mahasiswaList by viewModel.mahasiswaList.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            KpAppBar(
                title = "List Akun Mahasiswa",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Search bar
            KpTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                label = "Cari NIM atau Nama",
                modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.m),
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari",
                    )
                },
            )

            if (mahasiswaList.isEmpty()) {
                KpEmptyState(
                    message = "Tidak ada akun mahasiswa ditemukan",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(spacing.xl),
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(
                        items = mahasiswaList,
                        key = { it.id },
                    ) { mahasiswa ->
                        MahasiswaListItem(
                            mahasiswa = mahasiswa,
                            onClick = { onNavigateToEdit(mahasiswa.id) },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun MahasiswaListItem(
    mahasiswa: Mahasiswa,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.l, vertical = spacing.m),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = mahasiswa.nama,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = mahasiswa.nim,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = mahasiswa.email,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        KpStatusChip(
            label = if (mahasiswa.aktif) "Aktif" else "Nonaktif",
            containerColor = if (mahasiswa.aktif) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            },
            contentColor = if (mahasiswa.aktif) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onErrorContainer
            },
        )
    }
}
