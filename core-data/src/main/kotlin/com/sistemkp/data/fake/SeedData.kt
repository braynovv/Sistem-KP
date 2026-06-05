package com.sistemkp.data.fake

import com.sistemkp.domain.model.Admin
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.model.JenisKP
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.model.PeriodeKP
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.model.PlottingDosbing
import com.sistemkp.domain.model.StatusPermohonan
import com.sistemkp.domain.model.Tendik
import com.sistemkp.domain.model.User
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * Deterministic seed data for development and UI testing (Phase 4–5).
 *
 * Provides a fixed set of users and permohonan covering all [StatusPermohonan] values
 * so that every screen in the application can be exercised without Firebase.
 *
 * Composition:
 * - 1 Admin
 * - 2 Tendik
 * - 3 Dosen (1 Koordinator + 2 Dosen biasa)
 * - 5 Mahasiswa
 * - 7 PermohonanKP — one per [StatusPermohonan] value
 *
 * All timestamps are derived from a fixed base instant (2024-01-01T00:00:00Z) with
 * a per-status offset to ensure determinism across test runs.
 *
 * Requirements: 5
 */
object SeedData {

    // -------------------------------------------------------------------------
    // Base timestamp — deterministic anchor for all seed instants
    // -------------------------------------------------------------------------

    private val BASE_INSTANT: Instant = Instant.parse("2024-01-01T00:00:00Z")

    /** Returns a deterministic [Instant] offset by [offsetSeconds] from [BASE_INSTANT]. */
    private fun instant(offsetSeconds: Long = 0L): Instant =
        Instant.fromEpochSeconds(BASE_INSTANT.epochSeconds + offsetSeconds)

    // -------------------------------------------------------------------------
    // Admin (1)
    // -------------------------------------------------------------------------

    val admin = Admin(
        id = "admin-001",
        email = "admin@kp.ac.id",
        nama = "Admin Sistem"
    )

    // -------------------------------------------------------------------------
    // Tendik (2)
    // -------------------------------------------------------------------------

    val tendik1 = Tendik(
        id = "tendik-001",
        nip = "T001",
        nama = "Budi Santoso",
        email = "budi@kp.ac.id"
    )

    val tendik2 = Tendik(
        id = "tendik-002",
        nip = "T002",
        nama = "Siti Rahayu",
        email = "siti@kp.ac.id"
    )

    // -------------------------------------------------------------------------
    // Dosen (3): 1 Koordinator + 2 Dosen biasa
    // -------------------------------------------------------------------------

    /** Koordinator KP — [Dosen.isKoordinator] == true → [com.sistemkp.domain.model.Role.KOORDINATOR]. */
    val koordinator = Dosen(
        id = "dosen-001",
        nip = "D001",
        nama = "Prof. Ahmad Koordinator",
        programStudi = "Teknik Informatika",
        email = "koordinator@kp.ac.id",
        kuotaBimbinganMaks = 10,
        isKoordinator = true
    )

    val dosen1 = Dosen(
        id = "dosen-002",
        nip = "D002",
        nama = "Dr. Budi Dosen",
        programStudi = "Teknik Informatika",
        email = "dosen1@kp.ac.id",
        kuotaBimbinganMaks = 5
    )

    val dosen2 = Dosen(
        id = "dosen-003",
        nip = "D003",
        nama = "Dr. Citra Dosen",
        programStudi = "Sistem Informasi",
        email = "dosen2@kp.ac.id",
        kuotaBimbinganMaks = 5
    )

    // -------------------------------------------------------------------------
    // Mahasiswa (5)
    // -------------------------------------------------------------------------

    val mahasiswa1 = Mahasiswa(
        id = "mhs-001",
        nim = "2021001",
        nama = "Andi Mahasiswa",
        programStudi = "Teknik Informatika",
        email = "andi@student.ac.id"
    )

    val mahasiswa2 = Mahasiswa(
        id = "mhs-002",
        nim = "2021002",
        nama = "Budi Mahasiswa",
        programStudi = "Teknik Informatika",
        email = "budi@student.ac.id"
    )

    val mahasiswa3 = Mahasiswa(
        id = "mhs-003",
        nim = "2021003",
        nama = "Citra Mahasiswa",
        programStudi = "Sistem Informasi",
        email = "citra@student.ac.id"
    )

    val mahasiswa4 = Mahasiswa(
        id = "mhs-004",
        nim = "2021004",
        nama = "Dian Mahasiswa",
        programStudi = "Teknik Informatika",
        email = "dian@student.ac.id"
    )

    val mahasiswa5 = Mahasiswa(
        id = "mhs-005",
        nim = "2021005",
        nama = "Eko Mahasiswa",
        programStudi = "Sistem Informasi",
        email = "eko@student.ac.id"
    )

