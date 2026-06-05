package com.sistemkp.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sistemkp.app.designsystem.components.KpButton
import com.sistemkp.app.designsystem.components.KpTextField
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.usecase.auth.RoleDestination

/**
 * Layar login aplikasi KP.
 *
 * Menampilkan form email + password, tombol "Masuk", dan link "Lupa Kata Sandi?".
 * Tombol "Masuk" dinonaktifkan selama salah satu field kosong atau sedang loading
 * (R1.4). Pesan error ditampilkan di bawah tombol ketika login gagal (R1.2, R1.3).
 *
 * @param onLoginSuccess  Callback dipanggil dengan [RoleDestination] setelah login berhasil.
 * @param onForgotPassword Callback dipanggil saat link "Lupa Kata Sandi?" ditekan.
 * @param viewModel       [LoginViewModel] yang disediakan oleh Hilt.
 *
 * Requirements: 1.1, 1.2, 1.3, 1.4, 1.5
 */
@Composable
fun LoginScreen(
    onLoginSuccess: (RoleDestination) -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = MaterialTheme.spacing

    // Navigasi ke dashboard setelah login berhasil (R1.1, R5.1–5.4)
    LaunchedEffect(uiState.loginSuccess) {
        val destination = uiState.loginSuccess
        if (destination != null) {
            onLoginSuccess(destination)
            viewModel.onLoginNavigated()
        }
    }

    // State lokal untuk toggle visibilitas password
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.l, vertical = spacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Logo / judul aplikasi
        Text(
            text = "Sistem KP",
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
        )

        Spacer(modifier = Modifier.height(spacing.xs))

        Text(
            text = "Pendaftaran Kerja Praktik",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(spacing.xxxl))

        // Field email (R1.3, R1.4)
        KpTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            label = "Email",
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )

        Spacer(modifier = Modifier.height(spacing.l))

        // Field password dengan toggle show/hide (R1.4)
        KpTextField(
            value = uiState.password,
            onValueChange = viewModel::onPasswordChange,
            label = "Kata Sandi",
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                val icon = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility
                val description = if (passwordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = icon, contentDescription = description)
                }
            },
        )

        Spacer(modifier = Modifier.height(spacing.xl))

        // Tombol Masuk — disabled jika field kosong atau sedang loading (R1.4)
        KpButton(
            text = "Masuk",
            onClick = viewModel::onLoginClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = viewModel.isLoginEnabled,
            isLoading = uiState.isLoading,
        )

        // Pesan error di bawah tombol (R1.2, R1.3)
        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(spacing.s))
            Text(
                text = uiState.errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(spacing.s))

        // Link Lupa Kata Sandi (R3)
        TextButton(
            onClick = onForgotPassword,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(text = "Lupa Kata Sandi?")
        }
    }
}
