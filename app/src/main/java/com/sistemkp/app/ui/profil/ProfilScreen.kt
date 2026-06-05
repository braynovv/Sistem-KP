package com.sistemkp.app.ui.profil

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpFilePicker
import com.sistemkp.app.designsystem.components.KpOutlinedButton
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.Admin
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.model.Role
import com.sistemkp.domain.model.Tendik

/**
 * Layar Profil Pengguna.
 *
 * Menampilkan foto profil, informasi pengguna sesuai peran, tombol ganti foto,
 * tombol Ganti Kata Sandi, dan tombol Keluar. Setelah logout berhasil,
 * memanggil [onLogout] untuk navigasi ke Login.
 *
 * Requirements: 22.1, 22.2, 22.3, 22.4, 2.1
 */
@Composable
fun ProfilScreen(
    onNavigateToGantiKataSandi: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = hiltViewModel(),
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val spacing = MaterialTheme.spacing

    // Navigasi ke Login setelah logout berhasil (R2.1)
    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLogout()
        }
    }

    Scaffold(
        topBar = {
            KpAppBar(title = "Profil")
        },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.l, vertical = spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // ----------------------------------------------------------------
            // Foto Profil
            // ----------------------------------------------------------------
            val fotoUrl = currentUser?.fotoProfil?.downloadUrl

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(100.dp),
            ) {
                if (fotoUrl != null) {
                    AsyncImage(
                        model = fotoUrl,
                        contentDescription = "Foto profil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Foto profil",
                        modifier = Modifier.size(100.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Overlay loading saat mengunggah foto
                if (uiState.isUploadingFoto) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                            ),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.m))

            // Tombol Ganti Foto Profil (R22.4)
            KpFilePicker(
                label = "Ganti Foto Profil",
                onFilePicked = { uri: Uri ->
                    viewModel.onFotoProfilPicked(uri, context)
                },
                mimeType = "image/*",
                enabled = !uiState.isUploadingFoto,
                modifier = Modifier.fillMaxWidth(),
            )

            // Pesan error unggah foto
            if (uiState.uploadError != null) {
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = uiState.uploadError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(spacing.xl))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(spacing.xl))

            // ----------------------------------------------------------------
            // Informasi Pengguna
            // ----------------------------------------------------------------
            if (currentUser != null) {
                val user = currentUser!!

                // Nama
                ProfilInfoRow(label = "Nama", value = user.nama)
                Spacer(modifier = Modifier.height(spacing.m))

                // Email
                ProfilInfoRow(label = "Email", value = user.email)
                Spacer(modifier = Modifier.height(spacing.m))

                // Label peran
                val roleLabel = when (user.role) {
                    Role.MAHASISWA   -> "Mahasiswa"
                    Role.DOSEN       -> "Dosen"
                    Role.KOORDINATOR -> "Koordinator KP"
                    Role.TENDIK      -> "Tenaga Kependidikan"
                    Role.ADMIN       -> "Admin"
                }
                ProfilInfoRow(label = "Peran", value = roleLabel)
                Spacer(modifier = Modifier.height(spacing.m))

                // Informasi spesifik per peran (R22.2, R22.3)
                when (user) {
                    is Mahasiswa -> {
                        ProfilInfoRow(label = "NIM", value = user.nim)
                        Spacer(modifier = Modifier.height(spacing.m))
                        ProfilInfoRow(label = "Program Studi", value = user.programStudi)
                        Spacer(modifier = Modifier.height(spacing.m))
                    }
                    is Dosen -> {
                        ProfilInfoRow(label = "NIP", value = user.nip)
                        Spacer(modifier = Modifier.height(spacing.m))
                        ProfilInfoRow(label = "Program Studi", value = user.programStudi)
                        Spacer(modifier = Modifier.height(spacing.m))
                        ProfilInfoRow(
                            label = "Kuota Bimbingan Maks.",
                            value = user.kuotaBimbinganMaks.toString(),
                        )
                        Spacer(modifier = Modifier.height(spacing.m))
                        if (user.isKoordinator) {
                            ProfilInfoRow(label = "Status", value = "Koordinator KP")
                            Spacer(modifier = Modifier.height(spacing.m))
                        }
                    }
                    is Tendik -> {
                        ProfilInfoRow(label = "NIP", value = user.nip)
                        Spacer(modifier = Modifier.height(spacing.m))
                    }
                    is Admin -> {
                        // Admin tidak memiliki field tambahan
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.xl))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(spacing.xl))

            // ----------------------------------------------------------------
            // Tombol Aksi
            // ----------------------------------------------------------------

            // Ganti Kata Sandi (R4.5, R22.2, R22.3)
            KpOutlinedButton(
                text = "Ganti Kata Sandi",
                onClick = onNavigateToGantiKataSandi,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(spacing.m))

            // Keluar (R2.1)
            KpOutlinedButton(
                text = "Keluar",
                onClick = viewModel::onLogout,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * Baris informasi profil dengan label dan nilai.
 *
 * @param label Label field (mis. "Nama", "NIM").
 * @param value Nilai field yang ditampilkan.
 */
@Composable
private fun ProfilInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(spacing.xxs))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
