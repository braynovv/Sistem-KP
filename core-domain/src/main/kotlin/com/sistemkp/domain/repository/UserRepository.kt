package com.sistemkp.domain.repository

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.Admin
import com.sistemkp.domain.model.BerkasMetadata
import com.sistemkp.domain.model.Dosen
import com.sistemkp.domain.model.Mahasiswa
import com.sistemkp.domain.model.Tendik
import com.sistemkp.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Abstraksi operasi CRUD profil pengguna di Firestore.
 *
 * Seluruh method `suspend` mengembalikan [Result] agar Use Case dapat
 * menangani sukses/gagal secara eksplisit. Method yang mengembalikan [Flow]
 * bersifat non-suspend dan memancarkan pembaruan secara real-time melalui
 * Firestore listener (R24).
 *
 * Requirements: R16, R17, R18, R19, R20, R21, R22
 */
interface UserRepository {

    /**
     * Mengambil profil pengguna berdasarkan UID dari Firestore.
     *
     * Digunakan oleh `LoginUseCase` setelah Firebase Auth sukses untuk
     * memvalidasi field `aktif` dan menentukan peran pengguna (R1.1, R20.6,
     * R21.6).
     *
     * @param uid UID pengguna yang akan diambil profilnya.
     * @return [Result.Success] berisi [User] (salah satu subtype: [Mahasiswa],
     *         [Dosen], [Tendik], atau [Admin]), atau [Result.Error] berisi
     *         [com.sistemkp.domain.AppError.NotFound] jika dokumen tidak ada.
     */
    suspend fun getUserById(uid: String): Result<User>

    /**
     * Menulis profil [Mahasiswa] baru ke `users/{mahasiswa.id}` di Firestore
     * dengan `aktif = true`.
     *
     * Pemanggilan WAJIB dilakukan setelah `AuthRepository.createAuthUser`
     * sukses; `mahasiswa.id` yang dipakai sebagai document ID diperoleh dari
     * Firebase Authentication (R18.2). Jika method ini gagal, Use Case
     * pemanggil WAJIB memanggil `AuthRepository.deleteAuthUser` sebagai
     * kompensasi rollback (R18.6).
     *
     * @param mahasiswa Data profil Mahasiswa yang akan disimpan.
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun createMahasiswa(mahasiswa: Mahasiswa): Result<Unit>

    /**
     * Menulis profil [Dosen] baru ke `users/{dosen.id}` di Firestore dengan
     * `aktif = true`.
     *
     * Sama dengan [createMahasiswa], tetapi untuk Dosen (R19.2). Jika method
     * ini gagal, Use Case pemanggil WAJIB memanggil
     * `AuthRepository.deleteAuthUser` sebagai kompensasi rollback (R19.6).
     *
     * @param dosen Data profil Dosen yang akan disimpan.
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun createDosen(dosen: Dosen): Result<Unit>

    /**
     * Menulis profil [Tendik] baru ke `users/{tendik.id}` di Firestore.
     *
     * @param tendik Data profil Tendik yang akan disimpan.
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun createTendik(tendik: Tendik): Result<Unit>

    /**
     * Menulis profil [Admin] baru ke `users/{admin.id}` di Firestore.
     *
     * @param admin Data profil Admin yang akan disimpan.
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun createAdmin(admin: Admin): Result<Unit>

    /**
     * Memperbarui field profil [Mahasiswa] yang dapat diedit di Firestore
     * (R20.1, R20.2).
     *
     * @param mahasiswa Data profil Mahasiswa dengan nilai terbaru.
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun updateMahasiswa(mahasiswa: Mahasiswa): Result<Unit>

    /**
     * Memperbarui field profil [Dosen] yang dapat diedit di Firestore
     * (R21.1, R21.2).
     *
     * @param dosen Data profil Dosen dengan nilai terbaru.
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun updateDosen(dosen: Dosen): Result<Unit>

    /**
     * Soft delete — menetapkan field `aktif = false` pada record Mahasiswa
     * di Firestore (R20.5).
     *
     * Tidak menghapus dokumen dan tidak menyentuh record `permohonan_kp`
     * terkait. Akun yang dinonaktifkan ditolak login oleh `LoginUseCase`
     * (R20.6).
     *
     * @param uid UID Mahasiswa yang akan dinonaktifkan.
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun deactivateMahasiswa(uid: String): Result<Unit>

    /**
     * Soft delete — menetapkan field `aktif = false` pada record Dosen di
     * Firestore (R21.4).
     *
     * Use Case pemanggil WAJIB memvalidasi terlebih dahulu bahwa Dosen tidak
     * sedang menjadi Dosen Pembimbing aktif pada permohonan berstatus
     * "Diplotting" (R21.5). Akun yang dinonaktifkan ditolak login dan
     * dikecualikan dari dropdown Modul_Plotting (R21.6).
     *
     * @param uid UID Dosen yang akan dinonaktifkan.
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun deactivateDosen(uid: String): Result<Unit>

    /**
     * Mencari akun Mahasiswa berdasarkan kecocokan substring pada NIM atau
     * nama (R16.2).
     *
     * @param query String pencarian; dicocokkan terhadap NIM dan nama.
     * @return [Result.Success] berisi [List]<[Mahasiswa]> yang cocok.
     */
    suspend fun searchMahasiswa(query: String): Result<List<Mahasiswa>>

    /**
     * Mencari akun Dosen berdasarkan kecocokan substring pada NIP atau nama
     * (R17.2).
     *
     * @param query String pencarian; dicocokkan terhadap NIP dan nama.
     * @return [Result.Success] berisi [List]<[Dosen]> yang cocok.
     */
    suspend fun searchDosen(query: String): Result<List<Dosen>>

    /**
     * Memancarkan daftar seluruh akun [Mahasiswa] secara real-time melalui
     * Firestore listener (R16.1, R24).
     *
     * Method ini bersifat non-suspend karena mengembalikan [Flow] yang aktif
     * selama ada kolektor. Implementasi Firebase menggunakan
     * `addSnapshotListener` pada koleksi `users` yang difilter berdasarkan
     * `role == MAHASISWA`.
     *
     * @return [Flow] yang memancarkan [List]<[Mahasiswa]> setiap kali data
     *         berubah di Firestore.
     */
    fun observeAllMahasiswa(): Flow<List<Mahasiswa>>

    /**
     * Memancarkan daftar seluruh akun [Dosen] secara real-time melalui
     * Firestore listener (R17.1, R24).
     *
     * @return [Flow] yang memancarkan [List]<[Dosen]> setiap kali data
     *         berubah di Firestore.
     */
    fun observeAllDosen(): Flow<List<Dosen>>

    /**
     * Memperbarui metadata foto profil pengguna di Firestore.
     *
     * Berkas fisik foto profil sudah diunggah ke Firebase Storage sebelum
     * method ini dipanggil; method ini hanya menyimpan [BerkasMetadata]
     * (storagePath, downloadUrl, dll.) ke field `fotoProfil` pada record
     * pengguna.
     *
     * @param uid         UID pengguna yang foto profilnya diperbarui.
     * @param fotoProfil  Metadata berkas foto profil yang baru diunggah.
     * @return [Result.Success] berisi [Unit] jika berhasil.
     */
    suspend fun updateProfilPhoto(uid: String, fotoProfil: BerkasMetadata): Result<Unit>
}
