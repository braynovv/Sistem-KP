package com.sistemkp.domain.model

/**
 * Sealed interface yang merepresentasikan semua jenis pengguna dalam sistem.
 *
 * Setiap implementasi WAJIB meng-override seluruh field yang dideklarasikan
 * di sini. Field `role` di-override sebagai computed property pada masing-masing
 * data class (kecuali Dosen yang memiliki logika pemetaan isKoordinator).
 */
sealed interface User {
    val id: String
    val email: String
    val nama: String
    val role: Role
    val fotoProfil: BerkasMetadata?
}

/**
 * Akun Mahasiswa — pemohon KP.
 *
 * R18.2: Dibuat oleh Admin melalui Firebase Authentication + Firestore.
 * R20.5: Field `aktif` digunakan untuk soft delete; nilai false menandakan
 *        akun dinonaktifkan. Akun dengan aktif == false ditolak login (R20.6)
 *        namun seluruh Permohonan KP terkait dipertahankan sebagai jejak audit.
 */
data class Mahasiswa(
    override val id: String,
    val nim: String,
    override val nama: String,
    val programStudi: String,
    override val email: String,
    val aktif: Boolean = true,
    override val fotoProfil: BerkasMetadata? = null
) : User {
    override val role: Role get() = Role.MAHASISWA
}

/**
 * Akun Tenaga Kependidikan (Tendik) — verifikator berkas.
 *
 * Field `aktif` disertakan untuk konsistensi semantik soft delete dengan
 * Mahasiswa & Dosen. Tidak ada flow Admin yang memanipulasi field ini pada
 * MVP, namun field tersedia agar kebijakan di masa depan dapat menonaktifkan
 * Tendik tanpa perubahan skema.
 */
data class Tendik(
    override val id: String,
    val nip: String,
    override val nama: String,
    override val email: String,
    val aktif: Boolean = true,
    override val fotoProfil: BerkasMetadata? = null
) : User {
    override val role: Role get() = Role.TENDIK
}

/**
 * Akun Dosen — dapat berperan sebagai Dosen biasa atau Koordinator KP.
 *
 * R19.2: Dibuat oleh Admin melalui Firebase Authentication + Firestore.
 * R21.4: Field `aktif` digunakan untuk soft delete; penonaktifan hanya
 *        diizinkan jika Dosen tidak sedang membimbing KP berstatus "Diplotting"
 *        (R21.5). Akun dengan aktif == false dikecualikan dari dropdown Dosbing
 *        pada Modul_Plotting (R21.6) dan ditolak login oleh Modul_Auth.
 *
 * Pemetaan peran (R22.1):
 * - isKoordinator == true  → Role.KOORDINATOR
 * - isKoordinator == false → Role.DOSEN
 *
 * Catatan: "Dosbing" (Dosen Pembimbing) BUKAN nilai dari field `role`.
 * Dosbing adalah peran relasional yang diturunkan dari record PlottingDosbing
 * pada permohonan, bukan dari field ini.
 */
data class Dosen(
    override val id: String,
    val nip: String,
    override val nama: String,
    val programStudi: String,
    override val email: String,
    val kuotaBimbinganMaks: Int,
    val isKoordinator: Boolean = false,
    val aktif: Boolean = true,
    override val fotoProfil: BerkasMetadata? = null
) : User {
    override val role: Role get() = if (isKoordinator) Role.KOORDINATOR else Role.DOSEN
}

/**
 * Akun Admin — pengelola akun pengguna sistem.
 *
 * R25.1: Admin memiliki akses penuh ke seluruh operasi manajemen akun.
 * Admin tidak memiliki field `aktif` karena tidak ada flow penonaktifan
 * akun Admin pada MVP.
 */
data class Admin(
    override val id: String,
    override val email: String,
    override val nama: String,
    override val fotoProfil: BerkasMetadata? = null
) : User {
    override val role: Role get() = Role.ADMIN
}
