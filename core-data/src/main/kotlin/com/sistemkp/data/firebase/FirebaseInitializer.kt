package com.sistemkp.data.firebase

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings

/**
 * Inisialisasi Firebase Firestore dengan konfigurasi offline persistence.
 *
 * Dipanggil sekali saat aplikasi pertama kali dibuat (mis. dari [KpApplication.onCreate]).
 * Mengaktifkan offline persistence agar data Firestore tetap tersedia saat perangkat
 * tidak terhubung ke internet (R24.3).
 *
 * Validates: Requirement 24.3
 */
object FirebaseInitializer {
    fun initialize(context: Context) {
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
            .build()
        FirebaseFirestore.getInstance().firestoreSettings = settings
    }
}
