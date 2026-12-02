package com.flutter.flutter_core.cloudnotification

import android.content.Context
import androidx.core.app.NotificationCompat

/**
 * Bildirim süsleme kancası (Android). SDK bildirimi kendi çizer (başlık, metin, kanal, ses, dokunma
 * hedefi, butonlar, görsel); uygulama [decorator] verirse, bildirim gösterilmeden hemen önce aynı
 * `NotificationCompat.Builder` ona verilir. Uygulama stil, büyük ikon, kısayol (`setShortcutId`),
 * `LocusId` gibi alanları değiştirebilir (ör. `MessagingStyle` ile konuşma bildirimi).
 *
 * [CoreCloudNotificationDecorator.decorate] bir bildirim id'si dönerse bildirim o id ile gösterilir
 * (aynı id önceki bildirimi günceller; ör. sohbet başına tek bildirim). `null` dönerse SDK'nın
 * id'si (`_nid`) kullanılır.
 *
 * Uygulama açılmadan gelen push'ta da çalışması için `Application.onCreate` ya da FCM servisinin
 * `onCreate`'inde verilmelidir. Hata atan süsleyici yok sayılır, bildirim SDK'nın çizdiği gibi
 * gösterilir.
 */
object CoreCloudNotificationStyle {
    @JvmStatic
    @Volatile
    var decorator: CoreCloudNotificationDecorator? = null

    /** Süsleyicinin döndüğü id; süsleyici yoksa, hata attıysa ya da id dönmediyse `null`. */
    internal fun decorate(context: Context, payload: CoreCloudNotificationPayload, channelId: String, builder: NotificationCompat.Builder): Int? {
        val decorate = decorator ?: return null
        val request = CoreCloudNotificationRequest(
            context = context,
            data = payload.data,
            title = payload.title,
            body = payload.body,
            imageUrl = payload.imageUrl,
            channelId = channelId,
            notificationId = payload.androidNotificationId,
        )
        return runCatching { decorate.decorate(request, builder) }
            .onFailure { CoreCloudNotificationLog.w("Bildirim süslenemedi: $it") }
            .getOrNull()
    }
}

/** Bkz. [CoreCloudNotificationStyle]. */
fun interface CoreCloudNotificationDecorator {
    /**
     * [builder]'ı değiştirir. Bildirimi başka bir id ile göstermek için id döner; `null` = SDK'nın
     * id'si ([CoreCloudNotificationRequest.notificationId]).
     */
    fun decorate(request: CoreCloudNotificationRequest, builder: NotificationCompat.Builder): Int?
}

/** Süslenen bildirimin bilgileri. [data]: backend'in gönderdiği ham data (her değer metin). */
class CoreCloudNotificationRequest(
    val context: Context,
    val data: Map<String, String>,
    val title: String?,
    val body: String?,
    /** Bildirim görseli (`imageUrl`); varsa SDK `BigPictureStyle` çizmiştir. */
    val imageUrl: String?,
    /** SDK'nın seçtiği kanal. */
    val channelId: String,
    /** SDK'nın bildirim id'si (`_nid`'den). */
    val notificationId: Int,
)
