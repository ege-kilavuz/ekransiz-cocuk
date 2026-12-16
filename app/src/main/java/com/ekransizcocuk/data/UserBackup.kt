package com.ekransizcocuk.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

/**
 * Cihazdaki tüm kullanıcı verisini tek bir JSON dosyasına yazar ve geri okur.
 *
 * KVKK anonim mod: yedek dosyası yalnızca kullanıcının kendi cihazında oluşturulur;
 * uygulama dosyayı hiçbir yere yüklemez. Kullanıcı isterse kendi bulut diskine kopyalar.
 *
 * Yedeğe dahil olanlar: yaş grubu, favoriler, etkinlik günlüğü, güvenli keşif listesi,
 * oyuncak rotasyonu, dış katalog tanımı ve görünüm ayarları.
 *
 * Yedeğe dahil olmayanlar: cihazdan eklenen kapak fotoğrafları (dosyalar uygulama
 * deposunda kalır) ve bildirim izinleri (Android tarafından yönetilir).
 */
object UserBackup {

    const val SCHEMA_VERSION = 1

    /** Yedek dosyası için üst sınır; dış katalog ham metni de yedeğe girdiği için geniş tutuldu. */
    const val MAX_CHARS = 4_000_000

    private const val MAX_LOGS = 50_000
    private const val MAX_ITEMS = 5_000
    private const val MAX_TEXT = 300

    private val pretty = Json { isLenient = true; ignoreUnknownKeys = true; prettyPrint = true }
    private val compact = Json { isLenient = true; ignoreUnknownKeys = true }

    /** Başarılı bir geri yükleme adayı ya da kullanıcıya gösterilecek hata. */
    data class Restore(
        val state: UserState? = null,
        val error: String? = null,
        val exportedAt: Long? = null,
        val logCount: Int = 0,
        val favoriteCount: Int = 0
    ) {
        val ok: Boolean get() = state != null
    }

    /** [UserState]'i sürümlü, okunabilir bir JSON metnine çevirir. */
    fun encode(state: UserState, exportedAt: Long = System.currentTimeMillis()): String {
        val logs = buildJsonArray {
            state.logs.forEach { entry ->
                add(
                    buildJsonObject {
                        put("day", entry.day)
                        put("activityId", entry.activityId)
                        put("domain", entry.domain.name)
                        put("value", entry.value)
                        put("moodAfter", entry.moodAfter)
                        put("minutes", entry.minutes)
                        put("eyeContact", entry.eyeContact)
                        put("processPraise", entry.processPraise)
                        put("laughed", entry.laughed)
                        put("wasHircin", entry.wasHircin)
                    }
                )
            }
        }

        val root = buildJsonObject {
            put("app", "ekransiz-cocuk")
            put("schema", SCHEMA_VERSION)
            put("exportedAt", exportedAt)
            put(
                "state",
                buildJsonObject {
                    put("ageIndex", state.ageIndex)
                    put("favorites", buildJsonArray { state.favorites.forEach { add(JsonPrimitive(it)) } })
                    put("checklist", buildJsonArray { state.checklist.forEach { add(JsonPrimitive(it)) } })
                    put("logs", logs)
                    put(
                        "customActivities",
                        CustomActivities.toJsonArray(state.customActivities)
                    )
                    put(
                        "feedback",
                        buildJsonArray {
                            state.feedback.forEach { f ->
                                add(
                                    buildJsonObject {
                                        put("activityId", f.activityId)
                                        put("day", f.day)
                                        put("createdAt", f.createdAt)
                                        put("mood", f.mood.key)
                                        put("difficulty", f.difficulty.key)
                                        put("repeatWanted", f.repeatWanted)
                                        put("tags", buildJsonArray { f.tags.forEach { add(JsonPrimitive(it.key)) } })
                                    }
                                )
                            }
                        }
                    )
                    state.lastRotationDay?.let { put("lastRotationDay", it) }
                    state.externalCatalogRaw?.let { put("externalCatalogRaw", it) }
                    state.externalSourceLabel?.let { put("externalSourceLabel", it) }
                    state.externalSourceUrl?.let { put("externalSourceUrl", it) }
                    state.externalSyncedAt?.let { put("externalSyncedAt", it) }
                    state.autoSyncAt?.let { put("autoSyncAt", it) }
                    state.remoteRev?.let { put("remoteRev", it) }
                    put("onboardingDone", state.onboardingDone)
                    put("remindersEnabled", state.remindersEnabled)
                    put("reminderHour", state.reminderHour)
                }
            )
        }

        return pretty.encodeToString(JsonObject.serializer(), root)
    }

