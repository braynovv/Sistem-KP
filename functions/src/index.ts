import * as admin from "firebase-admin";
import * as functions from "firebase-functions";

admin.initializeApp();

const db = admin.firestore();
const messaging = admin.messaging();

// ── Helper: create notification document ─────────────────────────────────────

async function createNotifikasi(
  penerimaUserId: string,
  tipe: string,
  judul: string,
  pesan: string,
  deepLinkUrl: string | null,
  referenceId: string | null,
): Promise<void> {
  await db.collection("notifikasi").add({
    penerimaUserId,
    tipe,
    judul,
    pesan,
    isRead: false,
    createdAt: Date.now(),
    deepLinkUrl: deepLinkUrl ?? null,
    referenceId: referenceId ?? null,
  });
}

// ── Helper: get FCM token for user ────────────────────────────────────────────

async function getFcmToken(userId: string): Promise<string | null> {
  const doc = await db.collection("users").doc(userId).get();
  return doc.data()?.fcmToken ?? null;
}

// ── Helper: send FCM push notification ───────────────────────────────────────

async function sendPushNotification(
  token: string,
  title: string,
  body: string,
  deepLinkUrl?: string,
): Promise<void> {
  try {
    await messaging.send({
      token,
      notification: { title, body },
      data: deepLinkUrl ? { deepLinkUrl } : {},
      android: { priority: "high" },
    });
  } catch (err) {
    functions.logger.warn("FCM send failed", err);
  }
}

// ── Task 19.1: onCreate permohonan_kp → notify all Tendik (R6.6) ─────────────

export const onPermohonanBaru = functions.firestore
  .document("permohonan_kp/{permohonanId}")
  .onCreate(async (snap, context) => {
    const permohonan = snap.data();
    const permohonanId = context.params.permohonanId;
    const mahasiswaId = permohonan.mahasiswaId as string;

    // Get mahasiswa name
    const mahasiswaDoc = await db.collection("users").doc(mahasiswaId).get();
    const mahasiswaNama = mahasiswaDoc.data()?.nama ?? "Mahasiswa";

    // Get all Tendik users
    const tendikSnapshot = await db
      .collection("users")
      .where("role", "==", "TENDIK")
      .get();

    const judul = "Permohonan KP Baru";
    const pesan = `Permohonan KP dari ${mahasiswaNama} telah masuk ke Antrean Verifikasi.`;
    const deepLink = `kpapp://detail-pengajuan/${permohonanId}`;

    const promises = tendikSnapshot.docs.map(async (tendikDoc) => {
      const tendikId = tendikDoc.id;
      await createNotifikasi(
        tendikId,
        "PERMOHONAN_BARU",
        judul,
        pesan,
        deepLink,
        permohonanId,
      );
      const token = tendikDoc.data().fcmToken as string | undefined;
      if (token) await sendPushNotification(token, judul, pesan, deepLink);
    });

    await Promise.all(promises);
  });

// ── Task 19.2: onUpdate berkas → notify Mahasiswa if REVISI/DITOLAK (R10.8) ──

export const onBerkasStatusUpdate = functions.firestore
  .document("permohonan_kp/{permohonanId}/berkas/{berkasId}")
  .onUpdate(async (change, context) => {
    const before = change.before.data();
    const after = change.after.data();
    const permohonanId = context.params.permohonanId;
    const berkasId = context.params.berkasId;

    const statusBefore = before.statusVerifikasi as string;
    const statusAfter = after.statusVerifikasi as string;

    if (statusBefore === statusAfter) return;

    const mahasiswaId = after.ownerId as string;

    if (statusAfter === "REVISI") {
      const catatan = (after.catatanRevisi as string | undefined) ?? "";
      const judul = "Berkas Perlu Revisi";
      const pesan = `Berkas Anda perlu direvisi: ${catatan}`;
      const deepLink = `kpapp://detail-pengajuan/${permohonanId}`;
      await createNotifikasi(
        mahasiswaId,
        "BERKAS_REVISI",
        judul,
        pesan,
        deepLink,
        berkasId,
      );
      const token = await getFcmToken(mahasiswaId);
      if (token) await sendPushNotification(token, judul, pesan, deepLink);
    } else if (statusAfter === "DITOLAK") {
      const catatan = (after.catatanRevisi as string | undefined) ?? "";
      const judul = "Berkas Ditolak";
      const pesan = `Berkas Anda ditolak: ${catatan}`;
      const deepLink = `kpapp://detail-pengajuan/${permohonanId}`;
      await createNotifikasi(
        mahasiswaId,
        "BERKAS_DITOLAK",
        judul,
        pesan,
        deepLink,
        berkasId,
      );
      const token = await getFcmToken(mahasiswaId);
      if (token) await sendPushNotification(token, judul, pesan, deepLink);
    }
  });

