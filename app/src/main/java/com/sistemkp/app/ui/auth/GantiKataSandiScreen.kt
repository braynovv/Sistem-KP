package com.sistemkp.app.ui.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpButton
import com.sistemkp.app.designsystem.components.KpTextField
import com.sistemkp.app.designsystem.spacing

/**
 * Layar Ganti Kata Sandi.
 *
 * Menampilkan tiga field kata sandi (lama, baru, konfirmasi) dengan toggle
 * visibilitas, validasi inline, dan tombol Simpan. Setelah kata sandi berhasil
 * diperbarui, memanggil [onSuccess] untuk kembali ke layar Profil (R4.5).
 *
 * Validates: Requirements 4.1, 4.2, 4.3, 4.4, 4.5
 */
@Composable
fun GantiKataSandiScreen(
    onSuccess: () -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: GantiKataSandiViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Navigasi ke Profil saat kata sandi berhasil diperbarui (R4.5)
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onSuccess()
        }
    }

    // State visibilitas per field
    var kataKandiLamaVisible by remember { mutableStateOf(false) }
    var kataKandiBaruVisible by remember { mutableStateOf(false) }
    var konfirmasiVisible by remember { mutableStateOf(false) }

    val spacing = MaterialTheme.spacing

    // Tombol Simpan dinonaktifkan jika ada field kosong atau sedang loading (R4.1)
    val isSimpanEnabled = uiState.kataKandiLama.isNotBlank()
        && uiState.kataKandiBaru.isNotBlank()
        && uiState.konfirmasiKataKandiBaru.isNotBlank()
        && !uiState.isLoading

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Ganti Kata Sandi",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = spacing.l, vertical = spacing.xl),
        ) {
            // Field: Kata Sandi Lama
            KpTextField(
                value = uiState.kataKandiLama,
                onValueChange = viewModel::onKataKandiLamaChange,
                label = "Kata Sandi Lama",
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (kataKandiLamaVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { kataKandiLamaVisible = !kataKandiLamaVisible }) {
                        Icon(
                            imageVector = if (kataKandiLamaVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = if (kataKandiLamaVisible) {
                                "Sembunyikan kata sandi"
                            } else {
                                "Tampilkan kata sandi"
                            },
                        )
                    }
                },
                enabled = !uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(spacing.l))

            // Field: Kata Sandi Baru — tampilkan error jika pesan mengandung "minimal 8" (R4.3)
            val isKataKandiBaruError = uiState.errorMessage?.contains("minimal 8") == true
            KpTextField(
                value = uiState.kataKandiBaru,
                onValueChange = viewModel::onKataKandiBaruChange,
                label = "Kata Sandi Baru",
                modifier = Modifier.fillMaxWidth(),
                isError = isKataKandiBaruError,
                errorMessage = if (isKataKandiBaruError) uiState.errorMessage else null,
                visualTransformation = if (kataKandiBaruVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { kataKandiBaruVisible = !kataKandiBaruVisible }) {
                        Icon(
                            imageVector = if (kataKandiBaruVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = if (kataKandiBaruVisible) {
                                "Sembunyikan kata sandi"
                            } else {
                                "Tampilkan kata sandi"
                            },
                        )
                    }
                },
                enabled = !uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(spacing.l))

            // Field: Konfirmasi Kata Sandi Baru — tampilkan error jika pesan mengandung "tidak cocok" (R4.4)
            val isKonfirmasiError = uiState.errorMessage?.contains("tidak cocok") == true
            KpTextField(
                value = uiState.konfirmasiKataKandiBaru,
                onValueChange = viewModel::onKonfirmasiChange,
                label = "Konfirmasi Kata Sandi Baru",
                modifier = Modifier.fillMaxWidth(),
                isError = isKonfirmasiError,
                errorMessage = if (isKonfirmasiError) uiState.errorMessage else null,
                visualTransformation = if (konfirmasiVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { konfirmasiVisible = !konfirmasiVisible }) {
                        Icon(
                            imageVector = if (konfirmasiVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = if (konfirmasiVisible) {
                                "Sembunyikan kata sandi"
                            } else {
                                "Tampilkan kata sandi"
                            },
                        )
                    }
                },
                enabled = !uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(spacing.xl))

            // Tombol Simpan
            KpButton(
                text = "Simpan",
                onClick = viewModel::onSimpanClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = isSimpanEnabled,
                isLoading = uiState.isLoading,
            )

            // Pesan error umum (mis. kata sandi lama salah dari Firebase) — R4.2
            val generalError = uiState.errorMessage?.let { msg ->
                val isFieldSpecific = msg.contains("minimal 8") || msg.contains("tidak cocok")
                if (!isFieldSpecific) msg else null
            }
            if (generalError != null) {
                Spacer(modifier = Modifier.height(spacing.s))
                Text(
                    text = generalError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
