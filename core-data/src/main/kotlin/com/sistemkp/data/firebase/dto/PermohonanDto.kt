package com.sistemkp.data.firebase.dto

import android.util.Log
import com.sistemkp.domain.model.JenisKP
import com.sistemkp.domain.model.PermohonanKP
import com.sistemkp.domain.model.PeriodeKP
import com.sistemkp.domain.model.PlottingDosbing
import com.sistemkp.domain.model.StatusPermohonan
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * Firestore DTO untuk koleksi `permohonan_kp/{id}`.
 */
data class PermohonanDto(
    @JvmField var id: String = "",
    @JvmField var mahasiswaId: String = "",
    @JvmField var namaMitra: String = "",
    @JvmField var alamatMitra: String = "",
    @JvmField var jenis: String = "REGULER",
    @JvmField var periodeMulai: String = "2024-01-01",
    @JvmField var periodeSelesai: String = "2024-01-01",
    @JvmField var status: String = "DIAJUKAN",
    @JvmField var createdAt: Long = 0L,
    @JvmField var updatedAt: Long = 0L,
    @JvmField var tendikVerifikatorId: String? = null,
    @JvmField var koordinatorPlottingId: String? = null,
    @JvmField var dosbingUtamaId: String? = null,
    @JvmField var dosbingPendampingId: String? = null,
    @JvmField var plottedAt: Long? = null,
) {
    constructor() : this(id = "")
}

fun PermohonanDto.toDomain(): PermohonanKP {
    return try {
        val plotting = if (dosbingUtamaId != null && dosbingPendampingId != null && plottedAt != null) {
            PlottingDosbing(
                dosbingUtamaId = dosbingUtamaId!!,
                dosbingPendampingId = dosbingPendampingId!!,
                plottedAt = Instant.fromEpochMilliseconds(plottedAt!!),
            )
        } else null

        PermohonanKP(
            id = id,
            mahasiswaId = mahasiswaId,
            namaMitra = namaMitra,
            alamatMitra = alamatMitra,
            jenis = try { JenisKP.valueOf(jenis.uppercase()) } catch (e: Exception) { JenisKP.REGULER },
            periode = PeriodeKP(
                mulai = try { LocalDate.parse(periodeMulai) } catch (e: Exception) { LocalDate(2024, 1, 1) },
                selesai = try { LocalDate.parse(periodeSelesai) } catch (e: Exception) { LocalDate(2024, 1, 1) },
            ),
            status = try { StatusPermohonan.valueOf(status.uppercase()) } catch (e: Exception) { StatusPermohonan.DIAJUKAN },
            createdAt = Instant.fromEpochMilliseconds(if (createdAt > 0) createdAt else System.currentTimeMillis()),
            updatedAt = Instant.fromEpochMilliseconds(if (updatedAt > 0) updatedAt else System.currentTimeMillis()),
            tendikVerifikatorId = tendikVerifikatorId,
            koordinatorPlottingId = koordinatorPlottingId,
            plotting = plotting,
            berkas = emptyList(),
        )
    } catch (e: Exception) {
        Log.e("PermohonanDto", "Error mapping permohonan $id: ${e.message}")
        // Mengembalikan objek dummy minimal agar tidak crash satu list
        PermohonanKP(
            id = id,
            mahasiswaId = mahasiswaId,
            namaMitra = "Data Error",
            alamatMitra = "",
            jenis = JenisKP.REGULER,
            periode = PeriodeKP(LocalDate(2024,1,1), LocalDate(2024,1,1)),
            status = StatusPermohonan.DITOLAK,
            createdAt = Instant.fromEpochMilliseconds(0),
            updatedAt = Instant.fromEpochMilliseconds(0)
        )
    }
}

fun PermohonanKP.toDto(): PermohonanDto = PermohonanDto(
    id = id,
    mahasiswaId = mahasiswaId,
    namaMitra = namaMitra,
    alamatMitra = alamatMitra,
    jenis = jenis.name,
    periodeMulai = periode.mulai.toString(),
    periodeSelesai = periode.selesai.toString(),
    status = status.name,
    createdAt = createdAt.toEpochMilliseconds(),
    updatedAt = updatedAt.toEpochMilliseconds(),
    tendikVerifikatorId = tendikVerifikatorId,
    koordinatorPlottingId = koordinatorPlottingId,
    dosbingUtamaId = plotting?.dosbingUtamaId,
    dosbingPendampingId = plotting?.dosbingPendampingId,
    plottedAt = plotting?.plottedAt?.toEpochMilliseconds(),
)