// ── Task 19.3: onUpdate permohonan → notify on SAH and DIPLOTTING ─────────────

export const onPermohonanStatusUpdate = functions.firestore
  .document("permohonan_kp/{permohonanId}")
  .onUpdate(async (change, context) => {
    const before = change.before.data();
    const after = change.after.data();
    const permohonanId = context.params.permohonanId;

    const statusBefore = before.status as string;
    const statusAfter = after.status as string;

    if (statusBefore === statusAfter) return;

    const mahasiswaId = after.mahasiswaId as string;

    if (statusAfter === "SAH") {
      // R10.9: notify Mahasiswa + all Koordinator
      const judul = "Permohonan KP Disahkan";
      const pesanMahasiswa =
        "Selamat! Permohonan KP Anda telah disahkan dan menunggu penetapan Dosen Pembimbing.";
      const deepLink = `kpapp://detail-pengajuan/${permohonanId}`;

      await createNotifikasi(
        mahasiswaId,
        "PERMOHONAN_SAH",
        judul,
        pesanMahasiswa,
        deepLink,
        permohonanId,
      );
      const tokenMahasiswa = await getFcmToken(mahasiswaId);
      if (tokenMahasiswa) {
        await sendPushNotification(
          tokenMahasiswa,
          judul,
          pesanMahasiswa,
          deepLink,
        );
      }

      // Notify all Koordinator
      const koordinatorSnapshot = await db
        .collection("users")
        .where("role", "==", "KOORDINATOR")
        .get();

      const judulKoordinator = "Permohonan KP Baru Siap Diplotting";
      const pesanKoordinator =
        "Terdapat permohonan KP baru yang telah disahkan dan siap untuk penetapan Dosen Pembimbing.";

      const koordinatorPromises = koordinatorSnapshot.docs.map(async (doc) => {
        await createNotifikasi(
          doc.id,
          "PERMOHONAN_SAH",
          judulKoordinator,
          pesanKoordinator,
          deepLink,
          permohonanId,
        );
        const token = doc.data().fcmToken as string | undefined;
        if (token) {
          await sendPushNotification(
            token,
            judulKoordinator,
            pesanKoordinator,
            deepLink,
          );
        }
      });
      await Promise.all(koordinatorPromises);
    } else if (statusAfter === "DIPLOTTING") {
      // R11.6: notify Mahasiswa
      const judul = "Dosen Pembimbing Telah Ditetapkan";
      const pesan =
        "Dosen Pembimbing untuk KP Anda telah ditetapkan. Silakan cek detail pengajuan.";
      const deepLink = `kpapp://detail-pengajuan/${permohonanId}`;
      await createNotifikasi(
        mahasiswaId,
        "PLOTTING_SELESAI",
        judul,
        pesan,
        deepLink,
        permohonanId,
      );
      const token = await getFcmToken(mahasiswaId);
      if (token) await sendPushNotification(token, judul, pesan, deepLink);
    }
  });

// ── Task 19.4: Callable function → send credentials email (R18.5, R19.5) ─────

export const sendKredensialEmail = functions.https.onCall(
  async (data, context) => {
    // Verify caller is authenticated
    if (!context.auth) {
      throw new functions.https.HttpsError(
        "unauthenticated",
        "Harus login untuk memanggil fungsi ini",
      );
    }

    const { userId, namaUser, email } = data as {
      userId: string;
      namaUser: string;
      email: string;
    };

    if (!userId || !namaUser || !email) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "userId, namaUser, dan email wajib diisi",
      );
    }

    // Create in-app notification for the new user
    await createNotifikasi(
      userId,
      "AKUN_DIBUAT",
      "Akun Berhasil Dibuat",
      `Halo ${namaUser}, akun Anda dengan email ${email} telah berhasil dibuat. Silakan login untuk memulai.`,
      "kpapp://notifikasi",
      null,
    );

    // In production, integrate with an email service (SendGrid, Mailgun, etc.)
    // For now, log the credential email intent
    functions.logger.info(
      `Credentials email would be sent to ${email} for user ${namaUser} (${userId})`,
    );

    return { success: true, message: `Notifikasi akun dikirim ke ${email}` };
  },
);
