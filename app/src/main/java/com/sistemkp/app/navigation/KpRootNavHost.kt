package com.sistemkp.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sistemkp.app.ui.admin.DashboardAdminScreen
import com.sistemkp.app.ui.admin.EditDosenScreen
import com.sistemkp.app.ui.admin.EditMahasiswaScreen
import com.sistemkp.app.ui.admin.ListAkunMahasiswaScreen
import com.sistemkp.app.ui.admin.ListDosenScreen
import com.sistemkp.app.ui.admin.TambahDosenScreen
import com.sistemkp.app.ui.admin.TambahMahasiswaScreen
import com.sistemkp.app.ui.auth.DosenAccessDeniedScreen
import com.sistemkp.app.ui.auth.GantiKataSandiScreen
import com.sistemkp.app.ui.auth.LoginScreen
import com.sistemkp.app.ui.auth.LupaKataSandiScreen
import com.sistemkp.app.ui.koordinator.DaftarPermohonanSahScreen
import com.sistemkp.app.ui.koordinator.DashboardKoordinatorScreen
import com.sistemkp.app.ui.koordinator.PlottingDosbingScreen
import com.sistemkp.app.ui.koordinator.RiwayatKoordinatorScreen
import com.sistemkp.app.ui.mahasiswa.DashboardMahasiswaScreen
import com.sistemkp.app.ui.mahasiswa.DetailPengajuanScreen
import com.sistemkp.app.ui.mahasiswa.PendaftaranKPScreen
import com.sistemkp.app.ui.mahasiswa.RiwayatPermohonanScreen
import com.sistemkp.app.ui.mahasiswa.StatusPendaftaranScreen
import com.sistemkp.app.ui.mahasiswa.UploadBerkasPenggantiScreen
import com.sistemkp.app.ui.notifikasi.NotifikasiScreen
import com.sistemkp.app.ui.profil.ProfilScreen
import com.sistemkp.app.ui.tendik.AntreanVerifikasiScreen
import com.sistemkp.app.ui.tendik.DashboardTendikScreen
import com.sistemkp.app.ui.tendik.DetailVerifikasiLanjutanScreen
import com.sistemkp.app.ui.tendik.DetailVerifikasiScreen
import com.sistemkp.app.ui.tendik.RiwayatTendikScreen
import com.sistemkp.domain.usecase.auth.RoleDestination

/**
 * Root navigation host yang mengelola seluruh graph navigasi per peran.
 *
 * Struktur navigasi:
 * - Mulai dari Auth graph (LoginScreen)
 * - Setelah login, diarahkan ke graph yang sesuai berdasarkan [RoleDestination]
 * - Setiap peran memiliki destinasi-destinasi tersendiri dalam NavHost yang sama (flat graph)
 *
 * Deep link dari FCM notification ditangani melalui [handleDeepLink].
 *
 * Requirements: 5.1, 5.2, 5.3, 5.4
 */
