package com.sistemkp.app.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.sistemkp.app.MainActivity
import com.sistemkp.domain.repository.AuthRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Firebase Cloud Messaging service yang menangani:
 * - Pembaruan Token_FCM saat token di-refresh ([onNewToken])
 * - Penerimaan dan tampilan push notification dengan deep link ([onMessageReceived])
 *
 * Requirements: 12.1, 12.4, 12.5
 */
@AndroidEntryPoint
class KpFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var authRepository: AuthRepository

    /**
     * Dipanggil saat FCM token di-refresh (mis. setelah reinstall atau clear data).
     * Menyimpan token baru ke Firestore agar notifikasi tetap dapat diterima.
     *
     * Requirements: 12.6
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val uid = authRepository.getCurrentUserId()
        if (uid != null) {
            CoroutineScope(Dispatchers.IO).launch {
                authRepository.saveFcmToken(uid, token)
            }
        }
    }

    /**
     * Dipanggil saat pesan FCM diterima saat aplikasi di foreground.
     * Membangun dan menampilkan notifikasi dengan deep link ke halaman terkait.
     *
     * Requirements: 12.1, 12.4, 12.5
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "Sistem KP"
        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: ""
        val deepLinkUrl = remoteMessage.data["deepLinkUrl"]

        showNotification(title, body, deepLinkUrl)
    }

    /**
     * Membangun dan menampilkan notifikasi sistem dengan intent deep link.
     * Membuat notification channel untuk API 26+ (Android 8.0+).
     *
     * @param title       Judul notifikasi.
     * @param body        Isi teks notifikasi.
     * @param deepLinkUrl URL deep link opsional (mis. "kpapp://detail-pengajuan/{id}").
     */
    private fun showNotification(title: String, body: String, deepLinkUrl: String?) {
        val channelId = "kp_notifications"

        // Buat notification channel untuk API 26+ (R12.1)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Notifikasi KP",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi Sistem Pendaftaran KP"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }

        // Bangun intent dengan deep link ke MainActivity (R12.4)
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (deepLinkUrl != null) {
                data = Uri.parse(deepLinkUrl)
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        val notificationManager = NotificationManagerCompat.from(this)
        // POST_NOTIFICATIONS permission diperlukan pada Android 13+ (API 33+)
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            notificationManager.notify(System.currentTimeMillis().toInt(), notification)
        }
    }
}
