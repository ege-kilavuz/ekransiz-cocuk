package com.minikkasif.app.data

import android.content.Context
import android.content.SharedPreferences
import com.minikkasif.app.timer.TimerScheduler
import com.minikkasif.app.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

/**
 * Uygulamanın tek doğruluk kaynağı.
 *
 * Timer, XP, rozetler, widget ve Compose ekranları aynı `AppState` üzerinden okur.
 * HTML sürümündeki "localStorage + SharedPreferences iki ayrı gerçek" sorunu burada yok.
 */
class AppRepository private constructor(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val lock = Any()

    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppState> = _state.asStateFlow()

    companion object {
        private const val PREFS = "minik-kasif-kotlin-v1"
        private const val KEY_STATE = "state"

        @Volatile
        private var instance: AppRepository? = null

        fun get(context: Context): AppRepository =
            instance ?: synchronized(this) {
                instance ?: AppRepository(context.applicationContext).also { instance = it }
            }
    }

    // ---------------------------------------------------------------- altyapı

    private fun load(): AppState =
        StateCodec.decode(prefs.getString(KEY_STATE, null)) ?: AppState()

    private fun persist(state: AppState) {
        prefs.edit().putString(KEY_STATE, StateCodec.encode(state, includePin = true)).apply()
    }

    private fun update(block: (AppState) -> AppState) {
        val next: AppState
        synchronized(lock) {
            next = block(_state.value)
            _state.value = next
            persist(next)
        }
        WidgetUpdater.updateAll(context)
    }

    private fun updateProfile(block: (Profile) -> Profile) {
        update { state ->
            state.copy(
                profiles = state.profiles + (
                    state.activeProfileId to block(state.activeProfile)
                    )
            )
        }
    }

    fun refreshWidget() {
        WidgetUpdater.updateAll(context)
    }

    // ---------------------------------------------------------------- ayarlar

    fun setTheme(theme: ThemeId) = update { it.copy(theme = theme) }

    fun setFontSize(size: Int) = update { it.copy(fontSize = size.coerceIn(13, 22)) }

    fun setSoundEnabled(enabled: Boolean) = update { it.copy(soundEnabled = enabled) }

    fun setHighContrast(enabled: Boolean) = update { it.copy(highContrast = enabled) }

    fun setRequireApproval(enabled: Boolean) = update { it.copy(requireApproval = enabled) }

    fun setRoutine(id: String, enabled: Boolean) {
        if (Content.routines.none { it.id == id }) return
        update { state -> state.copy(routines = state.routines + (id to enabled)) }
    }

    fun setGoalMinutes(minutes: Int) {
        if (minutes !in Rules.timerChoices) return
        update { it.copy(goalMinutes = minutes) }
    }

    // ---------------------------------------------------------------- profil

    fun renameActive(name: String) {
        val cleaned = name.trim().take(Rules.MAX_NAME)
        updateProfile { it.copy(name = cleaned) }
    }

    fun setAvatar(avatar: String) {
        if (avatar !in Content.avatars) return
        updateProfile { it.copy(avatar = avatar) }
    }

    fun setAvatarColor(color: String) {
        if (color !in Content.avatarColors) return
        updateProfile { it.copy(avatarColor = color) }
    }

    fun addProfile(): String? {
        val current = _state.value
        if (current.profiles.size >= Rules.MAX_PROFILES) return null

        var id: String
        do {
            id = "p" + System.currentTimeMillis().toString(36) + Random.nextInt(10, 100)
        } while (current.profiles.containsKey(id))

        val index = current.profiles.size
        val profile = Profile(
            id = id,
            name = "Kaşif ${index + 1}",
            avatar = Content.avatars[index % Content.avatars.size],
            avatarColor = Content.avatarColors[index % Content.avatarColors.size]
        )
        update {
            it.copy(
                profiles = it.profiles + (id to profile),
                activeProfileId = id
            )
        }
        return id
    }

    /** Mola sürerken kaşif değiştirmeyi engeller; bitmiş molayı önce işler. */
    fun switchProfile(id: String): Boolean {
        val current = _state.value
        if (id == current.activeProfileId || !current.profiles.containsKey(id)) return false
        val timer = current.timer
        if (timer != null) {
            if (timer.endAt > System.currentTimeMillis()) return false
            settleTimer()
        }
        update { it.copy(activeProfileId = id) }
        return true
    }

    // ---------------------------------------------------------------- görevler

    fun completeActivity(activityId: String): ActionResult? {
        if (Content.activity(activityId) == null) return null
        val current = _state.value
        val today = DateUtils.todayKey()
        val status = Progression.status(current.activeProfile, activityId, today)
        if (status != MissionStatus.OPEN) return null

        if (current.requireApproval) {
            update { state ->
                val profile = state.activeProfile
                val pending = (
                    profile.pending + PendingTask(
                        activityId = activityId,
                        day = today,
                        at = System.currentTimeMillis()
                    )
                    ).takeLast(Rules.MAX_PENDING)
                state.copy(
                    profiles = state.profiles + (
                        state.activeProfileId to profile.copy(pending = pending)
                        )
                )
            }
            return ActionResult("Görev onaya gönderildi. ⏳")
        }
        return award(activityId, today)
    }

    fun approve(task: PendingTask): ActionResult? {
        val current = _state.value
        val profile = current.activeProfile
        val exists = profile.pending.any {
            it.activityId == task.activityId && it.day == task.day
        }
        if (!exists) return null

        val alreadyDone = profile.days[task.day]?.activities?.contains(task.activityId) == true
        if (alreadyDone) {
            removePending(task.activityId, task.day)
            return ActionResult("Bu görev zaten tamamlanmış. ✓")
        }

        val awarded = award(task.activityId, task.day) ?: return null
        return awarded.copy(message = "Onaylandı · ${awarded.message}")
    }

    fun reject(task: PendingTask): Boolean {
        val exists = _state.value.activeProfile.pending.any {
            it.activityId == task.activityId && it.day == task.day
        }
        if (!exists) return false
        removePending(task.activityId, task.day)
        return true
    }

    private fun removePending(activityId: String, day: String) {
        updateProfile { profile ->
            profile.copy(
                pending = profile.pending.filterNot {
                    it.activityId == activityId && it.day == day
                }
            )
        }
    }

    private fun award(activityId: String, day: String): ActionResult? {
        val item = Content.activity(activityId) ?: return null
        var result: ActionResult? = null

        update { state ->
            val profile = state.activeProfile
            val dayData = profile.days[day] ?: DayData()
            if (dayData.activities.contains(activityId)) {
                result = null
                return@update state
            }

            val updated = profile.copy(
                days = profile.days + (
                    day to dayData.copy(activities = dayData.activities + activityId)
                    ),
                done = profile.done + activityId,
                activityXp = profile.activityXp + item.xp,
                pending = profile.pending.filterNot {
                    it.activityId == activityId && it.day == day
                }
            )
            val newBadges = Progression.newBadges(profile, updated, day)
            result = ActionResult(
                message = newBadges.firstOrNull()?.let {
                    "Yeni başarım: ${it.name} ${it.emoji}"
                } ?: "Harika! ${item.xp} XP kazandın. ⭐",
                newBadge = newBadges.firstOrNull()
            )
            state.copy(
                profiles = state.profiles + (state.activeProfileId to updated)
            )
        }
        return result
    }

    // ---------------------------------------------------------------- mola sayacı

    /**
     * Tek giriş noktası. UI, widget hızlı başlatma, bildirim ve Boot alıcısı
     * hep buradan geçer. Süre bitmişse kredi bir kez işlenir.
     */
    fun startTimer(minutes: Int, updateGoal: Boolean = true): Boolean {
        val requested = minutes.coerceIn(1, Rules.MAX_TIMER_MINUTES)
        val now = System.currentTimeMillis()
        val current = _state.value

        if (current.timer != null && current.timer.endAt > now) return false
        if (current.timer != null) settleTimer(now)

        val endAt = now + requested * 60_000L
        update { state ->
            state.copy(
                timer = TimerState(endAt, requested),
                goalMinutes = if (updateGoal && requested in Rules.timerChoices) {
                    requested
                } else {
                    state.goalMinutes
                }
            )
        }
        TimerScheduler.schedule(context, endAt, requested)
        return true
    }

    fun cancelTimer() {
        if (_state.value.timer == null) {
            TimerScheduler.cancel(context)
            return
        }
        update { it.copy(timer = null) }
        TimerScheduler.cancel(context)
    }

    /**
     * Süresi dolmuş molayı işler: dakika, seans, XP, sticker ve rozetler.
     * Alarm alıcısı ve uygulama geri geldiğinde aynı fonksiyon çağrılır.
     */
    fun settleTimer(now: Long = System.currentTimeMillis()): TimerOutcome? {
        var outcome: TimerOutcome? = null

        synchronized(lock) {
            val current = _state.value
            val timer = current.timer
            if (timer == null || timer.endAt > now) return null

            val day = DateUtils.keyAt(timer.endAt)
            val profile = current.activeProfile
            val dayData = profile.days[day] ?: DayData()
            val xp = Progression.timerXpFor(timer.minutes)

            val updated = profile.copy(
                days = profile.days + (
                    day to dayData.copy(
                        timerMinutes = (dayData.timerMinutes + timer.minutes).coerceAtMost(1440),
                        timerSessions = dayData.timerSessions + 1,
                        timerXp = dayData.timerXp + xp
                    )
                    )
            )
            val withStickers = updated.copy(
                stickers = (
                    updated.stickers + Progression.stickersEarned(
                        updated,
                        current.goalMinutes,
                        day
                    )
                    ).toSet()
            )
            val newBadges = Progression.newBadges(profile, withStickers, day)
            val newStickers = (withStickers.stickers - profile.stickers).toList()

            val next = current.copy(
                timer = null,
                profiles = current.profiles + (current.activeProfileId to withStickers)
            )
            _state.value = next
            persist(next)

            outcome = TimerOutcome(
                minutes = timer.minutes,
                xp = xp,
                newStickers = newStickers,
                newBadges = newBadges
            )
        }

        WidgetUpdater.updateAll(context)
        return outcome
    }

    // ---------------------------------------------------------------- pano

    fun addPost(text: String): Boolean {
        val trimmed = text.trim().take(Rules.MAX_POST)
        if (trimmed.isBlank()) return false

        update { state ->
            val profile = state.activeProfile
            val post = Post(
                id = "m" + System.currentTimeMillis().toString(36) +
                    Random.nextInt(1000, 10000).toString(36),
                profileId = state.activeProfileId,
                name = profile.name.ifBlank { "Kaşif" },
                avatar = profile.avatar,
                avatarColor = profile.avatarColor,
                text = trimmed,
                at = System.currentTimeMillis()
            )
            state.copy(board = (state.board + post).takeLast(Rules.MAX_POSTS))
        }
        return true
    }

    fun deletePost(id: String): Boolean {
        var deleted = false
        update { state ->
            val post = state.board.firstOrNull { it.id == id }
            if (post == null || post.profileId != state.activeProfileId) {
                state
            } else {
                deleted = true
                state.copy(board = state.board.filterNot { it.id == id })
            }
        }
        return deleted
    }

    // ---------------------------------------------------------------- PIN

    fun hasPin(): Boolean = _state.value.let {
        !it.pinHash.isNullOrBlank() && !it.pinSalt.isNullOrBlank()
    }

    fun setPin(pin: String): Boolean {
        if (!PinHasher.isValid(pin)) return false
        val salt = PinHasher.newSalt()
        update { it.copy(pinSalt = salt, pinHash = PinHasher.hash(pin, salt)) }
        return true
    }

    fun verifyPin(pin: String): Boolean = _state.value.let {
        PinHasher.verify(pin, it.pinSalt, it.pinHash)
    }

    fun clearPin() = update { it.copy(pinHash = null, pinSalt = null) }

    // ---------------------------------------------------------------- yedek

    fun exportJson(): String = Backup.export(_state.value)

    /**
     * İçe aktarımda mevcut PIN korunur; yedekte PIN yoktur.
     * Süren mola iptal edilir, böylece eski bir timer yeni veriye sarkmaz.
     */
    fun importJson(raw: String): Boolean {
        val imported = Backup.import(raw) ?: return false
        val current = _state.value
        TimerScheduler.cancel(context)
        val next = imported.copy(
            pinHash = current.pinHash,
            pinSalt = current.pinSalt,
            timer = null
        )
        update { next }
        return true
    }
}
