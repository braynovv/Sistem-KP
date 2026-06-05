package com.sistemkp.app.designsystem.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Reusable top app bar wrapping Material 3 [TopAppBar].
 *
 * Uses [MaterialTheme.colorScheme.primary] as the container color to match
 * the KP app brand color (Navy900 / Navy900Dark).
 *
 * @param title       Screen title displayed in the center/start of the bar.
 * @param modifier    Optional [Modifier] applied to the bar.
 * @param navigationIcon  Optional leading icon composable (e.g. back arrow).
 * @param actions     Optional trailing action composable(s) in [RowScope].
 *
 * Requirements: 27.3
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KpAppBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = { Text(text = title) },
        modifier = modifier,
        navigationIcon = { navigationIcon?.invoke() },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}
