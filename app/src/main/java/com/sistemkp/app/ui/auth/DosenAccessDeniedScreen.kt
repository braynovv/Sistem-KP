package com.sistemkp.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sistemkp.app.designsystem.components.KpButton
import com.sistemkp.app.designsystem.spacing

/**
 * Layar fallback netral untuk pengguna dengan akun Dosen non-Koordinator.
 *
 * Dosen biasa (`isKoordinator == false`) tidak memiliki halaman aplikasi
 * pada versi MVP ini. Layar ini menampilkan pesan informatif tanpa
 * menyiratkan kesalahan, beserta tombol Logout agar pengguna dapat keluar.
 *
 * Requirements: 5.6 (graceful handling Dosen non-Koordinator)
 */
@Composable
fun DosenAccessDeniedScreen(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Block,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.outline,
            )

            Spacer(modifier = Modifier.height(spacing.xl))

            Text(
                text = "Akun Anda terdaftar sebagai Dosen. Aplikasi ini belum tersedia untuk Dosen biasa.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(spacing.xxl))

            KpButton(
                text = "Keluar",
                onClick = onLogout,
                modifier = Modifier.padding(horizontal = spacing.l),
            )
        }
    }
}
