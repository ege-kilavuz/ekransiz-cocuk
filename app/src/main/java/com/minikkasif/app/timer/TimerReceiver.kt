package com.minikkasif.app.timer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.minikkasif.app.data.AppRepository

/**
 * Alarm, bildirim aksiyonları ve widget hızlı başlatma.
 *
 * Tüm durum değişiklikleri `AppRepository` üzerinden yapılır. Bu alıcı dışa
 * kapalıdır; PendingIntent'ler uygulamanın kendi kimliğiyle gönderilir.
 */
class TimerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val repository = AppRepository.get(context)

        when (action) {
            TimerScheduler.ACTION_QUICK -> {
                repository.startTimer(10, updateGoal = false)
            }

            TimerScheduler.ACTION_EXTEND -> {
                TimerScheduler.clearNotification(context)
                // Eski süre zaten kapandı; 5 dakikalık yeni bir mola başlat.
                // Böylece "5 dk daha" eski dakikaları ikinci kez saymaz.
                repository.startTimer(5, updateGoal = false)
            }

            TimerScheduler.ACTION_DISMISS -> {
                TimerScheduler.clearNotification(context)
            }

            TimerScheduler.ACTION_ALARM -> {
                val outcome = repository.settleTimer()
                val minutes = outcome?.minutes
                    ?: intent.getIntExtra(TimerScheduler.EXTRA_MINUTES, 0)
                TimerScheduler.showFinishedNotification(context, minutes)
                repository.refreshWidget()
            }
        }
    }
}
