package com.sistemkp.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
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
 * Layar penjaga lintas-peran (cross-role guard).
 *
 * Ditampilkan ketika pengguna mencoba mengakses halaman yang tidak diizinkan
 * oleh perannya melalui navigasi langsung (mis. deep link atau back stack
 * manipulation). Tombol "Kembali" mengembalikan pengguna ke halaman sebelumnya.
 *
 * Requirements: 5.6
 */
@Composable
fun AccessDeniedScreen(
    onBack: () -> Unit,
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
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.error,
            )

            Spacer(modifier = Modifier.height(spacing.xl))

            Text(
                text = "Akses ditolak. Anda tidak memiliki izin untuk mengakses halaman ini.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(spacing.xxl))

            KpButton(
                text = "Kembali",
                onClick = onBack,
                modifier = Modifier.padding(horizontal = spacing.l),
            )
        }
    }
}
