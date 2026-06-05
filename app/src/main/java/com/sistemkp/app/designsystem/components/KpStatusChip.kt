package com.sistemkp.app.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sistemkp.app.designsystem.SuccessLight
import com.sistemkp.app.designsystem.WarningLight

// ── Status placeholder enums ──────────────────────────────────────────────────
// TODO: Replace with domain models from core-domain once task 3.2 and 3.3 are
//       implemented. These stubs mirror the exact values defined in design.md
//       so that call-sites can be migrated with a simple import swap.

/**
 * Placeholder for `StatusPermohonan` from `core-domain`.
 * Values: DIAJUKAN, SEDANG_DIVERIFIKASI, REVISI, DITOLAK, SAH, DIPLOTTING, SELESAI.
 * Design doc § State Machine StatusPermohonan.
 */
enum class StatusPermohonanPlaceholder {
    DIAJUKAN,
    SEDANG_DIVERIFIKASI,
    REVISI,
    DITOLAK,
    SAH,
    DIPLOTTING,
    SELESAI,
}

/**
 * Placeholder for `StatusVerifikasi` from `core-domain`.
 * Values: MENUNGGU, DIVERIFIKASI, DITOLAK, REVISI.
 * Design doc § State Machine StatusVerifikasi.
 */
enum class StatusVerifikasiPlaceholder {
    MENUNGGU,
    DIVERIFIKASI,
    DITOLAK,
    REVISI,
}

// ── Core chip composable ──────────────────────────────────────────────────────

/**
 * Base status chip that renders a label with explicit container and content
 * colors. All higher-level overloads delegate to this composable.
 *
 * Uses [AssistChip] from Material 3 with custom [AssistChipDefaults.assistChipColors]
 * so the chip is non-interactive (no ripple on click) by default.
 *
 * @param label          Text displayed inside the chip.
 * @param containerColor Background color of the chip.
 * @param contentColor   Text/icon color inside the chip.
 * @param modifier       Optional [Modifier].
 *
 * Requirements: 5.5, 27.3
 */
@Composable
fun KpStatusChip(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    AssistChip(
        onClick = {},
        label = { Text(text = label, style = MaterialTheme.typography.labelMedium) },
        modifier = modifier,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = containerColor,
            labelColor = contentColor,
        ),
        border = AssistChipDefaults.assistChipBorder(
            enabled = true,
            borderColor = containerColor,
        ),
    )
}

// ── StatusPermohonan overload ─────────────────────────────────────────────────

/**
 * Convenience overload that maps [StatusPermohonanPlaceholder] to the correct
 * label and color pair defined in design.md § Status Color Mapping.
 *
 * Color mapping:
 * - DIAJUKAN            → outline (grey)
 * - SEDANG_DIVERIFIKASI → primary (Navy)
 * - REVISI              → warning (Orange)
 * - DITOLAK             → error (Red)
 * - SAH                 → success (Green)
 * - DIPLOTTING          → secondary (Teal)
 * - SELESAI             → secondary (Teal)
 *
 * TODO: Replace parameter type with `StatusPermohonan` from core-domain once
 *       task 3.2 is complete.
 */
@Composable
fun KpStatusChip(
    status: StatusPermohonanPlaceholder,
    modifier: Modifier = Modifier,
) {
    val (label, containerColor, contentColor) = statusPermohonanChipColors(status)
    KpStatusChip(
        label = label,
        containerColor = containerColor,
        contentColor = contentColor,
        modifier = modifier,
    )
}

@Composable
private fun statusPermohonanChipColors(
    status: StatusPermohonanPlaceholder,
): Triple<String, Color, Color> {
    val cs = MaterialTheme.colorScheme
    return when (status) {
        StatusPermohonanPlaceholder.DIAJUKAN -> Triple(
            "Diajukan",
            cs.surfaceVariant,
            cs.onSurfaceVariant,
        )
        StatusPermohonanPlaceholder.SEDANG_DIVERIFIKASI -> Triple(
            "Sedang Diverifikasi",
            cs.primaryContainer,
            cs.onPrimaryContainer,
        )
        StatusPermohonanPlaceholder.REVISI -> Triple(
            "Revisi",
            WarningLight.copy(alpha = 0.15f),
            WarningLight,
        )
        StatusPermohonanPlaceholder.DITOLAK -> Triple(
            "Ditolak",
            cs.errorContainer,
            cs.onErrorContainer,
        )
        StatusPermohonanPlaceholder.SAH -> Triple(
            "Sah",
            SuccessLight.copy(alpha = 0.15f),
            SuccessLight,
        )
        StatusPermohonanPlaceholder.DIPLOTTING -> Triple(
            "Diplotting",
            cs.secondaryContainer,
            cs.onSecondaryContainer,
        )
        StatusPermohonanPlaceholder.SELESAI -> Triple(
            "Selesai",
            cs.secondaryContainer,
            cs.onSecondaryContainer,
        )
    }
}