    // -------------------------------------------------------------------------
    // All users list
    // -------------------------------------------------------------------------

    val allUsers: List<User> = listOf(
        admin,
        tendik1, tendik2,
        koordinator, dosen1, dosen2,
        mahasiswa1, mahasiswa2, mahasiswa3, mahasiswa4, mahasiswa5
    )

    // -------------------------------------------------------------------------
    // Password map (uid → password) for InMemoryAuthRepository
    // -------------------------------------------------------------------------

    /**
     * Maps each user's [User.id] to their plain-text password for in-memory authentication.
     *
     * These credentials are only used in the fake flavor and are never stored in Firebase.
     */
    val passwords: Map<String, String> = mapOf(
        "admin-001"   to "admin123",
        "tendik-001"  to "tendik123",
        "tendik-002"  to "tendik123",
        "dosen-001"   to "dosen123",
        "dosen-002"   to "dosen123",
        "dosen-003"   to "dosen123",
        "mhs-001"     to "mahasiswa123",
        "mhs-002"     to "mahasiswa123",
        "mhs-003"     to "mahasiswa123",
        "mhs-004"     to "mahasiswa123",
        "mhs-005"     to "mahasiswa123"
    )

    // -------------------------------------------------------------------------
    // Permohonan KP — 1 per StatusPermohonan (7 total)
    // -------------------------------------------------------------------------

    /**
     * Shared [PeriodeKP] used by all seed permohonan.
     * mulai = 2024-02-01, selesai = 2024-04-30 (satisfies selesai > mulai invariant).
     */
    private val seedPeriode = PeriodeKP(
        mulai = LocalDate(2024, 2, 1),
        selesai = LocalDate(2024, 4, 30)
    )

    /** Permohonan berstatus [StatusPermohonan.DIAJUKAN] — milik [mahasiswa1]. */
    val permohonanDiajukan = PermohonanKP(
        id = "perm-001",
        mahasiswaId = mahasiswa1.id,
        namaMitra = "PT Maju Bersama",
        alamatMitra = "Jl. Industri No. 1, Jakarta",
        jenis = JenisKP.REGULER,
        periode = seedPeriode,
        status = StatusPermohonan.DIAJUKAN,
        createdAt = instant(offsetSeconds = 0L),
        updatedAt = instant(offsetSeconds = 0L)
    )

    /** Permohonan berstatus [StatusPermohonan.SEDANG_DIVERIFIKASI] — milik [mahasiswa2]. */
    val permohonanSedangDiverifikasi = PermohonanKP(
        id = "perm-002",
        mahasiswaId = mahasiswa2.id,
        namaMitra = "CV Teknologi Nusantara",
        alamatMitra = "Jl. Raya Teknologi No. 5, Bandung",
        jenis = JenisKP.REGULER,
        periode = seedPeriode,
        status = StatusPermohonan.SEDANG_DIVERIFIKASI,
        createdAt = instant(offsetSeconds = 3600L),
        updatedAt = instant(offsetSeconds = 7200L),
        tendikVerifikatorId = tendik1.id
    )

    /** Permohonan berstatus [StatusPermohonan.REVISI] — milik [mahasiswa3]. */
    val permohonanRevisi = PermohonanKP(
        id = "perm-003",
        mahasiswaId = mahasiswa3.id,
        namaMitra = "PT Solusi Digital",
        alamatMitra = "Jl. Digital No. 10, Surabaya",
        jenis = JenisKP.KONVERSI,
        periode = seedPeriode,
        status = StatusPermohonan.REVISI,
        createdAt = instant(offsetSeconds = 7200L),
        updatedAt = instant(offsetSeconds = 14400L),
        tendikVerifikatorId = tendik1.id
    )

    /** Permohonan berstatus [StatusPermohonan.DITOLAK] — milik [mahasiswa4]. */
    val permohonanDitolak = PermohonanKP(
        id = "perm-004",
        mahasiswaId = mahasiswa4.id,
        namaMitra = "UD Karya Mandiri",
        alamatMitra = "Jl. Mandiri No. 3, Yogyakarta",
        jenis = JenisKP.REGULER,
        periode = seedPeriode,
        status = StatusPermohonan.DITOLAK,
        createdAt = instant(offsetSeconds = 10800L),
        updatedAt = instant(offsetSeconds = 21600L),
        tendikVerifikatorId = tendik2.id
    )

    /** Permohonan berstatus [StatusPermohonan.SAH] — milik [mahasiswa5]. */
    val permohonanSah = PermohonanKP(
        id = "perm-005",
        mahasiswaId = mahasiswa5.id,
        namaMitra = "PT Inovasi Teknologi",
        alamatMitra = "Jl. Inovasi No. 7, Semarang",
        jenis = JenisKP.REGULER,
        periode = seedPeriode,
        status = StatusPermohonan.SAH,
        createdAt = instant(offsetSeconds = 14400L),
        updatedAt = instant(offsetSeconds = 28800L),
        tendikVerifikatorId = tendik2.id
    )

