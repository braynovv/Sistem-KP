package com.sistemkp.app.designsystem.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Confirmation dialog for the KP app.
 *
 * Wraps Material 3 [AlertDialog] with a consistent two-button layout:
 * a primary confirm action and a secondary dismiss action.
 *
 * Typical usage — account deactivation confirmation (R20.4):
 * ```kotlin
 * KpDialog(
 *     title = "Nonaktifkan Akun",
 *     message = "Apakah Anda yakin ingin menonaktifkan akun ini?",
 *     confirmText = "Nonaktifkan",
 *     dismissText = "Batal",
 *     onConfirm = { viewModel.deactivate() },
 *     onDismiss = { showDialog = false },
 * )
 * ```
 *
 * @param title       Dialog title.
 * @param message     Dialog body text.
 * @param confirmText Label for the confirm button (default: "Ya").
 * @param dismissText Label for the dismiss button (default: "Batal").
 * @param onConfirm   Callback invoked when the confirm button is tapped.
 * @param onDismiss   Callback invoked when the dismiss button is tapped or the
 *                    dialog is dismissed by tapping outside.
 * @param modifier    Optional [Modifier] applied to the dialog.
 *
 * Requirements: 27.3
 */
@Composable
fun KpDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = "Ya",
    dismissText: String = "Batal",
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = { Text(text = message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = dismissText)
            }
        },
        modifier = modifier,
    )
}
