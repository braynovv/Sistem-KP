package com.sistemkp.data.firebase.dto

import com.google.firebase.firestore.PropertyName
import com.sistemkp.domain.model.Admin
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.model.KategoriBerkas
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.model.StatusVerifikasi
import com.sistemkp.domain.model.Tendik
import com.sistemkp.domain.model.User
import kotlinx.datetime.Instant
import android.util.Log

/**
 * Firestore DTO untuk koleksi `users/{uid}`.
 */
data class UserDto(
    @JvmField var id: String = "",
    @JvmField var email: String = "",
    @JvmField var nama: String = "",
    @JvmField var role: String = "",
    @JvmField var aktif: Boolean = true,
    
    @JvmField var nim: String? = null,
    @JvmField var programStudi: String? = null,
    
    @JvmField var nip: String? = null,
    @JvmField var kuotaBimbinganMaks: Int? = null,

    @JvmField
    @get:PropertyName("isKoordinator")
    @set:PropertyName("isKoordinator")
    var isKoordinator: Boolean? = null,

    @JvmField
    @get:PropertyName("koordinator")
    @set:PropertyName("koordinator")
    var koordinator: Boolean? = null,

    @JvmField var fcmToken: String? = null,
    
    @JvmField var fotoProfilStoragePath: String? = null,
    @JvmField var fotoProfilDownloadUrl: String? = null,
    @JvmField var fotoProfilMime: String? = null,
    @JvmField var fotoProfilUkuranByte: Long? = null,
    @JvmField var fotoProfilUploadedAt: Long? = null,
) {
    constructor() : this(id = "")
}

fun UserDto.toDomain(): User {
    val fotoProfil = buildFotoProfil(
        storagePath = fotoProfilStoragePath,
        downloadUrl = fotoProfilDownloadUrl,
        mime = fotoProfilMime,
        ukuranByte = fotoProfilUkuranByte,
        uploadedAt = fotoProfilUploadedAt,
        ownerId = id,
    )

    return when (role.uppercase()) {
        "MAHASISWA" -> Mahasiswa(
            id = id,
            nim = nim ?: "",
            nama = nama,
            programStudi = programStudi ?: "",
            email = email,
            aktif = aktif,
            fotoProfil = fotoProfil,
        )

        "TENDIK" -> Tendik(
            id = id,
            nip = nip ?: "",
            nama = nama,
            email = email,
            aktif = aktif,
            fotoProfil = fotoProfil,
        )

        "DOSEN", "KOORDINATOR" -> Dosen(
            id = id,
            nip = nip ?: "",
            nama = nama,
            programStudi = programStudi ?: "",
            email = email,
            kuotaBimbinganMaks = kuotaBimbinganMaks ?: 0,
            // Fallback: jika field null, cek apakah rolenya KOORDINATOR
            isKoordinator = isKoordinator ?: koordinator ?: (role == "KOORDINATOR"),
            aktif = aktif,
            fotoProfil = fotoProfil,
        )

        "ADMIN" -> Admin(
            id = id,
            email = email,
            nama = nama,
            fotoProfil = fotoProfil,
        )

        else -> {
            Log.e("UserDto", "Unknown role: $role for user $id. Falling back to Mahasiswa to prevent crash.")
            Mahasiswa(id, "", nama, "", email, aktif, fotoProfil)
        }
    }
}

fun User.toDto(): UserDto {
    val fotoProfilMeta = fotoProfil
    return when (this) {
        is Mahasiswa -> UserDto(
            id = id, email = email, nama = nama, role = "MAHASISWA", aktif = aktif,
            nim = nim, programStudi = programStudi,
            fotoProfilStoragePath = fotoProfilMeta?.storagePath,
            fotoProfilDownloadUrl = fotoProfilMeta?.downloadUrl,
            fotoProfilMime = fotoProfilMeta?.mime,
            fotoProfilUkuranByte = fotoProfilMeta?.ukuranByte,
            fotoProfilUploadedAt = fotoProfilMeta?.uploadedAt?.toEpochMilliseconds(),
        )
        is Tendik -> UserDto(
            id = id, email = email, nama = nama, role = "TENDIK", aktif = aktif,
            nip = nip,
            fotoProfilStoragePath = fotoProfilMeta?.storagePath,
            fotoProfilDownloadUrl = fotoProfilMeta?.downloadUrl,
            fotoProfilMime = fotoProfilMeta?.mime,
            fotoProfilUkuranByte = fotoProfilMeta?.ukuranByte,
            fotoProfilUploadedAt = fotoProfilMeta?.uploadedAt?.toEpochMilliseconds(),
        )
        is Dosen -> UserDto(
            id = id, email = email, nama = nama, 
            role = if (isKoordinator) "KOORDINATOR" else "DOSEN", 
            aktif = aktif, nip = nip, programStudi = programStudi, kuotaBimbinganMaks = kuotaBimbinganMaks,
            isKoordinator = isKoordinator,
            koordinator = isKoordinator,
            fotoProfilStoragePath = fotoProfilMeta?.storagePath,
            fotoProfilDownloadUrl = fotoProfilMeta?.downloadUrl,
            fotoProfilMime = fotoProfilMeta?.mime,
            fotoProfilUkuranByte = fotoProfilMeta?.ukuranByte,
            fotoProfilUploadedAt = fotoProfilMeta?.uploadedAt?.toEpochMilliseconds(),
        )
        is Admin -> UserDto(
            id = id, email = email, nama = nama, role = "ADMIN",
            fotoProfilStoragePath = fotoProfilMeta?.storagePath,
            fotoProfilDownloadUrl = fotoProfilMeta?.downloadUrl,
            fotoProfilMime = fotoProfilMeta?.mime,
            fotoProfilUkuranByte = fotoProfilMeta?.ukuranByte,
            fotoProfilUploadedAt = fotoProfilMeta?.uploadedAt?.toEpochMilliseconds(),
        )
    }
}

private fun buildFotoProfil(
    storagePath: String?,
    downloadUrl: String?,
    mime: String?,
    ukuranByte: Long?,
    uploadedAt: Long?,
    ownerId: String,
): BerkasMetadata? {
    if (storagePath == null || downloadUrl == null || mime == null ||
        ukuranByte == null || uploadedAt == null
    ) return null

    return BerkasMetadata(
        id = storagePath,
        permohonanId = "",
        kategori = KategoriBerkas.LAINNYA,
        storagePath = storagePath,
        downloadUrl = downloadUrl,
        mime = mime,
        ukuranByte = ukuranByte,
        ownerId = ownerId,
        uploadedAt = Instant.fromEpochMilliseconds(uploadedAt),
        statusVerifikasi = StatusVerifikasi.DIVERIFIKASI,
    )
}
