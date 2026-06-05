package com.sistemkp.app.ui.mahasiswa

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sistemkp.app.designsystem.components.KpFilePicker
import com.sistemkp.app.designsystem.components.KpStatusChip
import com.sistemkp.app.designsystem.components.StatusVerifikasiPlaceholder
import com.sistemkp.app.designsystem.spacing
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.KategoriBerkas

// ── Display name helper ───────────────────────────────────────────────────────

/**
 * Maps [KategoriBerkas] to a human-readable Indonesian label for display in UI.
 *
 * Requirements: 7.1
 */
fun KategoriBerkas.displayName(): String = when (this) {
    KategoriBerkas.SURAT_PERSETUJUAN_MITRA -> "Surat Persetujuan Mitra"
    KategoriBerkas.TRANSKRIP_NILAI         -> "Transkrip Nilai"
    KategoriBerkas.KTM                     -> "Kartu Tanda Mahasiswa"
    KategoriBerkas.LAINNYA                 -> "Berkas Lainnya"
}

// ── Slot state ────────────────────────────────────────────────────────────────

/**
 * Immutable state for a single berkas upload slot.
 *
 * @param kategori       The document category this slot represents.
 * @param metadata       Non-null when a file has already been uploaded; null otherwise.
 * @param isUploading    True while an upload is in progress.
 * @param uploadProgress Upload progress in the range [0f, 1f].
 * @param errorMessage   Non-null when the last upload attempt failed.
 *
 * Requirements: 7.1, 7.5, 7.6
 */
data class BerkasSlotState(
    val kategori: KategoriBerkas,
    val metadata: BerkasMetadata? = null,
    val isUploading: Boolean = false,
    val uploadProgress: Float = 0f,
    val errorMessage: String? = null,
)

// ── Component ─────────────────────────────────────────────────────────────────

/**
 * Reusable composable that renders a single berkas upload slot.
 *
 * Layout:
 * - Row header: kategori label on the left; status chip + "Ganti" button on the
 *   right when a file is already uploaded, or "Pilih Berkas" picker button when
 *   no file has been uploaded yet.
 * - [LinearProgressIndicator] shown below the header while [BerkasSlotState.isUploading]
 *   is true.
 * - Error row (red text + "Coba Lagi" button) shown when
 *   [BerkasSlotState.errorMessage] is non-null.
 *
 * Accepted MIME types passed to [KpFilePicker]: `application/pdf,image/jpeg,image/png`.
 *
 * @param slotState   Current state of this upload slot.
 * @param onFilePicked Callback invoked with the chosen [Uri] and its [KategoriBerkas].
 * @param modifier    Optional [Modifier].
 *
 * Requirements: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6
 */
@Composable
fun UploadBerkasComponent(
    slotState: BerkasSlotState,
    onFilePicked: (Uri, KategoriBerkas) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    // Accepted MIME types per R7.2
    val acceptedMime = "application/pdf,image/jpeg,image/png"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = spacing.s),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        // ── Header row ────────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Kategori label
            Text(
                text = slotState.kategori.displayName(),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = spacing.s),
            )

            if (slotState.metadata != null) {
                // File already uploaded — show status chip and "Ganti" button
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KpStatusChip(
                        status = slotState.metadata.statusVerifikasi.toPlaceholder(),
                    )
                    GantiButton(
                        kategori = slotState.kategori,
                        mimeType = acceptedMime,
                        enabled = !slotState.isUploading,
                        onFilePicked = onFilePicked,
                    )
                }
            } else {
                // No file yet — show "Pilih Berkas" picker
                KpFilePicker(
                    label = "Pilih Berkas",
                    onFilePicked = { uri -> onFilePicked(uri, slotState.kategori) },
                    mimeType = acceptedMime,
                    enabled = !slotState.isUploading,
                )
            }
        }

        // ── Progress indicator (R7.5) ─────────────────────────────────────────
        if (slotState.isUploading) {
            LinearProgressIndicator(
                progress = { slotState.uploadProgress },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // ── Error row (R7.6) ──────────────────────────────────────────────────
        if (slotState.errorMessage != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = slotState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = spacing.s),
                )
                // "Coba Lagi" re-triggers the file picker (R7.6)
                CobalagiButton(
                    kategori = slotState.kategori,
                    mimeType = acceptedMime,
                    onFilePicked = onFilePicked,
                )
            }
        }
    }
}

// ── Private helpers ───────────────────────────────────────────────────────────

/**
 * "Ganti" button that opens the file picker for an already-uploaded slot.
 * Extracted to a separate composable so [rememberKpFilePicker] is called
 * unconditionally at the composable level (Compose rules).
 */
@Composable
private fun GantiButton(
    kategori: KategoriBerkas,
    mimeType: String,
    enabled: Boolean,
    onFilePicked: (Uri, KategoriBerkas) -> Unit,
) {
    val launch = com.sistemkp.app.designsystem.components.rememberKpFilePicker(
        mimeType = mimeType,
        onFilePicked = { uri -> onFilePicked(uri, kategori) },
    )
    OutlinedButton(
        onClick = launch,
        enabled = enabled,
    ) {
        Text(text = "Ganti")
    }
}

/**
 * "Coba Lagi" button that re-opens the file picker after a failed upload (R7.6).
 * Extracted to a separate composable so [rememberKpFilePicker] is called
 * unconditionally at the composable level (Compose rules).
 */
@Composable
private fun CobalagiButton(
    kategori: KategoriBerkas,
    mimeType: String,
    onFilePicked: (Uri, KategoriBerkas) -> Unit,
) {
    val launch = com.sistemkp.app.designsystem.components.rememberKpFilePicker(
        mimeType = mimeType,
        onFilePicked = { uri -> onFilePicked(uri, kategori) },
    )
    OutlinedButton(onClick = launch) {
        Text(text = "Coba Lagi")
    }
}

// ── Domain → Placeholder mapper ───────────────────────────────────────────────

/**
 * Maps the domain [com.sistemkp.domain.model.StatusVerifikasi] to the UI
 * placeholder enum used by [KpStatusChip].
 *
 * TODO: Remove once KpStatusChip accepts the domain type directly (task 3.3).
 */
private fun com.sistemkp.domain.model.StatusVerifikasi.toPlaceholder(): StatusVerifikasiPlaceholder =
    when (this) {
        com.sistemkp.domain.model.StatusVerifikasi.MENUNGGU     -> StatusVerifikasiPlaceholder.MENUNGGU
        com.sistemkp.domain.model.StatusVerifikasi.DIVERIFIKASI -> StatusVerifikasiPlaceholder.DIVERIFIKASI
        com.sistemkp.domain.model.StatusVerifikasi.DITOLAK      -> StatusVerifikasiPlaceholder.DITOLAK
        com.sistemkp.domain.model.StatusVerifikasi.REVISI       -> StatusVerifikasiPlaceholder.REVISI
    }
