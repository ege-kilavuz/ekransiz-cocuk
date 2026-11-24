package com.minikkasif.app.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Tek doğruluk kaynağının JSON kodlayıcısı.
 *
 * - Dışa aktarılan yedeklerde PIN asla yer almaz.
 * - Eski HTML sürümünün yedeği (profiles/days/timerDays/timerEnd) de okunabilir.
 * - Her alan sınırlandırılır; bozuk yedek uygulamayı kilitleyemez.
 */
object StateCodec {

    const val VERSION = 4
    private val idPattern = Regex("^[A-Za-z0-9_-]{1,24}$")
    private val hashPattern = Regex("^[0-9a-f]{64}$")

    fun encode(state: AppState, includePin: Boolean): String {
        val root = JSONObject()
        root.put("app", "ekransiz-cocuk")
        root.put("version", VERSION)
        root.put("theme", state.theme.key)
        root.put("fontSize", state.fontSize)
        root.put("soundEnabled", state.soundEnabled)
        root.put("highContrast", state.highContrast)
        root.put("requireApproval", state.requireApproval)
        root.put("goalMinutes", state.goalMinutes)
        root.put("activeProfile", state.activeProfileId)

        if (includePin) {
            root.put("pinHash", state.pinHash ?: JSONObject.NULL)
            root.put("pinSalt", state.pinSalt ?: JSONObject.NULL)
        }

        root.put("routines", JSONObject().apply {
            state.routines.forEach { (id, enabled) -> put(id, enabled) }
        })

        root.put("profiles", JSONObject().apply {
            state.profiles.forEach { (id, profile) -> put(id, encodeProfile(profile)) }
        })

        root.put("board", JSONArray().apply {
            state.board.forEach { put(encodePost(it)) }
        })

        root.put(
            "timer",
            state.timer?.let {
                JSONObject().put("end", it.endAt).put("minutes", it.minutes)
            } ?: JSONObject.NULL
        )

        return root.toString()
    }

    /** Geçersiz/boş metinde null döner; çağıran taraf varsayılana düşer. */
    fun decode(raw: String?): AppState? {
        if (raw.isNullOrBlank()) return null
        return try {
            val root = JSONObject(raw)
            val data = root.optJSONObject("data") ?: root
            if (!looksLikeState(data)) return null
            decodeRoot(data)
        } catch (_: Exception) {
            null
        }
    }

    private fun looksLikeState(data: JSONObject): Boolean =
        data.has("profiles") ||
            data.has("days") ||
            data.has("done") ||
            data.has("timerDays") ||
            data.has("timerEnd")

    private fun decodeRoot(data: JSONObject): AppState {
        val fontSize = data.optInt("fontSize", 15).coerceIn(13, 22)
        val goal = data.optInt("goalMinutes", data.optInt("minutes", 30))
            .takeIf { it in Rules.timerChoices }
            ?: Rules.MINUTE_GOAL

        val routines = mutableMapOf<String, Boolean>()
        data.optJSONObject("routines")?.let { obj ->
            Content.routines.forEach { routine ->
                if (obj.has(routine.id)) {
                    routines[routine.id] = obj.optBoolean(routine.id, false)
                }
            }
        }

        val profiles = mutableMapOf<String, Profile>()
        val profilesObj = data.optJSONObject("profiles")
        if (profilesObj != null) {
            profilesObj.keys().asSequence().take(Rules.MAX_PROFILES).forEachIndexed { index, id ->
                if (!idPattern.matches(id)) return@forEachIndexed
                val obj = profilesObj.optJSONObject(id) ?: return@forEachIndexed
                profiles[id] = decodeProfile(obj, "Kaşif ${index + 1}", id)
            }
        }
        if (profiles.isEmpty()) {
            profiles["p1"] = decodeProfile(data, "Kaşif", "p1")
        }

        val active = data.optString("activeProfile", "")
            .takeIf { profiles.containsKey(it) }
            ?: profiles.keys.first()

        val board = mutableListOf<Post>()
        data.optJSONArray("board")?.let { array ->
            for (index in 0 until array.length()) {
                val obj = array.optJSONObject(index) ?: continue
                decodePost(obj)?.let { board += it }
            }
        }

        val timerObject = data.optJSONObject("timer")
        val timer = if (timerObject != null) {
            val end = timerObject.optLong("end", 0L)
            val minutes = timerObject.optInt("minutes", 0)
            safeTimer(end, minutes)
        } else {
            safeTimer(
                data.optLong("timerEnd", 0L),
                data.optInt("timerMinutes", 0)
            )
        }

        var pinHash: String? = data.optString("pinHash", "")
            .takeIf { hashPattern.matches(it) }
        var pinSalt: String? = data.optString("pinSalt", "")
            .takeIf { it.length in 8..64 }
        if (pinHash == null || pinSalt == null) {
            pinHash = null
            pinSalt = null
        }

        return AppState(
            profiles = profiles,
            activeProfileId = active,
            theme = ThemeId.fromKey(data.optString("theme", ThemeId.FOREST.key)),
            fontSize = fontSize,
            soundEnabled = data.optBoolean("soundEnabled", true),
            highContrast = data.optBoolean("highContrast", false),
            requireApproval = data.optBoolean("requireApproval", true),
            routines = routines,
            goalMinutes = goal,
            pinHash = pinHash,
            pinSalt = pinSalt,
            board = board.takeLast(Rules.MAX_POSTS),
            timer = timer
        )
    }

