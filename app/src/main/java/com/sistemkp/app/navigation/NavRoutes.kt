package com.sistemkp.app.navigation

/**
 * Konstanta route navigasi untuk seluruh graph per peran.
 *
 * Requirements: 5.1, 5.2, 5.3, 5.4
 */
object NavRoutes {
    // Auth
    const val LOGIN = "login"
    const val LUPA_KATA_SANDI = "lupa_kata_sandi"
    const val GANTI_KATA_SANDI = "ganti_kata_sandi"

    // Mahasiswa
    const val DASHBOARD_MAHASISWA = "dashboard_mahasiswa"
    const val PENDAFTARAN_KP = "pendaftaran_kp"
    const val STATUS_PENDAFTARAN = "status_pendaftaran"
    const val DETAIL_PENGAJUAN = "detail_pengajuan/{berkasId}"
    const val UPLOAD_BERKAS_PENGGANTI = "upload_berkas_pengganti/{berkasId}"
    const val NOTIFIKASI = "notifikasi"
    const val RIWAYAT_PERMOHONAN = "riwayat_permohonan"
    const val PROFIL = "profil"

    // Tendik
    const val DASHBOARD_TENDIK = "dashboard_tendik"
    const val ANTREAN_VERIFIKASI = "antrean_verifikasi"
    const val DETAIL_VERIFIKASI = "detail_verifikasi/{permohonanId}"
    const val DETAIL_VERIFIKASI_LANJUTAN = "detail_verifikasi_lanjutan/{permohonanId}/{berkasId}"
    const val RIWAYAT_TENDIK = "riwayat_tendik"

    // Koordinator
    const val DASHBOARD_KOORDINATOR = "dashboard_koordinator"
    const val DAFTAR_PERMOHONAN_SAH = "daftar_permohonan_sah"
    const val PLOTTING_DOSBING = "plotting_dosbing/{permohonanId}"
    const val RIWAYAT_KOORDINATOR = "riwayat_koordinator"

    // Admin
    const val DASHBOARD_ADMIN = "dashboard_admin"
    const val LIST_AKUN_MAHASISWA = "list_akun_mahasiswa"
    const val LIST_DOSEN = "list_dosen"
    const val TAMBAH_MAHASISWA = "tambah_mahasiswa"
    const val TAMBAH_DOSEN = "tambah_dosen"
    const val EDIT_MAHASISWA = "edit_mahasiswa/{uid}"
    const val EDIT_DOSEN = "edit_dosen/{uid}"

    // Helper functions for routes with args
    fun detailPengajuan(berkasId: String) = "detail_pengajuan/$berkasId"
    fun uploadBerkasPengganti(berkasId: String) = "upload_berkas_pengganti/$berkasId"
    fun detailVerifikasi(permohonanId: String) = "detail_verifikasi/$permohonanId"
    fun detailVerifikasiLanjutan(permohonanId: String, berkasId: String) =
        "detail_verifikasi_lanjutan/$permohonanId/$berkasId"
    fun plottingDosbing(permohonanId: String) = "plotting_dosbing/$permohonanId"
    fun editMahasiswa(uid: String) = "edit_mahasiswa/$uid"
    fun editDosen(uid: String) = "edit_dosen/$uid"
}
