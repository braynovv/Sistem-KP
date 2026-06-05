package com.sistemkp.app.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sistemkp.app.designsystem.spacing

/**
 * Elevated card wrapper for the KP app.
 *
 * Provides a consistent card surface with [MaterialTheme.spacing.l] padding
 * applied to the inner [Column]. When [onClick] is non-null the card is
 * rendered as a clickable [ElevatedCard]; otherwise it is static.
 *
 * @param modifier  Optional [Modifier] applied to the card.
 * @param onClick   Optional click callback. Pass `null` for a non-clickable card.
 * @param content   Composable content rendered inside a [ColumnScope].
 *
 * Requirements: 27.3
 */
@Composable
fun KpCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = MaterialTheme.spacing

    if (onClick != null) {
        ElevatedCard(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(spacing.l),
                content = content,
            )
        }
    } else {
        ElevatedCard(
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(spacing.l),
                content = content,
            )
        }
    }
}
