package com.sistemkp.app.designsystem

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing token set for the KP app.
 *
 * Spec (design.md § Spacing Tokens):
 *   xxs=2dp, xs=4dp, s=8dp, m=12dp, l=16dp, xl=24dp, xxl=32dp, xxxl=48dp
 *
 * Naming convention follows the design doc exactly so that call-sites can
 * reference tokens by their documented names (e.g. `spacing.l` for the
 * standard 16dp screen margin).
 */
data class Spacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val s: Dp = 8.dp,
    val m: Dp = 12.dp,
    val l: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 48.dp,
)

/** Singleton default instance used as the initial value of [LocalSpacing]. */
val defaultSpacing = Spacing()

/**
 * CompositionLocal that provides [Spacing] tokens throughout the Compose tree.
 *
 * Access via `MaterialTheme.spacing` (extension defined in [KpAppTheme.kt]) or
 * directly via `LocalSpacing.current`.
 */
val LocalSpacing = compositionLocalOf { defaultSpacing }
