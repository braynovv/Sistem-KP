package com.sistemkp.domain.usecase.notifikasi

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Notifikasi
import com.sistemkp.domain.model.TipeNotifikasi
import com.sistemkp.domain.repository.NotifikasiRepository
import kotlinx.datetime.Clock
import java.util.UUID

/**
 * Event domain yang memicu pengiriman notifikasi.
 *
 * Setiap subclass merepresentasikan satu peristiwa bisnis yang menghasilkan
 * satu atau lebih notifikasi kepada penerima yang sesuai.
 *
 * Mapping event → penerima (Property 30, R12):
 * - [PermohonanBaru]  → semua Tendik (R6.6)
 * - [BerkasRevisi]    → Mahasiswa pemilik berkas (R10.8)
 * - [BerkasDitolak]   → Mahasiswa pemilik berkas (R10.8)
 * - [PermohonanSah]   → Mahasiswa pemilik + semua Koordinator (R10.9)
 * - [PlottingSelesai] → Mahasiswa pemilik permohonan (R11.6)
 * - [AkunDibuat]      → pemilik akun baru (R18.5, R19.5)
 */
sealed class NotifikasiEvent {

    /**
     * Permohonan KP baru masuk ke Antrean Verifikasi.
     * Dikirim ke seluruh pengguna berperan Tendik (R6.6).
     *
     * @param permohonanId ID permohonan yang baru diajukan
     * @param mahasiswaNama Nama Mahasiswa pengaju (untuk isi pesan)
     * @param tendikIds Daftar ID seluruh pengguna berperan Tendik
     */
    data class PermohonanBaru(
        val permohonanId: String,
        val mahasiswaNama: String,
        val tendikIds: List<String>
    ) : NotifikasiEvent()

    /**
     * Berkas lampiran diminta revisi oleh Tendik.
     * Dikirim ke Mahasiswa pemilik berkas (R10.8).
     *
     * @param permohonanId ID permohonan terkait
     * @param berkasId ID berkas yang diminta revisi
     * @param mahasiswaId ID Mahasiswa pemilik berkas
     * @param catatanRevisi Catatan revisi dari Tendik
     */
    data class BerkasRevisi(
        val permohonanId: String,
        val berkasId: String,
        val mahasiswaId: String,
        val catatanRevisi: String
    ) : NotifikasiEvent()

    /**
     * Berkas lampiran ditolak oleh Tendik.
     * Dikirim ke Mahasiswa pemilik berkas (R10.8).
     *
     * @param permohonanId ID permohonan terkait
     * @param berkasId ID berkas yang ditolak
     * @param mahasiswaId ID Mahasiswa pemilik berkas
     * @param catatanRevisi Catatan penolakan dari Tendik
     */
    data class BerkasDitolak(
        val permohonanId: String,
        val berkasId: String,
        val mahasiswaId: String,
        val catatanRevisi: String
    ) : NotifikasiEvent()

    /**
     * Permohonan KP disahkan (semua berkas diverifikasi).
     * Dikirim ke Mahasiswa pemilik dan seluruh Koordinator KP (R10.9).
     *
     * @param permohonanId ID permohonan yang disahkan
     * @param mahasiswaId ID Mahasiswa pemilik permohonan
     * @param koordinatorIds Daftar ID seluruh pengguna berperan Koordinator
     */
    data class PermohonanSah(
        val permohonanId: String,
        val mahasiswaId: String,
        val koordinatorIds: List<String>
    ) : NotifikasiEvent()

    /**
     * Plotting Dosen Pembimbing selesai dilakukan oleh Koordinator.
     * Dikirim ke Mahasiswa pemilik permohonan (R11.6).
     *
     * @param permohonanId ID permohonan yang telah diplotting
     * @param mahasiswaId ID Mahasiswa pemilik permohonan
     */
    data class PlottingSelesai(
        val permohonanId: String,
        val mahasiswaId: String
    ) : NotifikasiEvent()

    /**
     * Akun baru berhasil dibuat oleh Admin.
     * Dikirim ke pemilik akun baru (R18.5, R19.5).
     *
     * @param userId ID pengguna yang akunnya baru dibuat
     * @param namaUser Nama pengguna (untuk isi pesan)
     * @param email Alamat email pengguna (untuk isi pesan)
     */
    data class AkunDibuat(
        val userId: String,
        val namaUser: String,
        val email: String
    ) : NotifikasiEvent()
}

/**
 * Use case untuk mengirim notifikasi berdasarkan event domain.
 *
 * Memetakan setiap [NotifikasiEvent] ke satu atau lebih objek [Notifikasi]
 * dengan penerima, tipe, judul, pesan, dan deep link yang sesuai, lalu
 * menyimpannya via [NotifikasiRepository.send].
 *
 * Pada Phase 4-5 (InMemory), method ini mensimulasikan pengiriman notifikasi.
 * Pada Phase 7 (Firebase), Cloud Function adalah penulis tunggal dokumen
 * notifikasi baru — use case ini tidak digunakan untuk implementasi Firebase.
 *
 * Validates: Requirements 6.6, 10.8, 10.9, 11.6, 12.1, 12.2, 12.3, 12.4,
 *            12.5, 12.6, 18.5, 19.5
 */
