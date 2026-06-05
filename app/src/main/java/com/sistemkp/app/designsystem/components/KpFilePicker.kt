package com.sistemkp.app.designsystem.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.sistemkp.app.designsystem.spacing

/**
 * Returns a lambda that, when invoked, launches the system file picker
 * filtered to [mimeType]. The selected [Uri] is delivered to [onFilePicked].
 *
 * Usage:
 * ```kotlin
 * val launch = rememberKpFilePicker { uri -> // handle uri }
 * Button(onClick = launch) { Text("Pick file") }
 * ```
 *
 * Requirements: 7.1
 */
@Composable
fun rememberKpFilePicker(
    mimeType: String = "*/*",
    onFilePicked: (Uri) -> Unit,
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri -> uri?.let(onFilePicked) },
    )
    return remember(launcher, mimeType) { { launcher.launch(mimeType) } }
}

/**
 * An outlined button that opens the system file picker when tapped.
 *
 * - Displays [label] as the button text.
 * - When a file has been selected, shows [selectedFileName] below the button
 *   as a secondary hint so the user knows which file is currently chosen.
 * - Passes [mimeType] to the system picker to pre-filter file types.
 * - Respects [enabled] to prevent interaction while an upload is in progress.
 *
 * @param label          Button label, e.g. "Pilih Berkas".
 * @param onFilePicked   Callback invoked with the [Uri] of the chosen file.
 * @param modifier       Optional [Modifier].
 * @param mimeType       MIME type filter forwarded to [ActivityResultContracts.GetContent].
 *                       Defaults to any type (all files). Callers may restrict to
 *                       "application/pdf", "image/png", etc.
 * @param enabled        Whether the button is interactive. Defaults to `true`.
 * @param selectedFileName  Display name of the currently selected file, or `null`
 *                          if no file has been chosen yet.
 *
 * Requirements: 7.1, 7.5
 */
@Composable
fun KpFilePicker(
    label: String,
    onFilePicked: (Uri) -> Unit,
    modifier: Modifier = Modifier,
    mimeType: String = "*/*",
    enabled: Boolean = true,
    selectedFileName: String? = null,
) {
    val spacing = MaterialTheme.spacing
    val launch = rememberKpFilePicker(mimeType = mimeType, onFilePicked = onFilePicked)

    Column(modifier = modifier) {
        OutlinedButton(
            onClick = launch,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.AttachFile,
                    contentDescription = null,
                )
                Text(text = label)
            }
        }

        if (selectedFileName != null) {
            Text(
                text = selectedFileName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(
                    start = spacing.xs,
                    top = spacing.xs,
                ),
            )
        }
    }
}
