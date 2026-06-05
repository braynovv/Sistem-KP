# Sistem Informasi Kerja Praktik (Sistem-KP)

Sistem Informasi Kerja Praktik (Sistem-KP) adalah platform manajemen administrasi Kerja Praktik yang dirancang untuk mengelola seluruh siklus hidup KP, mulai dari pengajuan oleh mahasiswa, verifikasi oleh Tendik, hingga plotting pembimbing oleh Koordinator.

## Panduan Memulai

### Prasyarat
- **Android Studio Ladybug** atau versi terbaru.
- **JDK 17** atau yang lebih baru.
- **Gradle 8.x**.

### Instalasi & Setup
1. **Clone Repository:**
   ```bash
   git clone https://github.com/username/Sistem-KP.git
   ```
2. **Setup Firebase:**
   - Aplikasi ini menggunakan Firebase untuk autentikasi dan database (Firestore).
   - Pastikan file `google-services.json` sudah diletakkan di dalam folder `app/`.
3. **Build Project:**
   - Buka proyek di Android Studio.
   - Tunggu proses Gradle Sync selesai.
4. **Menjalankan Aplikasi:**
   - Pilih modul `app`.
   - Pilih **Build Variant**:
     - `fakeDebug`: Menggunakan data simulasi (offline/in-memory) tanpa Firebase. Cocok untuk demo cepat.
     - `prodDebug`: Menggunakan koneksi real ke Firebase.

---

## 🛠 Struktur Proyek & Fitur

Proyek ini menggunakan arsitektur **Clean Architecture** yang dibagi menjadi 3 modul utama untuk memudahkan pemeliharaan:

### 1. `:core-domain` (Logika Bisnis)
Berisi aturan bisnis murni yang tidak bergantung pada framework Android.
- **Lokasi:** `core-domain/src/main/kotlin/com/sistemkp/domain/`
- **Isi Utama:**
  - `model/`: Definisi data (Mahasiswa, Dosen, PermohonanKP, dll).
  - `repository/`: Kontrak (interface) untuk akses data.
  - `usecase/`: Logika spesifik fitur (contoh: `AjukanPermohonanUseCase`).

### 2. `:core-data` (Sumber Data)
Implementasi teknis dari cara data diambil dan disimpan.
- **Lokasi:** `core-data/src/main/kotlin/com/sistemkp/data/`
- **Fitur Utama:**
  - `firebase/`: Integrasi Firestore, Auth, dan Storage.
  - `fake/`: **Seed Data** dan **In-Memory Repositories**. Digunakan untuk testing dan demo tanpa internet. Di sinilah letak file `SeedData.kt` yang mengatur user dummy.

### 3. `:app` (Antarmuka Pengguna / UI)
Implementasi tampilan menggunakan **Jetpack Compose**.
- **Lokasi:** `app/src/main/java/com/sistemkp/app/`
- **Pembagian Fitur UI:**
  - `ui/admin/`: Dashboard Admin, manajemen data Dosen (Tambah/Edit).
  - `ui/koordinator/`: Fitur plotting dosen pembimbing dan riwayat koordinator.
  - `ui/mahasiswa/`: Pengajuan KP dan pemantauan status.
  - `ui/tendik/`: Verifikasi dokumen dan validasi permohonan.
  - `designsystem/`: Komponen UI kustom (Button, TextField, FilePicker) agar tampilan konsisten.

---

## 🔑 Hak Akses & Akun Demo (Fake Flavor)

Jika menggunakan variant `fakeDebug`, Anda dapat masuk dengan akun berikut:

| Peran | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@kp.ac.id` | `admin123` |
| **Koordinator** | `koordinator@kp.ac.id` | `dosen123` |
| **Dosen** | `dosen1@kp.ac.id` | `dosen123` |
| **Tendik** | `budi@kp.ac.id` | `tendik123` |
| **Mahasiswa** | `andi@student.ac.id` | `mahasiswa123` |

---

## 📝 Alur Kerja Fitur Utama

1. **Pengajuan (Mahasiswa):** Mahasiswa mengisi form dan mengunggah dokumen via `PermohonanScreen`.
2. **Verifikasi (Tendik):** Tendik memeriksa kelengkapan di dashboard mereka. Status berubah menjadi `SEDANG_DIVERIFIKASI` atau `REVISI`.
3. **Plotting (Koordinator):** Jika permohonan `SAH`, Koordinator memilih Dosen Pembimbing Utama dan Pendamping.
4. **Selesai:** Setelah plotting, mahasiswa dapat memulai proses bimbingan KP.