@Composable
fun KpRootNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = NavRoutes.LOGIN) {

        // ── Auth graph ────────────────────────────────────────────────────────
        composable(NavRoutes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { destination ->
                    when (destination) {
                        is RoleDestination.DashboardMahasiswa ->
                            navController.navigate(NavRoutes.DASHBOARD_MAHASISWA) {
                                popUpTo(NavRoutes.LOGIN) { inclusive = true }
                            }
                        is RoleDestination.DashboardTendik ->
                            navController.navigate(NavRoutes.DASHBOARD_TENDIK) {
                                popUpTo(NavRoutes.LOGIN) { inclusive = true }
                            }
                        is RoleDestination.DashboardKoordinator ->
                            navController.navigate(NavRoutes.DASHBOARD_KOORDINATOR) {
                                popUpTo(NavRoutes.LOGIN) { inclusive = true }
                            }
                        is RoleDestination.DashboardAdmin ->
                            navController.navigate(NavRoutes.DASHBOARD_ADMIN) {
                                popUpTo(NavRoutes.LOGIN) { inclusive = true }
                            }
                        is RoleDestination.AccessDenied ->
                            navController.navigate("access_denied") {
                                popUpTo(NavRoutes.LOGIN) { inclusive = true }
                            }
                    }
                },
                onForgotPassword = { navController.navigate(NavRoutes.LUPA_KATA_SANDI) },
            )
        }

        composable(NavRoutes.LUPA_KATA_SANDI) {
            LupaKataSandiScreen(onBack = { navController.popBackStack() })
        }

        composable(NavRoutes.GANTI_KATA_SANDI) {
            GantiKataSandiScreen(
                onSuccess = { navController.popBackStack() },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable("access_denied") {
            DosenAccessDeniedScreen(
                onLogout = {
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        // ── Mahasiswa graph ───────────────────────────────────────────────────
        composable(NavRoutes.DASHBOARD_MAHASISWA) {
            DashboardMahasiswaScreen(
                onNavigateToStatus = { navController.navigate(NavRoutes.STATUS_PENDAFTARAN) },
                onNavigateToPendaftaran = { navController.navigate(NavRoutes.PENDAFTARAN_KP) },
                onNavigateToNotifikasi = { navController.navigate(NavRoutes.NOTIFIKASI) },
                onNavigateToProfil = { navController.navigate(NavRoutes.PROFIL) },
            )
        }

        composable(NavRoutes.PENDAFTARAN_KP) {
            PendaftaranKPScreen(
                onSuccess = {
                    navController.navigate(NavRoutes.STATUS_PENDAFTARAN) {
                        popUpTo(NavRoutes.PENDAFTARAN_KP) { inclusive = true }
                    }
                },
                onNavigateUp = { navController.popBackStack() },
                onViewStatus = { navController.navigate(NavRoutes.STATUS_PENDAFTARAN) },
            )
        }

        composable(NavRoutes.STATUS_PENDAFTARAN) {
            StatusPendaftaranScreen(
                onNavigateUp = { navController.popBackStack() },
                onNavigateToDetail = { berkasId ->
                    navController.navigate(NavRoutes.detailPengajuan(berkasId))
                },
            )
        }

        composable(NavRoutes.DETAIL_PENGAJUAN) { backStackEntry ->
            val berkasId = backStackEntry.arguments?.getString("berkasId") ?: return@composable
            DetailPengajuanScreen(
                berkasId = berkasId,
                onNavigateUp = { navController.popBackStack() },
                onNavigateToReplace = { id ->
                    navController.navigate(NavRoutes.uploadBerkasPengganti(id))
                },
            )
        }

        composable(NavRoutes.UPLOAD_BERKAS_PENGGANTI) { backStackEntry ->
            val berkasId = backStackEntry.arguments?.getString("berkasId") ?: return@composable
            UploadBerkasPenggantiScreen(
                berkasId = berkasId,
                onSuccess = { navController.popBackStack() },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.NOTIFIKASI) {
            NotifikasiScreen(
                onNavigateUp = { navController.popBackStack() },
                onDeepLink = { url -> handleDeepLink(navController, url) },
            )
        }

        composable(NavRoutes.RIWAYAT_PERMOHONAN) {
            RiwayatPermohonanScreen(onNavigateUp = { navController.popBackStack() })
        }

        composable(NavRoutes.PROFIL) {
            ProfilScreen(
                onNavigateToGantiKataSandi = { navController.navigate(NavRoutes.GANTI_KATA_SANDI) },
                onLogout = {
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        // ── Tendik graph ──────────────────────────────────────────────────────
        composable(NavRoutes.DASHBOARD_TENDIK) {
            DashboardTendikScreen(
                onNavigateToAntrean = { navController.navigate(NavRoutes.ANTREAN_VERIFIKASI) },
                onNavigateToRiwayat = { navController.navigate(NavRoutes.RIWAYAT_TENDIK) },
                onNavigateToProfil = { navController.navigate(NavRoutes.PROFIL) },
            )
        }

        composable(NavRoutes.ANTREAN_VERIFIKASI) {
            AntreanVerifikasiScreen(
                onNavigateToDetail = { id ->
                    navController.navigate(NavRoutes.detailVerifikasi(id))
                },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.DETAIL_VERIFIKASI) { backStackEntry ->
            val permohonanId =
                backStackEntry.arguments?.getString("permohonanId") ?: return@composable
            DetailVerifikasiScreen(
                permohonanId = permohonanId,
                onNavigateToLanjutan = { pId, bId ->
                    navController.navigate(NavRoutes.detailVerifikasiLanjutan(pId, bId))
                },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.DETAIL_VERIFIKASI_LANJUTAN) { backStackEntry ->
            val permohonanId =
                backStackEntry.arguments?.getString("permohonanId") ?: return@composable
            val berkasId =
                backStackEntry.arguments?.getString("berkasId") ?: return@composable
            DetailVerifikasiLanjutanScreen(
                berkasId = berkasId,
                permohonanId = permohonanId,
                onSuccess = { navController.popBackStack() },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.RIWAYAT_TENDIK) {
            RiwayatTendikScreen(onNavigateUp = { navController.popBackStack() })
        }

        // ── Koordinator graph ─────────────────────────────────────────────────
        composable(NavRoutes.DASHBOARD_KOORDINATOR) {
            DashboardKoordinatorScreen(
                onNavigateToDaftarSah = { navController.navigate(NavRoutes.DAFTAR_PERMOHONAN_SAH) },
                onNavigateToRiwayat = { navController.navigate(NavRoutes.RIWAYAT_KOORDINATOR) },
                onNavigateToProfil = { navController.navigate(NavRoutes.PROFIL) },
            )
        }

        composable(NavRoutes.DAFTAR_PERMOHONAN_SAH) {
            DaftarPermohonanSahScreen(
                onNavigateToPlotting = { id ->
                    navController.navigate(NavRoutes.plottingDosbing(id))
                },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.PLOTTING_DOSBING) { backStackEntry ->
            val permohonanId =
                backStackEntry.arguments?.getString("permohonanId") ?: return@composable
            PlottingDosbingScreen(
                permohonanId = permohonanId,
                onSuccess = { navController.popBackStack() },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.RIWAYAT_KOORDINATOR) {
            RiwayatKoordinatorScreen(onNavigateUp = { navController.popBackStack() })
        }

        // ── Admin graph ───────────────────────────────────────────────────────
        composable(NavRoutes.DASHBOARD_ADMIN) {
            DashboardAdminScreen(
                onNavigateToListMahasiswa = { navController.navigate(NavRoutes.LIST_AKUN_MAHASISWA) },
                onNavigateToListDosen = { navController.navigate(NavRoutes.LIST_DOSEN) },
                onNavigateToTambahMahasiswa = { navController.navigate(NavRoutes.TAMBAH_MAHASISWA) },
                onNavigateToTambahDosen = { navController.navigate(NavRoutes.TAMBAH_DOSEN) },
                onNavigateToProfil = { navController.navigate(NavRoutes.PROFIL) },
            )
        }

        composable(NavRoutes.LIST_AKUN_MAHASISWA) {
            ListAkunMahasiswaScreen(
                onNavigateToEdit = { uid -> navController.navigate(NavRoutes.editMahasiswa(uid)) },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.LIST_DOSEN) {
            ListDosenScreen(
                onNavigateToEdit = { uid -> navController.navigate(NavRoutes.editDosen(uid)) },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.TAMBAH_MAHASISWA) {
            TambahMahasiswaScreen(
                onSuccess = { navController.popBackStack() },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.TAMBAH_DOSEN) {
            TambahDosenScreen(
                onSuccess = { navController.popBackStack() },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.EDIT_MAHASISWA) { backStackEntry ->
            val uid = backStackEntry.arguments?.getString("uid") ?: return@composable
            EditMahasiswaScreen(
                uid = uid,
                onSuccess = { navController.popBackStack() },
                onNavigateUp = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.EDIT_DOSEN) { backStackEntry ->
            val uid = backStackEntry.arguments?.getString("uid") ?: return@composable
            EditDosenScreen(
                uid = uid,
                onSuccess = { navController.popBackStack() },
                onNavigateUp = { navController.popBackStack() },
            )
        }
    }
}

/**
 * Menangani deep link dari FCM notification dan menavigasi ke destinasi yang sesuai.
 *
 * Skema deep link yang didukung:
 * - `kpapp://detail-pengajuan/{berkasId}` → [NavRoutes.DETAIL_PENGAJUAN]
 * - `kpapp://detail-verifikasi/{permohonanId}` → [NavRoutes.DETAIL_VERIFIKASI]
 * - `kpapp://notifikasi` → [NavRoutes.NOTIFIKASI]
 *
 * Requirements: 12.4
 */
private fun handleDeepLink(navController: NavHostController, url: String) {
    when {
        url.startsWith("kpapp://detail-pengajuan/") -> {
            val id = url.removePrefix("kpapp://detail-pengajuan/")
            navController.navigate(NavRoutes.detailPengajuan(id))
        }
        url.startsWith("kpapp://detail-verifikasi/") -> {
            val id = url.removePrefix("kpapp://detail-verifikasi/")
            navController.navigate(NavRoutes.detailVerifikasi(id))
        }
        url == "kpapp://notifikasi" -> {
            navController.navigate(NavRoutes.NOTIFIKASI)
        }
    }
}
