package com.sistemkp.domain.model

import kotlinx.datetime.Instant

/**
 * Pengajuan administratif Mahasiswa untuk mengikuti Kerja Praktik.
 *
 * Berisi data diri mitra, jenis KP, periode pelaksanaan, status permohonan,
 * dan opsional data plotting Dosen Pembimbing setelah permohonan disahkan.
 *
 * Validates: Requirements 6.1, 6.4, 6.7, 11.5
 */
data class PermohonanKP(
    val id: String,
    val mahasiswaId: String,
    val namaMitra: String,
    val alamatMitra: String,
    val jenis: JenisKP,
    val periode: PeriodeKP,
    val status: StatusPermohonan = StatusPermohonan.DIAJUKAN,
    val createdAt: Instant,
    val updatedAt: Instant,
    val tendikVerifikatorId: String? = null,
    val koordinatorPlottingId: String? = null,
    val plotting: PlottingDosbing? = null,
    val berkas: List<BerkasLampiran> = emptyList()
)
