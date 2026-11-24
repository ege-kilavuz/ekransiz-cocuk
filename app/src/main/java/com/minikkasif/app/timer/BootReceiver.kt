package com.minikkasif.app.timer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.minikkasif.app.data.AppRepository

/**
 * Cihaz açıldığında alarmlar kaybolur.
 *
 * - Süre bu arada dolduysa krediyi işler (XP kaybolmaz).
 * - Hâlâ sürüyorsa alarmı yeniden kurar.
 *
 * Bu alıcı tek başına dışa açıktır; diğer timer aksiyonları uygulama içinde kalır.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return

        val repository = AppRepository.get(context)
        repository.settleTimer()

        val timer = repository.state.value.timer
        if (timer != null && timer.endAt > System.currentTimeMillis()) {
            TimerScheduler.schedule(context, timer.endAt, timer.minutes)
        }
        repository.refreshWidget()
    }
}
