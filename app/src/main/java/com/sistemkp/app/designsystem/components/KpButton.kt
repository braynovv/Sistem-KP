package com.sistemkp.app.designsystem.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Primary filled button for the KP app.
 *
 * When [isLoading] is `true`, the button label is replaced by a
 * [CircularProgressIndicator] and the button is automatically disabled to
 * prevent double-submission.
 *
 * @param text      Button label.
 * @param onClick   Click callback.
 * @param modifier  Optional [Modifier]. Defaults to full-width.
 * @param enabled   Whether the button is interactive.
 * @param isLoading Whether to show a loading spinner instead of the label.
 *
 * Requirements: 27.3
 */
@Composable
fun KpButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled && !isLoading,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
            )
        } else {
            Text(text = text)
        }
    }
}

/**
 * Secondary outlined button for the KP app.
 *
 * Use for secondary actions that should be visually subordinate to [KpButton].
 *
 * @param text     Button label.
 * @param onClick  Click callback.
 * @param modifier Optional [Modifier]. Defaults to full-width.
 * @param enabled  Whether the button is interactive.
 *
 * Requirements: 27.3
 */
@Composable
fun KpOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
    ) {
        Text(text = text)
    }
}
