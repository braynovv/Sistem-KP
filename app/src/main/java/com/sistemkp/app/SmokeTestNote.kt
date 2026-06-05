package com.sistemkp.app

/**
 * Smoke Test Verification (Task 21.4)
 *
 * Untuk memverifikasi bahwa build dapat dikompilasi dan dijalankan:
 *
 * 1. FAKE flavor (InMemory repos — tidak memerlukan Firebase):
 *    - Build Variant: fakeDebug
 *    - Jalankan pada emulator API 24+
 *    - Login dengan: andi@student.ac.id / mahasiswa123
 *    - Verifikasi: Dashboard Mahasiswa tampil, navigasi berfungsi
 *
 * 2. FIRESTORE flavor (Firebase nyata):
 *    - Pastikan google-services.json adalah file asli dari Firebase Console
 *    - Build Variant: firestoreDebug
 *    - Jalankan Firebase Emulator Suite: firebase emulators:start
 *    - Atau hubungkan ke project Firebase production
 *    - Login dengan akun Firebase Auth yang valid
 *
 * Cara mengganti flavor di Android Studio:
 *    Build > Select Build Variant > pilih fakeDebug atau firestoreDebug
 *
 * Requirements: 27.1
 */
object SmokeTestNote
