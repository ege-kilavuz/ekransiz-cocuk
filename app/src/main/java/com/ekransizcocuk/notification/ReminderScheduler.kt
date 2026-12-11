package com.ekransizcocuk.notification

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ekransizcocuk.R
import com.ekransizcocuk.data.ReminderContent
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Günlük ekransız oyun hatırlatıcısını WorkManager ile zamanlar.
 * Kullanıcı kapattığında veya bildirim izni yoksa iş iptal edilir.
 */
object ReminderScheduler {

    const val CHANNEL_ID = "ekransiz_gunluk"
    private const val CHANNEL_NAME = "Günlük ekransız oyun hatırlatıcısı"
    private const val WORK_NAME = "ekransiz_gunluk_hatirlatici"
    private const val TAG = "ekransiz-reminder"

    const val DEFAULT_HOUR = 19

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Her gün seçtiğiniz saatte bugünün ekransız oyununu hatırlatır."
        }
        manager.createNotificationChannel(channel)
    }

    /** Hatırlatıcıyı açar/kapatır. Uygulama açılışında da çağrılarak durum eşitlenir. */
    fun sync(context: Context, enabled: Boolean, hour: Int) {
        if (!enabled || !canPost(context)) {
            cancel(context)
            return
        }
        ensureChannel(context)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelayMillis(hour), TimeUnit.MILLISECONDS)
            .addTag(TAG)
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NAME)
    }

    /** Bildirim gönderme izni var mı? API 33+ için çalışma zamanı izni gerekir. */
    fun canPost(context: Context): Boolean {
        val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /**
     * Bugün [hour]:00 çoktan geçtiyse yarına, geçmediyse bugüne kalan milisaniye.
     * Test edilebilir olması için [now] parametresi açıktır.
     */
    fun initialDelayMillis(hour: Int, now: Long = System.currentTimeMillis()): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
        }
        return (calendar.timeInMillis - now).coerceAtLeast(60_000L)
    }
}

/** Hatırlatıcı bildirimi. Kullanıcı dokununca uygulama açılır. */
class ReminderWorker(
    context: Context,
    params: androidx.work.WorkerParameters
) : androidx.work.Worker(context, params) {

    @SuppressLint("MissingPermission")
    override fun doWork(): Result {
        val context = applicationContext
        if (!ReminderScheduler.canPost(context)) return Result.success()

        val state = com.ekransizcocuk.data.UserRepository(context).load()
        if (!state.remindersEnabled) return Result.success()

        ReminderScheduler.ensureChannel(context)
        val activity = ReminderContent.pickActivity(state)

        val title = activity?.let { "🌱 Bugünün oyunu: ${it.title}" }
            ?: "🌱 Bugünün ekransız oyunu"
        val detail = activity?.let {
            "${it.ageLabel} · ${it.prepLabel} · ${it.domain.label}"
        } ?: "5 dakikalık bir ekransız mola iyi gelir."
        val body = "$detail\nEkransız bir an için birlikte oynayın 💚"

        val intent = Intent(context, com.ekransizcocuk.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(detail)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
        return Result.success()
    }

    private companion object {
        const val REQUEST_CODE = 4_201
        const val NOTIFICATION_ID = 4_201
    }
}
