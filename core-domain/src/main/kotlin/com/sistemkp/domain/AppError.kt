package com.sistemkp.domain

/**
 * Hierarki error domain untuk seluruh lapisan aplikasi.
 *
 * Setiap subclass merepresentasikan kategori kegagalan yang berbeda sehingga
 * ViewModel dan UI dapat menangani setiap kasus secara eksplisit tanpa
 * bergantung pada pesan string.
 *
 * Catatan: [AppError.Auth] adalah sealed class bersarang agar setiap jenis
 * kegagalan autentikasi dapat dibedakan secara tipe (mis. [Auth.AccountDeactivated]
 * untuk Property 55 — penolakan login akun nonaktif, Requirements 20.6, 21.6).
 * Demikian pula [AppError.Storage] adalah sealed class bersarang untuk
 * membedakan kegagalan unggah, hapus, dan validasi berkas.
 */
sealed class AppError(open val message: String) {

    // -------------------------------------------------------------------------
    // Auth — kegagalan autentikasi dan otorisasi
    // -------------------------------------------------------------------------

    /**
     * Kegagalan yang berkaitan dengan autentikasi pengguna.
     * Digunakan oleh [LoginUseCase], [LogoutUseCase], dan [ChangePasswordUseCase].
     */
    sealed class Auth(override val message: String) : AppError(message) {

        /**
         * Kredensial (email/kata sandi) tidak cocok dengan record pengguna.
         * Requirement 1.2 — pesan: "Email atau kata sandi salah".
         */
        data class InvalidCredentials(
            override val message: String = "Email atau kata sandi salah"
        ) : Auth(message)

        /**
         * Akun ditemukan tetapi field `aktif == false` (soft-deleted).
         * Digunakan oleh [LoginUseCase] setelah validasi field `aktif` di
         * Firestore (Requirements 20.6, 21.6). Property 55.
         */
        data class AccountDeactivated(
            override val message: String = "Akun Anda telah dinonaktifkan. Silakan hubungi Admin."
        ) : Auth(message)

        /**
         * Token sesi kedaluwarsa; pengguna perlu login ulang.
         */
        data class SessionExpired(
            override val message: String = "Sesi telah berakhir, silakan login kembali"
        ) : Auth(message)

        /**
         * Operasi memerlukan pengguna yang sudah login, tetapi tidak ada sesi aktif.
         */
        data class Unauthenticated(
            override val message: String = "Anda belum login"
        ) : Auth(message)
    }

    // -------------------------------------------------------------------------
    // Network — kegagalan konektivitas
    // -------------------------------------------------------------------------

    /**
     * Tidak ada koneksi internet atau permintaan jaringan gagal.
     * Requirement 7.6 — pesan default: "Tidak ada koneksi internet".
     */
    data class Network(
        override val message: String = "Tidak ada koneksi internet"
    ) : AppError(message)

    // -------------------------------------------------------------------------
    // Validation — input tidak valid
    // -------------------------------------------------------------------------

    /**
     * Input pengguna tidak memenuhi aturan validasi domain.
     * Pesan bersifat spesifik per konteks (mis. "Tanggal selesai harus setelah
     * tanggal mulai", "Kuota bimbingan minimal 1").
     */
    data class Validation(
        override val message: String
    ) : AppError(message)

    // -------------------------------------------------------------------------
    // NotFound — entitas tidak ditemukan
    // -------------------------------------------------------------------------

    /**
     * Entitas yang diminta tidak ditemukan di sumber data.
     */
    data class NotFound(
        override val message: String = "Data tidak ditemukan"
    ) : AppError(message)

    // -------------------------------------------------------------------------
    // Permission — akses ditolak
    // -------------------------------------------------------------------------

    /**
     * Pengguna tidak memiliki izin untuk melakukan tindakan yang diminta.
     * Requirement 5.6 — pesan: "Akses ditolak".
     */
    data class Permission(
        override val message: String = "Anda tidak memiliki izin untuk melakukan tindakan ini"
    ) : AppError(message)

    // -------------------------------------------------------------------------
    // IllegalTransition — transisi status tidak valid
    // -------------------------------------------------------------------------

    /**
     * Transisi [StatusPermohonan] atau [StatusVerifikasi] yang diminta tidak
     * diizinkan oleh state machine domain.
     *
     * @param from Nama status asal (mis. "DIAJUKAN").
     * @param to   Nama status tujuan yang tidak valid (mis. "DIPLOTTING").
     */
    data class IllegalTransition(
        val from: String,
        val to: String,
        override val message: String = "Transisi status tidak valid: $from → $to"
    ) : AppError(message)

    // -------------------------------------------------------------------------
    // Storage — kegagalan berkas fisik (Firebase Storage)
    // -------------------------------------------------------------------------

    /**
     * Kegagalan yang berkaitan dengan operasi berkas di Firebase Storage.
     * Requirement 7, 23.
     */
    sealed class Storage(override val message: String) : AppError(message) {

        /**
         * Proses unggah berkas ke Firebase Storage gagal.
         * Requirement 7.6 — pesan: "Unggahan gagal, silakan coba lagi".
         */
        data class UploadFailed(
            override val message: String = "Unggahan gagal, silakan coba lagi"
        ) : Storage(message)

        /**
         * Proses penghapusan berkas fisik dari Firebase Storage gagal.
         * Digunakan oleh [DeleteBerkasUseCase] dengan early-abort strategy
         * (Requirements 23.4, 23.5).
         */
        data class DeleteFailed(
            override val message: String = "Gagal menghapus berkas"
        ) : Storage(message)

        /**
         * Ukuran berkas melebihi batas 5 MB.
         * Requirement 7.4, 23.2 — pesan: "Ukuran file maksimum 5 MB".
         */
        data class FileTooLarge(
            override val message: String = "Ukuran file maksimum 5 MB"
        ) : Storage(message)

        /**
         * Tipe MIME berkas tidak termasuk dalam whitelist yang diterima
         * (application/pdf, image/jpeg, image/png).
         * Requirement 7.2, 7.3 — pesan: "Hanya menerima file PDF, JPG, atau PNG".
         */
        data class InvalidMimeType(
            override val message: String = "Hanya menerima file PDF, JPG, atau PNG"
        ) : Storage(message)
    }

    // -------------------------------------------------------------------------
    // Unknown — kesalahan tak terduga
    // -------------------------------------------------------------------------

    /**
     * Kesalahan yang tidak termasuk kategori di atas; biasanya exception yang
     * tidak diantisipasi dari lapisan Data atau Firebase SDK.
     *
     * @param cause Throwable asli jika tersedia; null jika tidak diketahui.
     */
    data class Unknown(
        val cause: Throwable? = null,
        override val message: String = cause?.message ?: "Terjadi kesalahan yang tidak diketahui"
    ) : AppError(message)
}
