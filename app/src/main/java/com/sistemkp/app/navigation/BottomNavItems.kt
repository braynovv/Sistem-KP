package com.sistemkp.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import com.sistemkp.app.designsystem.components.KpNavItem

/**
 * Bottom navigation item definitions per peran.
 *
 * Setiap object menyediakan daftar [KpNavItem] yang digunakan oleh
 * [KpScaffoldWithBottomNav] untuk menampilkan tab navigasi bawah yang
 * sesuai dengan peran pengguna yang sedang aktif.
 *
 * Requirements: 5.1, 5.2, 5.3, 5.4
 */

/** Bottom nav tabs untuk peran Mahasiswa (4 tab). */
object MahasiswaBottomNav {
    fun items(): List<KpNavItem> = listOf(
        KpNavItem(
            route = NavRoutes.DASHBOARD_MAHASISWA,
            label = "Beranda",
            icon = Icons.Default.Home,
        ),
        KpNavItem(
            route = NavRoutes.STATUS_PENDAFTARAN,
            label = "Status KP",
            icon = Icons.Default.CheckCircle,
        ),
        KpNavItem(
            route = NavRoutes.RIWAYAT_PERMOHONAN,
            label = "Riwayat",
            icon = Icons.Default.History,
        ),
        KpNavItem(
            route = NavRoutes.PROFIL,
            label = "Profil",
            icon = Icons.Default.Person,
        ),
    )
}

/** Bottom nav tabs untuk peran Tendik (4 tab). */
object TendikBottomNav {
    fun items(): List<KpNavItem> = listOf(
        KpNavItem(
            route = NavRoutes.DASHBOARD_TENDIK,
            label = "Beranda",
            icon = Icons.Default.Home,
        ),
        KpNavItem(
            route = NavRoutes.ANTREAN_VERIFIKASI,
            label = "Antrean",
            icon = Icons.Default.List,
        ),
        KpNavItem(
            route = NavRoutes.RIWAYAT_TENDIK,
            label = "Riwayat",
            icon = Icons.Default.History,
        ),
        KpNavItem(
            route = NavRoutes.PROFIL,
            label = "Profil",
            icon = Icons.Default.Person,
        ),
    )
}

/** Bottom nav tabs untuk peran Koordinator KP (4 tab). */
object KoordinatorBottomNav {
    fun items(): List<KpNavItem> = listOf(
        KpNavItem(
            route = NavRoutes.DASHBOARD_KOORDINATOR,
            label = "Beranda",
            icon = Icons.Default.Home,
        ),
        KpNavItem(
            route = NavRoutes.DAFTAR_PERMOHONAN_SAH,
            label = "Daftar Sah",
            icon = Icons.Default.CheckCircle,
        ),
        KpNavItem(
            route = NavRoutes.RIWAYAT_KOORDINATOR,
            label = "Riwayat",
            icon = Icons.Default.History,
        ),
        KpNavItem(
            route = NavRoutes.PROFIL,
            label = "Profil",
            icon = Icons.Default.Person,
        ),
    )
}

/** Bottom nav tabs untuk peran Admin (4 tab). */
object AdminBottomNav {
    fun items(): List<KpNavItem> = listOf(
        KpNavItem(
            route = NavRoutes.DASHBOARD_ADMIN,
            label = "Beranda",
            icon = Icons.Default.Home,
        ),
        KpNavItem(
            route = NavRoutes.LIST_AKUN_MAHASISWA,
            label = "Mahasiswa",
            icon = Icons.Default.People,
        ),
        KpNavItem(
            route = NavRoutes.LIST_DOSEN,
            label = "Dosen",
            icon = Icons.Default.School,
        ),
        KpNavItem(
            route = NavRoutes.PROFIL,
            label = "Profil",
            icon = Icons.Default.Person,
        ),
    )
}
