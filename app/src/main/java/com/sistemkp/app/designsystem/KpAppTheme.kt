package com.sistemkp.app.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Root Material 3 theme for the KP app.
 *
 * - Detects system dark/light mode via [isSystemInDarkTheme].
 * - Applies [KpLightColorScheme] or [KpDarkColorScheme] accordingly.
 * - Wraps [content] in [MaterialTheme] with [KpTypography] and [KpShapes].
 * - Provides [LocalSpacing] so any composable in the tree can access spacing
 *   tokens via `MaterialTheme.spacing` or `LocalSpacing.current`.
 *
 * Requirements: 27.3
 */
@Composable
fun KpAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) KpDarkColorScheme else KpLightColorScheme

    CompositionLocalProvider(LocalSpacing provides defaultSpacing) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KpTypography,
            shapes = KpShapes,
            content = content,
        )
    }
}

/**
 * Convenience extension to access [Spacing] tokens from any composable scope
 * that has a [MaterialTheme] ancestor.
 *
 * Usage:
 * ```kotlin
 * val spacing = MaterialTheme.spacing
 * Modifier.padding(horizontal = spacing.l)
 * ```
 */
val MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current
