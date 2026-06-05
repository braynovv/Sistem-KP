package com.sistemkp.app.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.sistemkp.domain.usecase.auth.RoleDestination

/**
 * Composable yang membaca [destination] dan segera menavigasi ke dashboard
 * yang sesuai untuk destinasi valid, atau menampilkan layar fallback untuk
 * kasus yang tidak memiliki halaman aplikasi.
 *
 * Destinasi valid (DashboardMahasiswa, DashboardTendik, DashboardKoordinator,
 * DashboardAdmin) langsung meneruskan navigasi via [onNavigateToDashboard].
 *
 * Destinasi [RoleDestination.AccessDenied] menampilkan [DosenAccessDeniedScreen]
 * — layar netral untuk Dosen non-Koordinator yang belum memiliki halaman
 * aplikasi pada versi MVP ini.
 *
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.6
 */
@Composable
fun RoleRouterScreen(
    destination: RoleDestination,
    onNavigateToDashboard: (RoleDestination) -> Unit,
    onLogout: () -> Unit,
) {
    when (destination) {
        is RoleDestination.DashboardMahasiswa,
        is RoleDestination.DashboardTendik,
        is RoleDestination.DashboardKoordinator,
        is RoleDestination.DashboardAdmin -> {
            // Navigasi segera ke dashboard yang sesuai.
            // LaunchedEffect memastikan navigasi hanya dipicu sekali per
            // perubahan destination, bukan setiap recomposition.
            LaunchedEffect(destination) {
                onNavigateToDashboard(destination)
            }
        }

        is RoleDestination.AccessDenied -> {
            // Dosen non-Koordinator: tampilkan layar fallback netral.
            DosenAccessDeniedScreen(onLogout = onLogout)
        }
    }
}
