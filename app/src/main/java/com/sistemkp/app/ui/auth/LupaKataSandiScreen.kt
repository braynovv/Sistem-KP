package com.sistemkp.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sistemkp.app.designsystem.components.KpAppBar
import com.sistemkp.app.designsystem.components.KpButton
import com.sistemkp.app.designsystem.components.KpTextField
import com.sistemkp.app.designsystem.spacing

/**
 * Lupa Kata Sandi (Forgot Password) screen.
 *
 * Renders two distinct states driven by [LupaKataSandiUiState.isEmailSent]:
 *
 * **Form state** (`isEmailSent == false`):
 * - [KpAppBar] titled "Lupa Kata Sandi" with a back-navigation icon.
 * - Brief instruction text.
 * - [KpTextField] for the user's registered email address.
 * - Inline error message when [LupaKataSandiUiState.errorMessage] is non-null.
 * - [KpButton] "Kirim Email Reset" that triggers [LupaKataSandiViewModel.onKirimClick].
 *   The button shows a loading spinner while [LupaKataSandiUiState.isLoading] is true.
 *
 * **Confirmation state** (`isEmailSent == true`):
 * - [KpAppBar] titled "Lupa Kata Sandi" (no back icon — user must use the button).
 * - Large success icon.
 * - Confirmation message including the email address that was used.
 * - [KpButton] "Kembali ke Login" that calls [onBack].
 *
 * @param onBack  Lambda invoked to navigate back to the Login screen.
 * @param viewModel  Hilt-provided [LupaKataSandiViewModel]; override in tests.
 *
 * Requirements: 3.1, 3.2, 3.3, 3.4
 */
@Composable
fun LupaKataSandiScreen(
    onBack: () -> Unit,
    viewModel: LupaKataSandiViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isEmailSent) {
        LupaKataSandiKonfirmasiContent(
            email = uiState.email,
            onKembaliKeLogin = onBack,
        )
    } else {
        LupaKataSandiFormContent(
            uiState = uiState,
            onBack = onBack,
            onEmailChange = viewModel::onEmailChange,
            onKirimClick = viewModel::onKirimClick,
        )
    }
}

// ---------------------------------------------------------------------------
// Private composables
// ---------------------------------------------------------------------------

@Composable
private fun LupaKataSandiFormContent(
    uiState: LupaKataSandiUiState,
    onBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onKirimClick: () -> Unit,
) {
    val spacing = MaterialTheme.spacing

    Scaffold(
        topBar = {
            KpAppBar(
                title = "Lupa Kata Sandi",
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                .padding(horizontal = spacing.l)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
        ) {
            Spacer(modifier = Modifier.height(spacing.xl))

            Text(
                text = "Masukkan alamat email yang terdaftar. Kami akan mengirimkan tautan untuk mereset kata sandi Anda.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(spacing.xl))

            KpTextField(
                value = uiState.email,
                onValueChange = onEmailChange,
                label = "Email",
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.errorMessage != null,
                errorMessage = uiState.errorMessage,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done,
                ),
                enabled = !uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(spacing.xl))

            KpButton(
                text = "Kirim Email Reset",
                onClick = onKirimClick,
                isLoading = uiState.isLoading,
                enabled = uiState.email.isNotBlank() && !uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(spacing.l))
        }
    }
}

@Composable
private fun LupaKataSandiKonfirmasiContent(
    email: String,
    onKembaliKeLogin: () -> Unit,
) {
    val spacing = MaterialTheme.spacing

    Scaffold(
        topBar = {
            KpAppBar(title = "Lupa Kata Sandi")
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Berhasil",
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(spacing.xl))

            Text(
                text = "Email reset kata sandi telah dikirim ke $email",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(spacing.xxl))

            KpButton(
                text = "Kembali ke Login",
                onClick = onKembaliKeLogin,
            )
        }
    }
}