// ── StatusVerifikasi overload ─────────────────────────────────────────────────

/**
 * Convenience overload that maps [StatusVerifikasiPlaceholder] to the correct
 * label and color pair.
 *
 * Color mapping:
 * - MENUNGGU    → outline (grey)
 * - DIVERIFIKASI → success (Green)
 * - DITOLAK     → error (Red)
 * - REVISI      → warning (Orange)
 *
 * TODO: Replace parameter type with `StatusVerifikasi` from core-domain once
 *       task 3.3 is complete.
 */
@Composable
fun KpStatusChip(
    status: StatusVerifikasiPlaceholder,
    modifier: Modifier = Modifier,
) {
    val (label, containerColor, contentColor) = statusVerifikasiChipColors(status)
    KpStatusChip(
        label = label,
        containerColor = containerColor,
        contentColor = contentColor,
        modifier = modifier,
    )
}

@Composable
private fun statusVerifikasiChipColors(
    status: StatusVerifikasiPlaceholder,
): Triple<String, Color, Color> {
    val cs = MaterialTheme.colorScheme
    return when (status) {
        StatusVerifikasiPlaceholder.MENUNGGU -> Triple(
            "Menunggu",
            cs.surfaceVariant,
            cs.onSurfaceVariant,
        )
        StatusVerifikasiPlaceholder.DIVERIFIKASI -> Triple(
            "Diverifikasi",
            SuccessLight.copy(alpha = 0.15f),
            SuccessLight,
        )
        StatusVerifikasiPlaceholder.DITOLAK -> Triple(
            "Ditolak",
            cs.errorContainer,
            cs.onErrorContainer,
        )
        StatusVerifikasiPlaceholder.REVISI -> Triple(
            "Revisi",
            WarningLight.copy(alpha = 0.15f),
            WarningLight,
        )
    }
}

// ── KpNotificationBadge ───────────────────────────────────────────────────────

/**
 * Notification badge that displays an unread count.
 *
 * - count ≤ 0  → badge is hidden (no badge rendered).
 * - 1 ≤ count ≤ 98 → badge shows the exact count.
 * - count ≥ 99 → badge shows "99+" (R5.5, design.md § KpNotificationBadge).
 *
 * Wrap any icon composable with this to add the badge:
 * ```kotlin
 * KpNotificationBadge(count = unreadCount) {
 *     Icon(Icons.Default.Notifications, contentDescription = "Notifikasi")
 * }
 * ```
 *
 * @param count   Number of unread notifications.
 * @param modifier Optional [Modifier] applied to the [BadgedBox].
 * @param content  The icon or composable to badge.
 *
 * Requirements: 5.5, 27.3
 */
@Composable
fun KpNotificationBadge(
    count: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    BadgedBox(
        modifier = modifier,
        badge = {
            if (count > 0) {
                Badge {
                    val badgeText = if (count >= 99) "99+" else count.toString()
                    Text(text = badgeText)
                }
            }
        },
    ) {
        content()
    }
}

/**
 * Standalone notification badge (no wrapped content).
 *
 * Renders a [Badge] with the unread count, or nothing when [count] ≤ 0.
 * Useful when you need to position the badge independently.
 *
 * @param count    Number of unread notifications.
 * @param modifier Optional [Modifier].
 *
 * Requirements: 5.5, 27.3
 */
@Composable
fun KpNotificationBadge(
    count: Int,
    modifier: Modifier = Modifier,
) {
    if (count > 0) {
        val badgeText = if (count >= 99) "99+" else count.toString()
        Badge(modifier = modifier) {
            Text(text = badgeText)
        }
    } else {
        // Render an invisible placeholder to preserve layout space if needed.
        Box(modifier = modifier.size(0.dp).padding(0.dp))
    }
}
