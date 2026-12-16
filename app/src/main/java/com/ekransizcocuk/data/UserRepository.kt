package com.ekransizcocuk.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Yerel veri deposunun sözleşmesi. Uygulamada [UserRepository], testlerde bellek içi
 * bir uygulama kullanılır.
 */
interface UserStateStore {
    fun load(): UserState
    fun save(state: UserState)
}

/**
 * Tüm veriler yalnızca cihazda, uygulamanın özel SharedPreferences alanında tutulur.
 * KVKK anonim mod: isim, fotoğraf, konum veya hesap bilgisi istenmez.
 */
class UserRepository(context: Context) : UserStateStore {

    private val prefs = context.applicationContext
        .getSharedPreferences("ekransizcocuk_local", Context.MODE_PRIVATE)

    override fun load(): UserState {
        val raw = prefs.getString(KEY_DATA, null) ?: return UserState()
        return runCatching {
            val json = JSONObject(raw)
            val favorites = json.optJSONArray("favorites").toStringSet()
            val checklist = json.optJSONArray("checklist").toStringSet()

            val logsJson = json.optJSONArray("logs") ?: JSONArray()
            val logs = buildList {
                for (i in 0 until logsJson.length()) {
                    val o = logsJson.optJSONObject(i) ?: continue
                    val domain = Domain.entries.firstOrNull { it.name == o.optString("domain") } ?: Domain.MOTOR
                    add(
                        LogEntry(
                            day = o.optInt("day"),
                            activityId = o.optString("activityId"),
                            domain = domain,
                            value = o.optString("value"),
                            moodAfter = o.optString("moodAfter"),
                            minutes = o.optInt("minutes", 30),
                            eyeContact = o.optBoolean("eyeContact"),
                            processPraise = o.optBoolean("processPraise"),
                            laughed = o.optBoolean("laughed"),
                            wasHircin = o.optBoolean("wasHircin")
                        )
                    )
                }
            }

            val age = json.optInt("ageIndex", 1).coerceIn(0, AgeGroup.entries.lastIndex)

            val feedbackJson = json.optJSONArray("feedback") ?: JSONArray()
            val feedback = buildList {
                for (i in 0 until feedbackJson.length()) {
                    val o = feedbackJson.optJSONObject(i) ?: continue
                    val activityId = o.optString("activityId")
                    if (activityId.isBlank()) continue
                    val tags = o.optJSONArray("tags").toStringSet()
                        .mapNotNull { FeedbackTag.fromKey(it) }
                        .toSet()
                    add(
                        ActivityFeedback(
                            activityId = activityId,
                            day = o.optInt("day"),
                            createdAt = o.optLong("createdAt"),
                            mood = AfterMood.fromKey(o.optString("mood")) ?: AfterMood.IYI,
                            difficulty = Difficulty.fromKey(o.optString("difficulty"))
                                ?: Difficulty.TAM,
                            repeatWanted = o.optBoolean("repeatWanted"),
                            tags = tags
                        )
                    )
                }
            }

            UserState(
                ageIndex = age,
                favorites = favorites,
                logs = logs,
                checklist = checklist,
                feedback = feedback,
                customActivities = CustomActivities.decode(
                    json.optString("customActivities").takeIf { it.isNotBlank() }
                ),
                lastRotationDay = if (json.has("lastRotationDay")) json.optInt("lastRotationDay") else null,
                localCovers = json.optJSONObject("localCovers")?.let { obj ->
                    buildMap {
                        obj.keys().forEach { key ->
                            val value = obj.optString(key)
                            if (value.isNotBlank()) put(key, value)
                        }
                    }
                } ?: emptyMap(),
                externalCatalogRaw = json.optString("externalCatalogRaw").takeIf { it.isNotBlank() },
                externalSourceLabel = json.optString("externalSourceLabel").takeIf { it.isNotBlank() },
                externalSourceUrl = json.optString("externalSourceUrl").takeIf { it.isNotBlank() },
                externalSyncedAt = if (json.has("externalSyncedAt")) json.optLong("externalSyncedAt") else null,
                autoSyncAt = if (json.has("autoSyncAt")) json.optLong("autoSyncAt") else null,
                remoteRev = if (json.has("remoteRev")) json.optInt("remoteRev") else null,
                // Eski sürümden gelen kayıtlarda anahtar yoktur; kullanıcıyı tanıtımla
                // tekrar karşılamamak için varsayılan "tamamlandı" kabul edilir.
                onboardingDone = if (json.has("onboardingDone")) json.optBoolean("onboardingDone") else true,
                remindersEnabled = json.optBoolean("remindersEnabled", false),
                reminderHour = json.optInt("reminderHour", 19).coerceIn(0, 23)
            )
        }.getOrDefault(UserState())
    }

    override fun save(state: UserState) {
        val json = JSONObject().apply {
            put("ageIndex", state.ageIndex)
            put("favorites", JSONArray(state.favorites.toList()))
            put("checklist", JSONArray(state.checklist.toList()))
            state.lastRotationDay?.let { put("lastRotationDay", it) }
            if (state.localCovers.isNotEmpty()) {
                val covers = JSONObject()
                state.localCovers.forEach { (activityId, fileName) -> covers.put(activityId, fileName) }
                put("localCovers", covers)
            }
            state.externalCatalogRaw?.let { put("externalCatalogRaw", it) }
            state.externalSourceLabel?.let { put("externalSourceLabel", it) }
            state.externalSourceUrl?.let { put("externalSourceUrl", it) }
            state.externalSyncedAt?.let { put("externalSyncedAt", it) }
            state.autoSyncAt?.let { put("autoSyncAt", it) }
            state.remoteRev?.let { put("remoteRev", it) }
            put("onboardingDone", state.onboardingDone)
            put("remindersEnabled", state.remindersEnabled)
            put("reminderHour", state.reminderHour)

            val logs = JSONArray()
            state.logs.forEach { e ->
                logs.put(
                    JSONObject().apply {
                        put("day", e.day)
                        put("activityId", e.activityId)
                        put("domain", e.domain.name)
                        put("value", e.value)
                        put("moodAfter", e.moodAfter)
                        put("minutes", e.minutes)
                        put("eyeContact", e.eyeContact)
                        put("processPraise", e.processPraise)
                        put("laughed", e.laughed)
                        put("wasHircin", e.wasHircin)
                    }
                )
            }
            put("logs", logs)

            if (state.feedback.isNotEmpty()) {
                val feedback = JSONArray()
                state.feedback.forEach { f ->
                    feedback.put(
                        JSONObject().apply {
                            put("activityId", f.activityId)
                            put("day", f.day)
                            put("createdAt", f.createdAt)
                            put("mood", f.mood.key)
                            put("difficulty", f.difficulty.key)
                            put("repeatWanted", f.repeatWanted)
                            put("tags", JSONArray(f.tags.map { it.key }))
                        }
                    )
                }
                put("feedback", feedback)
            }
            if (state.customActivities.isNotEmpty()) {
                put("customActivities", CustomActivities.encode(state.customActivities))
            }
        }
        prefs.edit().putString(KEY_DATA, json.toString()).apply()
    }

    private fun JSONArray?.toStringSet(): Set<String> {
        if (this == null) return emptySet()
        return buildSet {
            for (i in 0 until length()) add(optString(i))
        }
    }

    private companion object {
        const val KEY_DATA = "user_state_v1"
    }
}