    /**
     * Permohonan berstatus [StatusPermohonan.DIPLOTTING] — milik [mahasiswa1].
     *
     * Menggunakan [mahasiswa1] kembali karena permohonan [permohonanDiajukan] miliknya
     * berstatus DIAJUKAN (terminal-non-active), sehingga tidak melanggar aturan
     * single-active-permohonan (R6.5) dalam konteks seed data.
     *
     * Plotting: [dosen1] sebagai Dosbing Utama, [dosen2] sebagai Dosbing Pendamping.
     */
    val permohonanDiplotting = PermohonanKP(
        id = "perm-006",
        mahasiswaId = mahasiswa2.id,
        namaMitra = "PT Sistem Cerdas",
        alamatMitra = "Jl. Cerdas No. 2, Malang",
        jenis = JenisKP.KONVERSI,
        periode = seedPeriode,
        status = StatusPermohonan.DIPLOTTING,
        createdAt = instant(offsetSeconds = 18000L),
        updatedAt = instant(offsetSeconds = 36000L),
        tendikVerifikatorId = tendik1.id,
        koordinatorPlottingId = koordinator.id,
        plotting = PlottingDosbing(
            dosbingUtamaId = dosen1.id,
            dosbingPendampingId = dosen2.id,
            plottedAt = instant(offsetSeconds = 36000L)
        )
    )

    /** Permohonan berstatus [StatusPermohonan.SELESAI] — milik [mahasiswa3]. */
    val permohonanSelesai = PermohonanKP(
        id = "perm-007",
        mahasiswaId = mahasiswa3.id,
        namaMitra = "PT Mitra Sejahtera",
        alamatMitra = "Jl. Sejahtera No. 9, Medan",
        jenis = JenisKP.REGULER,
        periode = seedPeriode,
        status = StatusPermohonan.SELESAI,
        createdAt = instant(offsetSeconds = 21600L),
        updatedAt = instant(offsetSeconds = 43200L),
        tendikVerifikatorId = tendik2.id,
        koordinatorPlottingId = koordinator.id,
        plotting = PlottingDosbing(
            dosbingUtamaId = koordinator.id,
            dosbingPendampingId = dosen1.id,
            plottedAt = instant(offsetSeconds = 43200L)
        )
    )

    /** All seed permohonan — one per [StatusPermohonan] value. */
    val allPermohonan: List<PermohonanKP> = listOf(
        permohonanDiajukan,
        permohonanSedangDiverifikasi,
        permohonanRevisi,
        permohonanDitolak,
        permohonanSah,
        permohonanDiplotting,
        permohonanSelesai
    )

    // -------------------------------------------------------------------------
    // Seeding function
    // -------------------------------------------------------------------------

    /**
     * Populates [userRepo] and [permohonanRepo] with all seed data.
     *
     * This function is idempotent — calling it multiple times on the same
     * repositories will overwrite existing entries with the same IDs.
     *
     * Typical usage in [dagger.hilt.android.HiltAndroidApp] or a Hilt
     * [dagger.hilt.android.EntryPoint] initializer:
     * ```kotlin
     * seedInMemoryRepositories(
     *     userRepo = inMemoryUserRepository,
     *     permohonanRepo = inMemoryPermohonanRepository,
     *     authRepo = inMemoryAuthRepository
     * )
     * ```
     *
     * @param userRepo       The [InMemoryUserRepository] to populate with [allUsers].
     * @param permohonanRepo The [InMemoryPermohonanRepository] to populate with [allPermohonan].
     * @param authRepo       The [InMemoryAuthRepository] to populate with [passwords].
     *                       Pass `null` to skip credential seeding (e.g. in unit tests that
     *                       do not exercise authentication).
     *
     * Requirements: 5
     */
    fun seedInMemoryRepositories(
        userRepo: InMemoryUserRepository,
        permohonanRepo: InMemoryPermohonanRepository,
        authRepo: InMemoryAuthRepository? = null
    ) {
        // Seed users
        allUsers.forEach { user -> userRepo.insertDirect(user) }

        // Seed permohonan
        allPermohonan.forEach { permohonan -> permohonanRepo.insertDirect(permohonan) }

        // Seed credentials (email → uid, email → password)
        if (authRepo != null) {
            allUsers.forEach { user ->
                val password = passwords[user.id] ?: return@forEach
                authRepo.insertCredential(
                    uid = user.id,
                    email = user.email,
                    password = password
                )
            }
        }
    }
}
