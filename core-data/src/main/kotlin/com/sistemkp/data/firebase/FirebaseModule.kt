package com.sistemkp.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module yang menyediakan singleton instance Firebase untuk seluruh aplikasi.
 *
 * Dipasang di [SingletonComponent] agar instance dibuat sekali dan di-reuse
 * di seluruh siklus hidup aplikasi.
 *
 * Validates: Requirements 6, 7, 12, 16, 17, 18, 19
 */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = FirebaseStorage.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseMessaging(): com.google.firebase.messaging.FirebaseMessaging =
        com.google.firebase.messaging.FirebaseMessaging.getInstance()
}
