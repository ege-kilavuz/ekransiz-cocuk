package com.minikkasif.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.minikkasif.app.MainActivity
import com.minikkasif.app.R
import com.minikkasif.app.data.AppRepository
import com.minikkasif.app.data.AppState
import com.minikkasif.app.data.DateUtils
import com.minikkasif.app.data.Progression
import com.minikkasif.app.data.Rules
import com.minikkasif.app.data.ThemeId
import com.minikkasif.app.timer.TimerReceiver
import com.minikkasif.app.timer.TimerScheduler
import kotlin.math.roundToInt

/**
 * Widget, ayrı bir sayaç tutmaz; doğrudan `AppRepository` durumundan beslenir.
 * Böylece "widget 45 dk, uygulama 0 dk" gibi çelişkiler oluşmaz.
 */
object WidgetUpdater {

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context) ?: return
        val ids = manager.getAppWidgetIds(
            ComponentName(context, ScreenFreeWidget::class.java)
        )
        if (ids == null || ids.isEmpty()) return

        val state = AppRepository.get(context).state.value
        ids.forEach { id -> render(context, manager, id, state) }
    }

    private fun render(
        context: Context,
        manager: AppWidgetManager,
        widgetId: Int,
        state: AppState
    ) {
        val profile = state.activeProfile
        val today = DateUtils.todayKey()
        val day = Progression.today(profile, today)
        val minutes = day.timerMinutes
        val goal = state.goalMinutes.takeIf { it in Rules.timerChoices } ?: Rules.MINUTE_GOAL
        val percent = if (goal > 0) {
            ((minutes * 100f) / goal).roundToInt().coerceIn(0, 100)
        } else {
            0
        }
        val done = minutes >= goal
        val xp = Progression.totalXp(profile)
        val streak = Progression.streak(profile, today)
        val left = state.timer?.endAt?.minus(System.currentTimeMillis()) ?: 0L
        val name = profile.name
        val avatar = profile.avatar.ifBlank { "🦊" }
        val theme = state.theme

        val views = RemoteViews(context.packageName, R.layout.screen_free_widget)

        views.setTextViewText(
            R.id.widget_title,
            if (name.isBlank()) {
                "${theme.emoji} Ekransız Çocuk"
            } else {
                "${theme.emoji} Merhaba, $name"
            }
        )
        views.setTextViewText(R.id.widget_avatar, avatar)
        views.setTextViewText(R.id.widget_xp, "⭐ $xp XP")
        views.setTextViewText(R.id.widget_minutes, minutes.toString())
        views.setTextViewText(R.id.widget_goal, "$minutes/$goal dk")
        views.setTextViewText(R.id.widget_streak, "🔥 $streak gün seri")
        views.setTextViewText(
            R.id.widget_caption,
            if (left > 0) {
                "Mola sürüyor · ${maxOf(1, Math.round(left / 60_000f))} dk kaldı"
            } else {
                "bugün ekransız zaman"
            }
        )
        views.setTextViewText(
            R.id.widget_message,
            when {
                done -> "Hedef tamam! 🌟"
                minutes <= 0 -> "Bugün bir mola ver! 🌱"
                minutes < goal -> "Harika gidiyorsun! 🌿"
                else -> "Hedef tamam! 🎉"
            }
        )
        views.setProgressBar(R.id.widget_progress, 100, percent, false)

        val background = if (done) R.drawable.widget_bg_celebration else backgroundFor(theme)
        val chip = if (theme == ThemeId.NIGHT) R.drawable.widget_chip_night else R.drawable.widget_chip
        val badge = if (theme == ThemeId.NIGHT) R.drawable.widget_chip_night else R.drawable.widget_badge

        views.setInt(R.id.widget_root, "setBackgroundResource", background)
        views.setInt(R.id.widget_xp, "setBackgroundResource", chip)
        views.setInt(R.id.widget_streak, "setBackgroundResource", chip)
        views.setInt(R.id.widget_open, "setBackgroundResource", chip)
        views.setInt(R.id.widget_avatar, "setBackgroundResource", badge)
        views.setInt(R.id.widget_quick, "setBackgroundResource", badge)

        val palette = paletteFor(theme)
        views.setTextColor(R.id.widget_title, palette[0])
        views.setTextColor(R.id.widget_minutes, palette[1])
        views.setTextColor(R.id.widget_unit, palette[2])
        views.setTextColor(R.id.widget_goal, palette[2])
        views.setTextColor(R.id.widget_caption, palette[3])
        views.setTextColor(R.id.widget_xp, palette[4])
        views.setTextColor(R.id.widget_streak, palette[4])
        views.setTextColor(R.id.widget_message, palette[5])
        views.setTextColor(R.id.widget_quick, palette[6])
        views.setTextColor(R.id.widget_open, palette[6])

        val quickIntent = Intent(context, TimerReceiver::class.java)
            .setAction(TimerScheduler.ACTION_QUICK)
        val quickPending = PendingIntent.getBroadcast(
            context,
            3004,
            quickIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_quick, quickPending)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val openPending = PendingIntent.getActivity(
            context,
            3001,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, openPending)
        views.setOnClickPendingIntent(R.id.widget_open, openPending)

        manager.updateAppWidget(widgetId, views)
    }

    private fun backgroundFor(theme: ThemeId): Int = when (theme) {
        ThemeId.SKY -> R.drawable.widget_bg_sky
        ThemeId.NIGHT -> R.drawable.widget_bg_night
        ThemeId.CANDY -> R.drawable.widget_bg_candy
        ThemeId.OCEAN -> R.drawable.widget_bg_ocean
        ThemeId.MONO -> R.drawable.widget_bg_mono
        ThemeId.FOREST -> R.drawable.widget_bg
    }

    /** {başlık, dakika, vurgu, açıklama, çip metni, mesaj, buton} */
    private fun paletteFor(theme: ThemeId): IntArray = when (theme) {
        ThemeId.SKY -> intArrayOf(
            0xff173a55.toInt(), 0xff0f5a8a.toInt(), 0xff2387c7.toInt(),
            0xff5d7e94.toInt(), 0xff70551a.toInt(), 0xff9a6400.toInt(),
            0xff173a55.toInt()
        )

        ThemeId.NIGHT -> intArrayOf(
            0xfff3f6ff.toInt(), 0xffffd166.toInt(), 0xffffd166.toInt(),
            0xffc3cfee.toInt(), 0xff202a44.toInt(), 0xffffd166.toInt(),
            0xff202a44.toInt()
        )

        ThemeId.CANDY -> intArrayOf(
            0xff4a2740.toInt(), 0xffb1346f.toInt(), 0xffd95b9c.toInt(),
            0xff94617f.toInt(), 0xff70551a.toInt(), 0xff9e2f63.toInt(),
            0xff4a2740.toInt()
        )

        ThemeId.OCEAN -> intArrayOf(
            0xff17423f.toInt(), 0xff0d6f68.toInt(), 0xff159c94.toInt(),
            0xff5b8b86.toInt(), 0xff70551a.toInt(), 0xff94500d.toInt(),
            0xff17423f.toInt()
        )

        ThemeId.MONO -> intArrayOf(
            0xff111111.toInt(), 0xff000000.toInt(), 0xff282828.toInt(),
            0xff555555.toInt(), 0xff111111.toInt(), 0xff333333.toInt(),
            0xff111111.toInt()
        )

        ThemeId.FOREST -> intArrayOf(
            0xff2f5a34.toInt(), 0xff254d29.toInt(), 0xff557c50.toInt(),
            0xff6b7a68.toInt(), 0xff70551a.toInt(), 0xff8a6d20.toInt(),
            0xff2f5a34.toInt()
        )
    }
}