    private fun encodeProfile(profile: Profile): JSONObject = JSONObject().apply {
        put("name", profile.name)
        put("avatar", profile.avatar)
        put("avatarColor", profile.avatarColor)
        put("activityXp", profile.activityXp)
        put("done", JSONArray(profile.done.sorted()))
        put("days", JSONObject().apply {
            profile.days.forEach { (day, data) ->
                put(
                    day,
                    JSONObject()
                        .put("a", JSONArray(data.activities))
                        .put("m", data.timerMinutes)
                        .put("s", data.timerSessions)
                        .put("x", data.timerXp)
                )
            }
        })
        put("pending", JSONArray().apply {
            profile.pending.forEach {
                put(
                    JSONObject()
                        .put("id", it.activityId)
                        .put("day", it.day)
                        .put("at", it.at)
                )
            }
        })
        put("stickers", JSONArray(profile.stickers.sorted()))
        put("celebrated", JSONArray(profile.celebrated.sorted()))
    }

    private fun encodePost(post: Post): JSONObject = JSONObject().apply {
        put("id", post.id)
        put("pid", post.profileId)
        put("name", post.name)
        put("avatar", post.avatar)
        put("avatarColor", post.avatarColor)
        put("text", post.text)
        put("at", post.at)
    }

    private fun decodeProfile(obj: JSONObject, fallbackName: String, id: String): Profile {
        val name = obj.optString("name", fallbackName).trim().take(Rules.MAX_NAME)
        val avatar = obj.optString("avatar", Content.avatars.first())
            .takeIf { it in Content.avatars }
            ?: Content.avatars.first()
        val avatarColor = obj.optString("avatarColor", Content.avatarColors.first())
            .takeIf { it in Content.avatarColors }
            ?: Content.avatarColors.first()

        val done = mutableSetOf<String>()
        obj.optJSONArray("done")?.strings()?.forEach { activityId ->
            if (activityId in Content.validIds) done += activityId
        }

        val days = decodeDays(obj, done)
        val pending = decodePending(obj, days)
        val stickers = obj.optJSONArray("stickers")?.strings()
            ?.filter { activityId -> Content.stickers.any { it.id == activityId } }
            ?.toSet()
            ?: emptySet()
        val celebrated = decodeCelebrated(obj)

        val rawXp = if (obj.has("activityXp")) obj.optInt("activityXp", 0) else -1
        val activityXp = if (rawXp >= 0) {
            rawXp
        } else {
            done.sumOf { Content.activity(it)?.xp ?: 0 }
        }

        return Profile(
            id = id,
            name = name,
            avatar = avatar,
            avatarColor = avatarColor,
            activityXp = activityXp.coerceAtLeast(0),
            done = done,
            days = days,
            pending = pending,
            stickers = stickers,
            celebrated = celebrated
        )
    }

