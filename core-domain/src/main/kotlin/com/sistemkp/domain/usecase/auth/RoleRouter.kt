package com.sistemkp.domain.usecase.auth

import com.sistemkp.domain.model.Admin
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.model.Tendik
import com.sistemkp.domain.model.User

/**
 * Destinasi navigasi yang ditentukan berdasarkan peran pengguna setelah login.
 *
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.6
 */
sealed class RoleDestination {

    /** Dashboard untuk pengguna berperan Mahasiswa (R5.1). */
    object DashboardMahasiswa : RoleDestination()

    /** Dashboard untuk pengguna berperan Tendik (R5.2). */
    object DashboardTendik : RoleDestination()

    /**
     * Dashboard untuk pengguna berperan Koordinator KP
     * (Dosen dengan `isKoordinator == true`, R5.3).
     */
    object DashboardKoordinator : RoleDestination()

    /** Dashboard untuk pengguna berperan Admin (R5.4). */
    object DashboardAdmin : RoleDestination()

    /**
     * Destinasi untuk Dosen biasa (`isKoordinator == false`) yang tidak
     * memiliki halaman aplikasi pada versi MVP ini.
     *
     * UI SHALL menampilkan pesan netral bahwa akun terdaftar sebagai Dosen
     * biasa namun belum memiliki halaman aplikasi, beserta tombol Logout.
     * (Catatan desain: R5 tidak mencakup Dosen non-Koordinator; ini adalah
     * penanganan graceful untuk kasus tersebut.)
     */
    object AccessDenied : RoleDestination()
}

/**
 * Memetakan [User] ke [RoleDestination] yang sesuai setelah login berhasil.
 *
 * Aturan pemetaan:
 * - [Mahasiswa]                          → [RoleDestination.DashboardMahasiswa]
 * - [Tendik]                             → [RoleDestination.DashboardTendik]
 * - [Dosen] dengan `isKoordinator=true`  → [RoleDestination.DashboardKoordinator]
 * - [Dosen] dengan `isKoordinator=false` → [RoleDestination.AccessDenied]
 * - [Admin]                              → [RoleDestination.DashboardAdmin]
 *
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.6
 */
object RoleRouter {

    /**
     * Menentukan destinasi navigasi berdasarkan tipe dan atribut [user].
     *
     * @param user Pengguna yang telah berhasil login dan tervalidasi aktif.
     * @return [RoleDestination] yang sesuai dengan peran pengguna.
     */
    fun route(user: User): RoleDestination = when (user) {
        is Mahasiswa -> RoleDestination.DashboardMahasiswa
        is Tendik    -> RoleDestination.DashboardTendik
        is Dosen     -> if (user.isKoordinator) {
            RoleDestination.DashboardKoordinator
        } else {
            RoleDestination.AccessDenied
        }
        is Admin     -> RoleDestination.DashboardAdmin
    }
}
