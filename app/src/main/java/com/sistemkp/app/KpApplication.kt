package com.sistemkp.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class — Hilt root.
 * Annotated with @HiltAndroidApp to trigger Hilt's code generation and
 * set up the application-level dependency injection component.
 *
 * Untuk flavor `firestore`, menginisialisasi Firestore offline persistence
 * agar data tetap tersedia saat perangkat offline (R24.3).
 * Untuk flavor `fake`, inisialisasi Firebase di-skip karena tidak digunakan.
 *
 * Requirements: 24.3, 27.2
 */
@HiltAndroidApp
class KpApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Inisialisasi Firestore offline persistence untuk flavor firestore.
        // Untuk flavor fake, ini adalah no-op karena Firebase tidak dikonfigurasi
        // sebagai repository aktif (FakeRepositoryModule digunakan sebagai gantinya).
        try {
            com.sistemkp.data.firebase.FirebaseInitializer.initialize(this)
        } catch (e: Exception) {
            // Firebase tidak dikonfigurasi (flavor fake) — abaikan
        }
    }
}
