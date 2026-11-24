package com.minikkasif.app.timer

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.minikkasif.app.MainActivity
import com.minikkasif.app.R

object TimerScheduler {

    const val CHANNEL_ID = "ekransiz_mola"
    const val NOTIFICATION_ID = 1001

    const val ACTION_ALARM = "com.minikkasif.app.ALARM"
    const val ACTION_QUICK = "com.minikkasif.app.QUICK_TIMER"
    const val ACTION_EXTEND = "com.minikkasif.app.EXTEND_TIMER"
    const val ACTION_DISMISS = "com.minikkasif.app.DISMISS_TIMER"
    const val EXTRA_MINUTES = "minutes"

    private const val ALARM_REQUEST = 2001
    private const val REQUEST_OPEN = 3001
    private const val REQUEST_EXTEND = 3002
    private const val REQUEST_DISMISS = 3003
    private const val REQUEST_QUICK = 3004

    private const val EXACT_ALARM_PREFS = "ekransiz_alarm"
    private const val KEY_ASKED_EXACT = "asked_exact_alarm"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Ekransız süre",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Ekransız süre bitince haber verir."
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 250, 150, 250)
            setSound(
                Settings.System.DEFAULT_NOTIFICATION_URI,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()
            )
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    fun schedule(context: Context, endAt: Long, minutes: Int) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = alarmIntent(context, minutes)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                // Kullanıcı tam alarm iznini vermediyse sistemin izin verdiği en yakın zamana bırak.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endAt, pendingIntent)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endAt, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endAt, pendingIntent)
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager?.cancel(alarmIntent(context, 0))
        clearNotification(context)
    }

    fun clearNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    @SuppressLint("MissingPermission")
    fun showFinishedNotification(context: Context, minutes: Int) {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val body = if (minutes > 0) {
            "$minutes dakikalık ekransız süre tamamlandı. Birlikte geçirdiğiniz zaman için teşekkürler."
        } else {
            "Ekransız süre tamamlandı."
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_timer)
            .setContentTitle("Ekransız süre tamamlandı ⏰")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(
                R.drawable.ic_timer,
                "5 dk daha",
                actionIntent(context, ACTION_EXTEND, REQUEST_EXTEND)
            )
            .addAction(
                R.drawable.ic_timer,
                "Kapat",
                actionIntent(context, ACTION_DISMISS, REQUEST_DISMISS)
            )

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            builder.setDefaults(NotificationCompat.DEFAULT_ALL)
            builder.setVibrate(longArrayOf(0, 250, 150, 250))
        }

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
    }

    /**
     * Tam alarm izni olmayan cihazlarda kullanıcıyı ayara yönlendirmek için.
     * Play politikası gereği `USE_EXACT_ALARM` yerine yalnızca SCHEDULE_EXACT_ALARM kullanıyoruz.
     */
    fun exactAlarmSettingsIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        val manager = context.getSystemService(AlarmManager::class.java) ?: return null
        if (manager.canScheduleExactAlarms()) return null
        return Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = android.net.Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun markExactAlarmAsked(context: Context) {
        context.getSharedPreferences(EXACT_ALARM_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ASKED_EXACT, true)
            .apply()
    }

    fun hasAskedExactAlarm(context: Context): Boolean =
        context.getSharedPreferences(EXACT_ALARM_PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ASKED_EXACT, false)

    private fun alarmIntent(context: Context, minutes: Int): PendingIntent {
        val intent = Intent(context, TimerReceiver::class.java).apply {
            action = ACTION_ALARM
            putExtra(EXTRA_MINUTES, minutes)
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun actionIntent(context: Context, action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, TimerReceiver::class.java).setAction(action)
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_OPEN,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
