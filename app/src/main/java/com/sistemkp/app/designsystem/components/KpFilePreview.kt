package com.sistemkp.app.designsystem.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import com.sistemkp.app.designsystem.spacing

// ---------------------------------------------------------------------------
// Intent helpers
// ---------------------------------------------------------------------------

/**
 * Creates an [Intent.ACTION_VIEW] intent that opens [url] as a PDF in an
 * external viewer (e.g. Google Drive PDF viewer, Adobe Acrobat).
 *
 * Requirements: 7.5, 23.6
 */
fun openPdfIntent(context: Context, url: String): Intent =
    Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(Uri.parse(url), "application/pdf")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

/**
 * Creates an [Intent.ACTION_SEND] intent that shares [url] as plain text so
 * the user can forward the PDF link via messaging apps, email, etc.
 *
 * Requirements: 7.5, 23.6
 */
fun sharePdfIntent(context: Context, url: String): Intent =
    Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, url)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

// ---------------------------------------------------------------------------
// KpFilePreview composable
// ---------------------------------------------------------------------------

/**
 * Displays a preview of a file identified by [downloadUrl] and [mime].
 *
 * **Image files** (`image/jpeg`, `image/png`):
 * - Loaded asynchronously via Coil 3 [AsyncImage].
 * - Shows a [CircularProgressIndicator] while loading.
 *
 * **PDF files** (`application/pdf`):
 * - Shows a PDF icon placeholder with a "Buka" button that fires
 *   [Intent.ACTION_VIEW] to open the PDF in an external viewer.
 *
 * An optional share button is shown when [onShareClick] is non-null.
 *
 * @param downloadUrl   Firebase Storage download URL (from `BerkasMetadata.downloadUrl`).
 * @param mime          MIME type of the file (`image/jpeg`, `image/png`, or `application/pdf`).
 * @param modifier      Optional [Modifier].
 * @param onShareClick  If non-null, a share icon button is rendered that invokes this lambda.
 *                      Callers may use [sharePdfIntent] to build the share intent.
 *
 * Requirements: 7.1, 7.5, 23.6
 */
@Composable
fun KpFilePreview(
    downloadUrl: String,
    mime: String,
    modifier: Modifier = Modifier,
    onShareClick: (() -> Unit)? = null,
) {
    val spacing = MaterialTheme.spacing
    val context = LocalContext.current

    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(spacing.m)) {
            when {
                mime == "image/jpeg" || mime == "image/png" -> {
                    ImagePreview(
                        url = downloadUrl,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f),
                    )
                }

                mime == "application/pdf" -> {
                    PdfPreview(
                        url = downloadUrl,
                        context = context,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                else -> {
                    // Fallback for unknown MIME types — show a generic open button
                    PdfPreview(
                        url = downloadUrl,
                        context = context,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (onShareClick != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = spacing.s),
                    horizontalArrangement = Arrangement.End,
                ) {
                    IconButton(onClick = onShareClick) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Bagikan berkas",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Private sub-composables
// ---------------------------------------------------------------------------

@Composable
private fun ImagePreview(
    url: String,
    modifier: Modifier = Modifier,
) {
    SubcomposeAsyncImage(
        model = url,
        contentDescription = "Pratinjau gambar",
        contentScale = ContentScale.Crop,
        modifier = modifier,
        loading = {
            Box(
                modifier = modifier,
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(40.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        error = {
            Box(
                modifier = modifier,
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Gagal memuat gambar",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
    )
}

@Composable
private fun PdfPreview(
    url: String,
    context: Context,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Column(
        modifier = modifier.padding(vertical = spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.m),
    ) {
        Icon(
            imageVector = Icons.Default.PictureAsPdf,
            contentDescription = "Berkas PDF",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.error,
        )

        Text(
            text = "Berkas PDF",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Button(
            onClick = {
                val intent = openPdfIntent(context, url)
                context.startActivity(
                    Intent.createChooser(intent, "Buka PDF dengan"),
                )
            },
        ) {
            Text(text = "Buka")
        }
    }
}