    private fun decodeDays(obj: JSONObject, done: MutableSet<String>): Map<String, DayData> {
        val result = mutableMapOf<String, DayData>()

        obj.optJSONObject("days")?.let { daysObject ->
            daysObject.keys().forEach { day ->
                if (!DateUtils.validDay(day)) return@forEach
                when (val value = daysObject.opt(day)) {
                    is JSONArray -> {
                        val activities = value.strings()
                            .filter { it in Content.validIds }
                            .distinct()
                        if (activities.isNotEmpty()) {
                            result[day] = DayData(activities = activities)
                            done += activities
                        }
                    }

                    is JSONObject -> {
                        val activities = (
                            value.optJSONArray("a")?.strings()
                                ?: value.optJSONArray("activities")?.strings()
                                ?: emptyList()
                            ).filter { it in Content.validIds }.distinct()
                        val minutes = value.optInt("m", value.optInt("minutes", 0))
                            .coerceIn(0, 1440)
                        val sessions = value.optInt("s", value.optInt("sessions", 0))
                            .coerceIn(0, 100)
                        val xp = value.optInt("x", value.optInt("xp", 0))
                            .coerceIn(0, 10_000)
                        if (activities.isNotEmpty() || minutes > 0 || sessions > 0 || xp > 0) {
                            result[day] = DayData(activities, minutes, sessions, xp)
                            done += activities
                        }
                    }
                }
            }
        }

        // Eski HTML sürümü ayrı bir timerDays haritası tutuyordu.
        obj.optJSONObject("timerDays")?.let { timerDays ->
            timerDays.keys().forEach { day ->
                if (!DateUtils.validDay(day)) return@forEach
                val value = timerDays.optJSONObject(day) ?: return@forEach
                val minutes = value.optInt("minutes", 0).coerceIn(0, 1440)
                val sessions = value.optInt("sessions", 0).coerceIn(0, 100)
                val xp = value.optInt("xp", 0).coerceIn(0, 10_000)
                if (minutes == 0 && sessions == 0 && xp == 0) return@forEach
                val existing = result[day] ?: DayData()
                result[day] = existing.copy(
                    timerMinutes = maxOf(existing.timerMinutes, minutes),
                    timerSessions = maxOf(existing.timerSessions, sessions),
                    timerXp = maxOf(existing.timerXp, xp)
                )
            }
        }

        return result.entries
            .sortedByDescending { it.key }
            .take(Rules.MAX_DAYS)
            .associate { it.key to it.value }
    }

    private fun decodePending(obj: JSONObject, days: Map<String, DayData>): List<PendingTask> {
        val pending = mutableListOf<PendingTask>()
        obj.optJSONArray("pending")?.let { array ->
            for (index in 0 until array.length()) {
                if (pending.size >= Rules.MAX_PENDING) break
                val item = array.optJSONObject(index) ?: continue
                val activityId = item.optString("id", "")
                if (activityId !in Content.validIds) continue
                val day = item.optString("day", "")
                    .takeIf { DateUtils.validDay(it) }
                    ?: DateUtils.todayKey()
                if (days[day]?.activities?.contains(activityId) == true) continue
                if (pending.any { it.activityId == activityId && it.day == day }) continue
                pending += PendingTask(
                    activityId = activityId,
                    day = day,
                    at = item.optLong("at", System.currentTimeMillis())
                )
            }
        }
        return pending
    }

    private fun decodeCelebrated(obj: JSONObject): Set<String> {
        val days = mutableSetOf<String>()
        obj.optJSONArray("celebrated")?.strings()?.forEach { day ->
            if (DateUtils.validDay(day)) days += day
        }
        obj.optJSONObject("celebrated")?.let { celebrated ->
            celebrated.keys().forEach { day ->
                if (DateUtils.validDay(day) && celebrated.optBoolean(day, false)) days += day
            }
        }
        return days.sortedDescending().take(Rules.MAX_DAYS).toSet()
    }

    private fun decodePost(obj: JSONObject): Post? {
        val text = obj.optString("text", "").trim().take(Rules.MAX_POST)
        val at = obj.optLong("at", 0L)
        if (text.isBlank() || at <= 0L) return null

        val id = obj.optString("id", "")
            .takeIf { idPattern.matches(it) }
            ?: "m" + System.nanoTime().toString(36)
        val name = obj.optString("name", "").take(Rules.MAX_NAME).ifBlank { "Kaşif" }
        val avatar = obj.optString("avatar", Content.avatars.first())
            .takeIf { it in Content.avatars }
            ?: Content.avatars.first()
        val avatarColor = obj.optString("avatarColor", Content.avatarColors.first())
            .takeIf { it in Content.avatarColors }
            ?: Content.avatarColors.first()

        return Post(
            id = id,
            profileId = obj.optString("pid", "").take(24),
            name = name,
            avatar = avatar,
            avatarColor = avatarColor,
            text = text,
            at = at
        )
    }

    private fun safeTimer(end: Long, minutes: Int): TimerState? {
        if (end <= 0L || minutes !in 1..Rules.MAX_TIMER_MINUTES) return null
        val maxEnd = System.currentTimeMillis() + Rules.MAX_TIMER_MINUTES * 60_000L
        return TimerState(endAt = end.coerceAtMost(maxEnd), minutes = minutes)
    }

    private fun JSONArray.strings(): List<String> {
        val values = mutableListOf<String>()
        for (index in 0 until length()) {
            val value = opt(index)
            if (value is String && value.isNotBlank()) values += value
        }
        return values
    }
}
