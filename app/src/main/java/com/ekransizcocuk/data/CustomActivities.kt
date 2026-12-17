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

    /** Paylaşım kodunun başındaki imza; kodun etkinlik kodu olduğunu anlamayı sağlar. */
    const val SHARE_PREFIX = "EC-ETKINLIK1:"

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

    // ------------------------------------------------------------------ paylaşım kodu

    private const val B64_ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

    /** URL-güvenli, dolgusuz base64 kodlama (Android sürümünden bağımsız, saf Kotlin). */
    private fun base64UrlEncode(bytes: ByteArray): String {
        val out = StringBuilder((bytes.size * 4 + 2) / 3)
        var i = 0
        while (i < bytes.size) {
            val b0 = bytes[i].toInt() and 0xFF
            val b1 = if (i + 1 < bytes.size) bytes[i + 1].toInt() and 0xFF else 0
            val b2 = if (i + 2 < bytes.size) bytes[i + 2].toInt() and 0xFF else 0
            out.append(B64_ALPHABET[b0 shr 2])
            out.append(B64_ALPHABET[((b0 and 0x03) shl 4) or (b1 shr 4)])
            if (i + 1 < bytes.size) out.append(B64_ALPHABET[((b1 and 0x0F) shl 2) or (b2 shr 6)])
            if (i + 2 < bytes.size) out.append(B64_ALPHABET[b2 and 0x3F])
            i += 3
        }
        return out.toString()
    }

    /** base64url çözme; geçersiz karakter veya uzunlukta `null`. */
    private fun base64UrlDecode(text: String): ByteArray? {
        val clean = text.trim().trimEnd('=')
        if (clean.isEmpty()) return ByteArray(0)
        val out = java.io.ByteArrayOutputStream(clean.length * 3 / 4 + 2)
        var buffer = 0
        var bits = 0
        for (ch in clean) {
            val value = B64_ALPHABET.indexOf(ch)
            if (value < 0) return null
            buffer = (buffer shl 6) or value
            bits += 6
            if (bits >= 8) {
                bits -= 8
                out.write((buffer shr bits) and 0xFF)
            }
        }
        return out.toByteArray()
    }

    /**
     * Etkinliği başka bir veliyle paylaşmak için kısa metin kodu üretir.
     *
     * Biçim: `EC-ETKINLIK1:<base64url>` — JSON'un UTF-8 baytlarının URL-güvenli,
     * dolgusuz base64 hâli. Mesaj uygulamalarında bozulmadan taşınır.
     */
    fun encodeShareCode(activity: Activity): String {
        val raw = json.encodeToString(JsonElement.serializer(), toJsonElement(activity))
        return SHARE_PREFIX + base64UrlEncode(raw.toByteArray(Charsets.UTF_8))
    }

    /**
     * Paylaşım kodunu veya ham JSON'u etkinliğe çevirir.
     *
     * Kabul edilenler:
     *  - `EC-ETKINLIK1:...` kodu (araya giren boşluk/satır sonları yok sayılır)
     *  - Ham JSON nesnesi (`{"id":...}`) veya tek elemanlı JSON dizisi
     *  - Başka bir uygulamada bozulmuş kodlarda yaygın olan baştaki `EC-ETKINLIK`
     *    öneki olmadan salt base64url metni
     *
     * Geçersiz veya eksik içerikte `null` döner.
     */
    fun decodeShareCode(text: String?): Activity? {
        val trimmed = text?.trim().orEmpty()
        if (trimmed.isEmpty()) return null

        // 1) Ham JSON
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            val element = runCatching { json.parseToJsonElement(trimmed) }.getOrNull() ?: return null
            val array = when (element) {
                is JsonArray -> element
                is JsonObject -> JsonArray(listOf(element))
                else -> return null
            }
            return fromJsonArray(array).firstOrNull()
        }

        // 2) Kod veya çıplak base64
        var body = trimmed
        val upper = body.uppercase()
        val prefixIndex = upper.indexOf("EC-ETKINLIK")
        if (prefixIndex >= 0) {
            val colon = body.indexOf(':', prefixIndex)
            if (colon < 0) return null
            body = body.substring(colon + 1)
        }
        body = body.filterNot { it.isWhitespace() }
        if (body.isEmpty()) return null
        val bytes = base64UrlDecode(body) ?: return null
        val raw = String(bytes, Charsets.UTF_8)
        return if (raw.startsWith("{") || raw.startsWith("[")) decodeShareCode(raw) else null
    }

    /** İki etkinliğin aynı içerikte olup olmadığını söyler (başlık + adımlar). */
    fun isSameContent(a: Activity, b: Activity): Boolean =
        a.title.trim().equals(b.title.trim(), ignoreCase = true) &&
            a.steps.map { it.trim() } == b.steps.map { it.trim() }
}