class SendNotifikasiUseCase(
    private val notifikasiRepository: NotifikasiRepository
) {

    /**
     * Mengirim notifikasi berdasarkan event yang terjadi.
     *
     * @param event Event domain yang memicu notifikasi.
     * @return [Result.Success] jika semua notifikasi berhasil dikirim,
     *         atau [Result.Error] jika terjadi kegagalan.
     */
    @Suppress("DEPRECATION")
    suspend operator fun invoke(event: NotifikasiEvent): Result<Unit> {
        val notifikasiList = buildNotifikasiList(event)
        for (notifikasi in notifikasiList) {
            val result = notifikasiRepository.send(notifikasi)
            if (result is Result.Error) return result
        }
        return Result.Success(Unit)
    }

    private fun buildNotifikasiList(event: NotifikasiEvent): List<Notifikasi> {
        val now = Clock.System.now()
        return when (event) {
            is NotifikasiEvent.PermohonanBaru -> {
                // R6.6 — kirim ke seluruh Tendik
                event.tendikIds.map { tendikId ->
                    Notifikasi(
                        id = UUID.randomUUID().toString(),
                        penerimaUserId = tendikId,
                        tipe = TipeNotifikasi.PERMOHONAN_BARU,
                        judul = "Permohonan KP Baru",
                        pesan = "Permohonan KP dari ${event.mahasiswaNama} telah masuk ke Antrean Verifikasi.",
                        isRead = false,
                        createdAt = now,
                        deepLinkUrl = "kpapp://detail-pengajuan/${event.permohonanId}",
                        referenceId = event.permohonanId
                    )
                }
            }

            is NotifikasiEvent.BerkasRevisi -> {
                // R10.8 — kirim ke Mahasiswa pemilik berkas
                listOf(
                    Notifikasi(
                        id = UUID.randomUUID().toString(),
                        penerimaUserId = event.mahasiswaId,
                        tipe = TipeNotifikasi.BERKAS_REVISI,
                        judul = "Berkas Perlu Revisi",
                        pesan = "Berkas Anda perlu direvisi: ${event.catatanRevisi}",
                        isRead = false,
                        createdAt = now,
                        deepLinkUrl = "kpapp://detail-pengajuan/${event.permohonanId}",
                        referenceId = event.berkasId
                    )
                )
            }

            is NotifikasiEvent.BerkasDitolak -> {
                // R10.8 — kirim ke Mahasiswa pemilik berkas
                listOf(
                    Notifikasi(
                        id = UUID.randomUUID().toString(),
                        penerimaUserId = event.mahasiswaId,
                        tipe = TipeNotifikasi.BERKAS_DITOLAK,
                        judul = "Berkas Ditolak",
                        pesan = "Berkas Anda ditolak: ${event.catatanRevisi}",
                        isRead = false,
                        createdAt = now,
                        deepLinkUrl = "kpapp://detail-pengajuan/${event.permohonanId}",
                        referenceId = event.berkasId
                    )
                )
            }

            is NotifikasiEvent.PermohonanSah -> {
                // R10.9 — kirim ke Mahasiswa pemilik + seluruh Koordinator
                val mahasiswaNotif = Notifikasi(
                    id = UUID.randomUUID().toString(),
                    penerimaUserId = event.mahasiswaId,
                    tipe = TipeNotifikasi.PERMOHONAN_SAH,
                    judul = "Permohonan KP Disahkan",
                    pesan = "Selamat! Permohonan KP Anda telah disahkan dan menunggu penetapan Dosen Pembimbing.",
                    isRead = false,
                    createdAt = now,
                    deepLinkUrl = "kpapp://detail-pengajuan/${event.permohonanId}",
                    referenceId = event.permohonanId
                )
                val koordinatorNotifs = event.koordinatorIds.map { koordinatorId ->
                    Notifikasi(
                        id = UUID.randomUUID().toString(),
                        penerimaUserId = koordinatorId,
                        tipe = TipeNotifikasi.PERMOHONAN_SAH,
                        judul = "Permohonan KP Baru Siap Diplotting",
                        pesan = "Terdapat permohonan KP baru yang telah disahkan dan siap untuk penetapan Dosen Pembimbing.",
                        isRead = false,
                        createdAt = now,
                        deepLinkUrl = "kpapp://detail-pengajuan/${event.permohonanId}",
                        referenceId = event.permohonanId
                    )
                }
                listOf(mahasiswaNotif) + koordinatorNotifs
            }

            is NotifikasiEvent.PlottingSelesai -> {
                // R11.6 — kirim ke Mahasiswa pemilik permohonan
                listOf(
                    Notifikasi(
                        id = UUID.randomUUID().toString(),
                        penerimaUserId = event.mahasiswaId,
                        tipe = TipeNotifikasi.PLOTTING_SELESAI,
                        judul = "Dosen Pembimbing Telah Ditetapkan",
                        pesan = "Dosen Pembimbing untuk KP Anda telah ditetapkan. Silakan cek detail pengajuan.",
                        isRead = false,
                        createdAt = now,
                        deepLinkUrl = "kpapp://detail-pengajuan/${event.permohonanId}",
                        referenceId = event.permohonanId
                    )
                )
            }

            is NotifikasiEvent.AkunDibuat -> {
                // R18.5, R19.5 — kirim ke pemilik akun baru
                listOf(
                    Notifikasi(
                        id = UUID.randomUUID().toString(),
                        penerimaUserId = event.userId,
                        tipe = TipeNotifikasi.AKUN_DIBUAT,
                        judul = "Akun Berhasil Dibuat",
                        pesan = "Halo ${event.namaUser}, akun Anda dengan email ${event.email} telah berhasil dibuat. Silakan login untuk memulai.",
                        isRead = false,
                        createdAt = now,
                        deepLinkUrl = "kpapp://notifikasi",
                        referenceId = null
                    )
                )
            }
        }
    }
}
