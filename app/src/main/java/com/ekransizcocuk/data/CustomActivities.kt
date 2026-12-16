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
 * Ebeveynin kendi eklediği etkinliklerin doğrulaması ve cihaz içi saklanması.
 *
 * Formdan gelen serbest metinler güvenli biçimde temizlenir; etkinlik kimliği
 * her zaman `custom-` ile başlar. Kodlama biçimi [UserBackup] ile aynıdır, böylece
 * yedekten geri yükleme de aynı yolu kullanır.
 */
object CustomActivities {

    const val ID_PREFIX = "custom-"

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val pretty = Json { prettyPrint = true; prettyPrintIndent = "  " }

    /** Yeni bir kullanıcı etkinliği kimliği üretir; çakışırsa sonek ekler. */
    fun newId(existingIds: Set<String>, now: Long = System.currentTimeMillis()): String {
        var id = ID_PREFIX + now
        var suffix = 1
        while (id in existingIds) {
            id = ID_PREFIX + now + "-" + suffix
            suffix++
        }
        return id
    }

    /** Kullanıcının girdiği sınırlı metni temizler. */
    fun clean(text: String, maxLength: Int): String =
        text.replace("\r\n", "\n")
            .replace("\r", "\n")
            .map { ch -> if (ch == '\n' || ch == '\t' || ch.code >= 32) ch else ' ' }
            .joinToString("")
            .trim()
            .take(maxLength)

    /**
     * Form alanlarından doğrulanmış bir [Activity] üretir.
     *
     * Zorunlu alanlar: başlık, en az bir yaş grubu ve en az bir adım.
     * Diğer alanlar boş bırakılırsa çocuk gelişimine uygun sade varsayılanlar atanır.
     * Geçersiz girdide `null` döner.
     */
    fun build(
        id: String,
        title: String,
        ages: Set<Int>,
        domain: Domain,
        materials: Set<Material>,
        stepsText: String,
        gainsText: String,
        value: String,
        tip: String
    ): Activity? {
        val cleanTitle = clean(title, 80)
        if (cleanTitle.isEmpty()) return null

        val safeAges = ages.filter { it in AgeGroup.entries.indices }.distinct().sorted()
        if (safeAges.isEmpty()) return null

        val steps = stepsText.split("\n")
            .map { clean(it, 160) }
            .filter { it.isNotEmpty() }
            .take(10)
        if (steps.isEmpty()) return null

        val gains = gainsText.split(",", ";", "\n")
            .map { clean(it, 80) }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(6)
            .ifEmpty { listOf("El becerisi ve yaratıcılık") }

        val cleanValue = clean(value, 40).ifEmpty { "Merak" }
        val cleanTip = clean(tip, 400).ifEmpty {
            "Çocuğunuzun ilgisini izleyin; kısa tutun ve süreç boyunca onu övün."
        }

        // 1 yaş altı seçiliyse küçük parçalı malzemeleri güvenlik için dışarıda bırak.
        val babySelected = 0 in safeAges
        val safeMaterials = materials.filter { !(babySelected && it.smallPart) }

        return Activity(
            id = if (id.startsWith(ID_PREFIX)) id else ID_PREFIX + id,
            title = cleanTitle,
            ages = safeAges,
            domain = domain,
            materials = safeMaterials,
            prepMinutes = 0,
            gains = gains,
            value = cleanValue,
            steps = steps,
            tip = cleanTip,
            origin = ActivityOrigin.CUSTOM
        )
    }

    // ------------------------------------------------------------------ kodlama

    /** Etkinlik listesini JSON dizisine çevirir (SharedPreferences ve yedek için). */
    fun encode(activities: List<Activity>): String =
        pretty.encodeToString(JsonArray.serializer(), toJsonArray(activities))

    /** JSON dizisinden etkinlikleri okur; bozuk kayıtlar sessizce atlanır. */
    fun decode(raw: String?): List<Activity> {
        if (raw.isNullOrBlank()) return emptyList()
        val array = runCatching { json.parseToJsonElement(raw) as? JsonArray }.getOrNull()
            ?: return emptyList()
        return fromJsonArray(array)
    }

    fun toJsonArray(activities: List<Activity>): JsonArray = buildJsonArray {
        activities.forEach { activity ->
            add(
                buildJsonObject {
                    put("id", activity.id)
                    put("title", activity.title)
                    put("ages", buildJsonArray { activity.ages.forEach { add(JsonPrimitive(it)) } })
                    put("domain", activity.domain.name)
                    put(
                        "materials",
                        buildJsonArray { activity.materials.forEach { add(JsonPrimitive(it.name)) } }
                    )
                    put("prepMinutes", activity.prepMinutes)
                    put("gains", buildJsonArray { activity.gains.forEach { add(JsonPrimitive(it)) } })
                    put("value", activity.value)
                    put("steps", buildJsonArray { activity.steps.forEach { add(JsonPrimitive(it)) } })
                    put("tip", activity.tip)
                }
            )
        }
    }

    fun fromJsonArray(array: JsonArray): List<Activity> {
        val result = mutableListOf<Activity>()
        for (element in array) {
            val obj = element as? JsonObject ?: continue
            val id = (obj["id"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
            val title = (obj["title"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
            if (id.isEmpty() || title.isEmpty()) continue
            val ages = (obj["ages"] as? JsonArray)
                ?.mapNotNull { (it as? JsonPrimitive)?.intOrNull }
                ?.filter { it in AgeGroup.entries.indices }
                ?.distinct()
                ?.sorted()
                .orEmpty()
            if (ages.isEmpty()) continue
            val steps = (obj["steps"] as? JsonArray)
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty()
            if (steps.isEmpty()) continue
            val gains = (obj["gains"] as? JsonArray)
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty()
                .ifEmpty { listOf("El becerisi ve yaratıcılık") }
            val domain = Domain.entries.firstOrNull {
                it.name == (obj["domain"] as? JsonPrimitive)?.contentOrNull
            } ?: Domain.MOTOR
            val materials = (obj["materials"] as? JsonArray)
                ?.mapNotNull { el ->
                    val name = (el as? JsonPrimitive)?.contentOrNull
                    Material.entries.firstOrNull { it.name == name }
                }
                ?.distinct()
                .orEmpty()
            result += Activity(
                id = id,
                title = title,
                ages = ages,
                domain = domain,
                materials = materials,
                prepMinutes = ((obj["prepMinutes"] as? JsonPrimitive)?.intOrNull ?: 0)
                    .coerceIn(0, 120),
                gains = gains,
                value = (obj["value"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                    .ifEmpty { "Merak" },
                steps = steps.take(10),
                tip = (obj["tip"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                    .ifEmpty { "Çocuğunuzun ilgisini izleyin; kısa tutun ve süreç boyunca onu övün." },
                origin = ActivityOrigin.CUSTOM
            )
        }
        return result
    }

    /** Yedek dosyasındaki tekil etkinlik nesnesi. */
    fun toJsonElement(activity: Activity): JsonElement =
        toJsonArray(listOf(activity)).first()
}
