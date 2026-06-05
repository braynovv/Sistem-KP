package com.sistemkp.domain.model

/**
 * Slot berkas lampiran wajib pada sebuah permohonan KP.
 *
 * Merepresentasikan satu kategori berkas yang harus diunggah Mahasiswa.
 * [metadata] bernilai `null` jika berkas belum diunggah untuk kategori ini.
 *
 * @param kategori Kategori berkas yang direpresentasikan oleh slot ini
 * @param metadata Metadata berkas yang sudah diunggah, atau `null` jika belum diunggah
 */
data class BerkasLampiran(
    val kategori: KategoriBerkas,
    val metadata: BerkasMetadata? = null
)
