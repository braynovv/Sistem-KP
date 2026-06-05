package com.sistemkp.app.designsystem.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Navigation item descriptor for [KpBottomNav].
 *
 * @param route        Route string used by the NavController.
 * @param label        Human-readable label shown below the icon.
 * @param icon         Icon shown when the item is NOT selected.
 * @param selectedIcon Icon shown when the item IS selected (defaults to [icon]).
 */
data class KpNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)

/**
 * Reusable bottom navigation bar wrapping Material 3 [NavigationBar].
 *
 * Supports all four role-specific tab configurations defined in the design doc:
 * Mahasiswa (4 tabs), Tendik (4 tabs), Koordinator (4 tabs), Admin (4 tabs).
 *
 * @param items          Ordered list of [KpNavItem] to display.
 * @param selectedRoute  Route of the currently active destination.
 * @param onItemSelected Callback invoked with the route when a tab is tapped.
 * @param modifier       Optional [Modifier] applied to the bar.
 *
 * Requirements: 27.3
 */
@Composable
fun KpBottomNav(
    items: List<KpNavItem>,
    selectedRoute: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier) {
        items.forEach { item ->
            val selected = item.route == selectedRoute
            NavigationBarItem(
                selected = selected,
                onClick = { onItemSelected(item.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.icon,
                        contentDescription = item.label,
                    )
                },
                label = { Text(text = item.label) },
            )
        }
    }
}