    /** JSON metnini doğrular ve [UserState]'e çevirir. Hatalar kullanıcı dilinde döner. */
    fun decode(text: String): Restore {
        val trimmed = text.trim().removePrefix("\uFEFF")
        if (trimmed.isEmpty()) {
            return Restore(error = "Yedek dosyası boş.")
        }
        if (trimmed.length > MAX_CHARS) {
            return Restore(error = "Yedek dosyası çok büyük (en fazla 4 MB).")
        }

        val root = runCatching { compact.parseToJsonElement(trimmed) as? JsonObject }
            .getOrElse { error ->
                return Restore(error = "Yedek dosyası okunamadı: ${error.message ?: "geçersiz JSON"}")
            } ?: return Restore(error = "Yedek dosyası bir JSON nesnesi değil.")

        val schema = root.int("schema") ?: SCHEMA_VERSION
        if (schema > SCHEMA_VERSION) {
            return Restore(
                error = "Bu yedek daha yeni bir uygulama sürümüyle oluşturulmuş. " +
                    "Lütfen uygulamayı güncelleyin."
            )
        }

        val stateJson = (root["state"] as? JsonObject) ?: root
        if (stateJson["ageIndex"] == null && stateJson["logs"] == null &&
            stateJson["favorites"] == null && stateJson["checklist"] == null
        ) {
            return Restore(error = "Dosyada EkransızÇocuk verisi bulunamadı.")
        }

        val age = (stateJson.int("ageIndex") ?: 1)
            .coerceIn(0, AgeGroup.entries.lastIndex)

        val favorites = stateJson.strings("favorites")
            .map { it.safeText() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(MAX_ITEMS)
            .toSet()

        val checklist = stateJson.strings("checklist")
            .map { it.safeText() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(MAX_ITEMS)
            .toSet()

        val logs = buildList {
            val array = stateJson["logs"] as? JsonArray ?: return@buildList
            for (element in array) {
                val obj = element as? JsonObject ?: continue
                val activityId = obj.string("activityId")?.safeText().orEmpty()
                if (activityId.isEmpty()) continue
                add(
                    LogEntry(
                        day = obj.int("day") ?: 0,
                        activityId = activityId,
                        domain = Domain.entries.firstOrNull { it.name == obj.string("domain") }
                            ?: Domain.MOTOR,
                        value = obj.string("value")?.safeText().orEmpty(),
                        moodAfter = obj.string("moodAfter")?.safeText().orEmpty(),
                        minutes = (obj.int("minutes") ?: 30).coerceIn(0, 1_440),
                        eyeContact = obj.bool("eyeContact"),
                        processPraise = obj.bool("processPraise"),
                        laughed = obj.bool("laughed"),
                        wasHircin = obj.bool("wasHircin")
                    )
                )
                if (size >= MAX_LOGS) break
            }
        }

        val restored = UserState(
            ageIndex = age,
            favorites = favorites,
            logs = logs,
            checklist = checklist,
            feedback = buildList {
                val array = stateJson["feedback"] as? JsonArray ?: return@buildList
                for (element in array) {
                    val obj = element as? JsonObject ?: continue
                    val activityId = obj.string("activityId")?.safeText().orEmpty()
                    if (activityId.isEmpty()) continue
                    val tags = obj.strings("tags")
                        .mapNotNull { FeedbackTag.fromKey(it) }
                        .toSet()
                    add(
                        ActivityFeedback(
                            activityId = activityId,
                            day = obj.int("day") ?: 0,
                            createdAt = obj.long("createdAt") ?: 0L,
                            mood = AfterMood.fromKey(obj.string("mood")) ?: AfterMood.IYI,
                            difficulty = Difficulty.fromKey(obj.string("difficulty")) ?: Difficulty.TAM,
                            repeatWanted = obj.bool("repeatWanted"),
                            tags = tags
                        )
                    )
                    if (size >= MAX_LOGS) break
                }
            },
            customActivities = (stateJson["customActivities"] as? JsonArray)
                ?.let { CustomActivities.fromJsonArray(it) }
                ?.take(MAX_ITEMS)
                .orEmpty(),
            lastRotationDay = stateJson.int("lastRotationDay"),
            externalCatalogRaw = stateJson.string("externalCatalogRaw")
                ?.takeIf { it.isNotBlank() }
                ?.takeIf { it.length <= CatalogImport.MAX_CHARS },
            externalSourceLabel = stateJson.string("externalSourceLabel")
                ?.safeText()
                ?.takeIf { it.isNotEmpty() },
            externalSourceUrl = stateJson.string("externalSourceUrl")
                ?.safeText()
                ?.takeIf { it.isNotEmpty() },
            externalSyncedAt = stateJson.long("externalSyncedAt"),
            autoSyncAt = stateJson.long("autoSyncAt"),
            remoteRev = stateJson.int("remoteRev"),
            // Eski yedeklerde alan yoktur; var olan kullanıcı kabul edilir.
            onboardingDone = stateJson.bool("onboardingDone", default = true),
            remindersEnabled = stateJson.bool("remindersEnabled", default = false),
            reminderHour = (stateJson.int("reminderHour") ?: 19).coerceIn(0, 23),
            // Kapak fotoğrafları cihaza özgüdür; geri yüklemede mevcut dosyalar korunur.
            localCovers = emptyMap()
        )

        return Restore(
            state = restored,
            exportedAt = root.long("exportedAt"),
            logCount = logs.size,
            favoriteCount = favorites.size
        )
    }

    // ------------------------------------------------------------------ yardımcı

    private fun JsonObject.find(key: String): JsonElement? = this[key]

    private fun JsonObject.string(key: String): String? =
        (find(key) as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.int(key: String): Int? =
        (find(key) as? JsonPrimitive)?.intOrNull

    private fun JsonObject.long(key: String): Long? =
        (find(key) as? JsonPrimitive)?.contentOrNull?.toLongOrNull()

    private fun JsonObject.bool(key: String, default: Boolean = false): Boolean {
        val raw = (find(key) as? JsonPrimitive)?.contentOrNull?.lowercase() ?: return default
        return raw == "true" || raw == "1"
    }

    private fun JsonObject.strings(key: String): List<String> {
        val element = find(key) ?: return emptyList()
        return when (element) {
            is JsonArray -> element.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
            is JsonPrimitive -> listOfNotNull(element.contentOrNull)
            else -> emptyList()
        }
    }

    private fun String.safeText(): String = trim().take(MAX_TEXT)
}
