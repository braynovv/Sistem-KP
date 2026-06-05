package com.sistemkp.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.sistemkp.app.designsystem.components.KpBottomNav
import com.sistemkp.app.designsystem.components.KpNavItem

/**
 * Scaffold wrapper yang menampilkan [KpBottomNav] secara kondisional berdasarkan
 * destinasi saat ini di [navController].
 *
 * Bottom navigation hanya ditampilkan untuk layar-layar yang termasuk dalam
 * tab utama per peran. Layar auth (login, lupa kata sandi, ganti kata sandi)
 * dan layar detail (detail pengajuan, detail verifikasi, dll.) tidak menampilkan
 * bottom navigation.
 *
 * Logika penentuan tab:
 * - Jika route saat ini termasuk dalam tab Mahasiswa → tampilkan [MahasiswaBottomNav]
 * - Jika route saat ini termasuk dalam tab Tendik → tampilkan [TendikBottomNav]
 * - Jika route saat ini termasuk dalam tab Koordinator → tampilkan [KoordinatorBottomNav]
 * - Jika route saat ini termasuk dalam tab Admin → tampilkan [AdminBottomNav]
 * - Selain itu → tidak tampilkan bottom navigation
 *
 * @param navController NavHostController yang digunakan untuk membaca destinasi aktif
 *                      dan menavigasi saat tab ditekan.
 * @param content       Konten utama yang dibungkus oleh Scaffold ini.
 *
 * Requirements: 5.1, 5.2, 5.3, 5.4
 */
@Composable
fun KpScaffoldWithBottomNav(
    navController: NavHostController,
    content: @Composable (Modifier) -> Unit,
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Tentukan daftar tab dan route yang dipilih berdasarkan route saat ini
    val bottomNavConfig = resolveBottomNavConfig(currentRoute)

    Scaffold(
        bottomBar = {
            if (bottomNavConfig != null) {
                KpBottomNav(
                    items = bottomNavConfig.items,
                    selectedRoute = bottomNavConfig.selectedRoute,
                    onItemSelected = { route ->
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                // Pop ke dashboard peran agar back stack tidak menumpuk
                                popUpTo(bottomNavConfig.rootRoute) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            content(Modifier)
        }
    }
}

/**
 * Konfigurasi bottom navigation yang berisi daftar tab, route yang dipilih,
 * dan root route untuk popUpTo.
 */
private data class BottomNavConfig(
    val items: List<KpNavItem>,
    val selectedRoute: String,
    val rootRoute: String,
)

/**
 * Menentukan konfigurasi bottom navigation berdasarkan [currentRoute].
 *
 * Mengembalikan `null` jika route saat ini tidak memerlukan bottom navigation
 * (misalnya layar auth atau layar detail).
 */
private fun resolveBottomNavConfig(currentRoute: String?): BottomNavConfig? {
    if (currentRoute == null) return null

    val mahasiswaRoutes = setOf(
        NavRoutes.DASHBOARD_MAHASISWA,
        NavRoutes.STATUS_PENDAFTARAN,
        NavRoutes.RIWAYAT_PERMOHONAN,
        NavRoutes.PROFIL,
    )

    val tendikRoutes = setOf(
        NavRoutes.DASHBOARD_TENDIK,
        NavRoutes.ANTREAN_VERIFIKASI,
        NavRoutes.RIWAYAT_TENDIK,
        // PROFIL sudah di mahasiswaRoutes; tendik juga pakai PROFIL
    )

    val koordinatorRoutes = setOf(
        NavRoutes.DASHBOARD_KOORDINATOR,
        NavRoutes.DAFTAR_PERMOHONAN_SAH,
        NavRoutes.RIWAYAT_KOORDINATOR,
    )

    val adminRoutes = setOf(
        NavRoutes.DASHBOARD_ADMIN,
        NavRoutes.LIST_AKUN_MAHASISWA,
        NavRoutes.LIST_DOSEN,
    )

    return when {
        currentRoute in mahasiswaRoutes -> BottomNavConfig(
            items = MahasiswaBottomNav.items(),
            selectedRoute = currentRoute,
            rootRoute = NavRoutes.DASHBOARD_MAHASISWA,
        )
        currentRoute in tendikRoutes -> BottomNavConfig(
            items = TendikBottomNav.items(),
            selectedRoute = currentRoute,
            rootRoute = NavRoutes.DASHBOARD_TENDIK,
        )
        currentRoute in koordinatorRoutes -> BottomNavConfig(
            items = KoordinatorBottomNav.items(),
            selectedRoute = currentRoute,
            rootRoute = NavRoutes.DASHBOARD_KOORDINATOR,
        )
        currentRoute in adminRoutes -> BottomNavConfig(
            items = AdminBottomNav.items(),
            selectedRoute = currentRoute,
            rootRoute = NavRoutes.DASHBOARD_ADMIN,
        )
        else -> null
    }
}
