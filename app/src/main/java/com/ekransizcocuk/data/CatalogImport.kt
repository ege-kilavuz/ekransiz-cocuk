package com.ekransizcocuk.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.util.Locale

/** İçe aktarma sırasında bulunan tek bir sorun. */
data class ImportIssue(
    val location: String,
    val message: String,
    val fatal: Boolean = false
)

/** Bir içe aktarma denemesinin sonucu. */
data class ImportResult(
    val activities: List<Activity>,
    val hiddenIds: Set<String>,
    val issues: List<ImportIssue>,
    val version: Int = SCHEMA_VERSION,
    val format: String = "json",
    /** Dosyadaki "rev" alanı (varsa). Aynı rev tekrar uygulanmaz. */
    val rev: Int? = null,
    /** Etkinlik kimliği → görsel adresi (yerleşikler dahil). */
    val images: Map<String, String> = emptyMap(),
    /** Etkinlik kimliği → 4 panelli adım görseli adresi. */
    val stepImages: Map<String, String> = emptyMap()
) {
    val ok: Boolean get() = activities.isNotEmpty() && issues.none { it.fatal }

    val summary: String
        get() = buildString {
            append("${activities.size} etkinlik okundu")
            if (hiddenIds.isNotEmpty()) append(" · ${hiddenIds.size} gizli kayıt")
            val fatal = issues.count { it.fatal }
            val warning = issues.size - fatal
            if (fatal > 0) append(" · $fatal hata")
            if (warning > 0) append(" · $warning uyarı")
        }

    companion object {
        const val SCHEMA_VERSION = 1
    }
}

/**
 * Dış etkinlik kataloğunu okur/yazar.
 *
 * Desteklenen biçimler:
 *  - JSON: `{"version":1,"activities":[ ... ],"hiddenIds":["a5"]}` veya düz dizi
 *  - CSV: başlık satırlı, listeler `|` ile ayrılır
 *
 * Alan adları İngilizce veya Türkçe olabilir (id, title/başlık, ages/yaş ...).
 */
object CatalogImport {

    const val MAX_CHARS = 2_000_000

    private val json = Json { isLenient = true; ignoreUnknownKeys = true }

    fun decode(text: String): ImportResult {
        val trimmed = text.trim().removePrefix("\uFEFF")
        if (trimmed.isEmpty()) {
            return ImportResult(
                emptyList(), emptySet(),
                listOf(ImportIssue("dosya", "İçerik boş.", fatal = true))
            )
        }
        if (trimmed.length > MAX_CHARS) {
            return ImportResult(
                emptyList(), emptySet(),
                listOf(ImportIssue("dosya", "İçerik çok büyük (en fazla 2 MB).", fatal = true))
            )
        }
        return if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            runCatching { decodeJson(trimmed) }.getOrElse { error ->
                ImportResult(
                    emptyList(), emptySet(),
                    listOf(ImportIssue("json", "JSON okunamadı: ${error.message}", fatal = true))
                )
            }
        } else {
            decodeCsv(trimmed)
        }
    }

    // ------------------------------------------------------------------ JSON

    private fun decodeJson(text: String): ImportResult {
        val root = json.parseToJsonElement(text)
        val issues = mutableListOf<ImportIssue>()

        val array: JsonArray
        var version = ImportResult.SCHEMA_VERSION
        var hidden = emptySet<String>()
        var rev: Int? = null
        val images = LinkedHashMap<String, String>()
        val stepImages = LinkedHashMap<String, String>()

        when (root) {
            is JsonArray -> array = root
            is JsonObject -> {
                version = root.intOrNull("version") ?: root.intOrNull("surum") ?: ImportResult.SCHEMA_VERSION
                rev = root.intOrNull("rev") ?: root.intOrNull("revision")
                array = (root.find("activities") ?: root.find("etkinlikler") ?: root.find("items")) as? JsonArray
                    ?: return ImportResult(
                        emptyList(), emptySet(),
                        listOf(
                            ImportIssue(
                                "json",
                                "“activities” dizisi bulunamadı. Beklenen: {\"activities\":[ ... ]}",
                                fatal = true
                            )
                        ), rev = rev
                    )
                hidden = (root.find("hiddenIds") ?: root.find("gizli")).readStrings().map { it.trim() }.toSet()

                // images / stepImages: { "a1": "https://.../a1.png" }
                (root.find("stepImages") as? JsonObject)?.forEach { (id, value) ->
                    val url = (value as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                    if (id.isNotBlank() && url.startsWith("https://", ignoreCase = true)) {
                        stepImages[id] = url.take(500)
                    }
                }
                (root.find("images") as? JsonObject)?.forEach { (id, value) ->
                    val url = (value as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                    when {
                        id.isBlank() -> Unit
                        url.startsWith("https://", ignoreCase = true) ->
                            images[id] = url.take(500)
                        url.isBlank() -> Unit
                        else -> issues += ImportIssue(
                            "images/$id",
                            "Görsel adresi https olmalı, atlandı."
                        )
                    }
                }
            }
            else -> return ImportResult(
                emptyList(), emptySet(),
                listOf(ImportIssue("json", "Kök nesne dizi veya nesne olmalı.", fatal = true))
            )
        }

        if (array.isEmpty()) {
            return ImportResult(
                emptyList(), hidden,
                listOf(ImportIssue("json", "“activities” dizisi boş.", fatal = true)), version,
                rev = rev
            )
        }

        val seen = mutableSetOf<String>()
        val parsed = mutableListOf<Activity>()
        array.forEachIndexed { index, element ->
            val obj = element as? JsonObject
            if (obj == null) {
                issues += ImportIssue("#${index + 1}", "Kayıt bir JSON nesnesi değil, atlandı.", fatal = false)
                return@forEachIndexed
            }
            val (activity, itemIssues) = parseActivity(obj, index)
            issues += itemIssues
            if (activity == null) return@forEachIndexed
            if (!seen.add(activity.id)) {
                issues += ImportIssue("#${index + 1}", "“${activity.id}” kimliği tekrar ediyor, atlandı.")
                return@forEachIndexed
            }
            parsed += activity
        }

        return ImportResult(
            parsed, hidden, issues, version, rev = rev,
            images = images, stepImages = stepImages
        )
    }

    private fun parseActivity(obj: JsonObject, index: Int): Pair<Activity?, List<ImportIssue>> {
        val issues = mutableListOf<ImportIssue>()
        val where = "#${index + 1}"

        fun field(vararg keys: String): JsonElement? = keys.firstNotNullOfOrNull { obj[it] }

        val title = field("title", "baslik", "başlık", "name", "ad")?.stringValue()?.trim().orEmpty()
        if (title.isBlank()) {
            issues += ImportIssue(where, "“title” (başlık) zorunlu.", fatal = true)
            return null to issues
        }

        val rawId = field("id", "kimlik")?.stringValue()?.trim().orEmpty()
        val id = if (rawId.isBlank()) {
            "ext-${slug(title).take(32)}-$index"
        } else {
            if (rawId.length > 60 || rawId.any { it.isWhitespace() }) {
                issues += ImportIssue(where, "Kimlik boşluk içeremez, kısaltıldı: ${rawId.take(24)}…")
            }
            rawId.replace(Regex("[^A-Za-z0-9_.:-]"), "-").take(60)
        }

        val domainRaw = field("domain", "gelisim", "gelişim", "alan")?.stringValue()
        val domain = resolveDomain(domainRaw)
        if (domain == null) {
            issues += ImportIssue(
                where,
                "Gelişim alanı tanınmadı (${domainRaw ?: "boş"}). motor / dil / bil kullanın.",
                fatal = true
            )
            return null to issues
        }

        val ages = parseAges(field("ages", "yas", "yaş", "yasGruplari"))
        if (ages.isEmpty()) {
            issues += ImportIssue(where, "Yaş grubu yok. Örnek: [1,2] veya \"13-24 Ay\".", fatal = true)
            return null to issues
        }

        val steps = field("steps", "adimlar", "adımlar")?.readStrings()
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
        if (steps.isEmpty()) {
            issues += ImportIssue(where, "En az bir adım (steps) gerekli.", fatal = true)
            return null to issues
        }

        val moods = mutableListOf<Mood>()
        field("moods", "ruhHali", "ruh_hali", "mood")?.readStrings()?.forEach { value ->
            val mood = resolveMood(value)
            if (mood != null) moods += mood
            else issues += ImportIssue(where, "Ruh hali tanınmadı: “$value”, atlandı.")
        }

        val materials = mutableListOf<Material>()
        field("materials", "malzeme", "malzemeler")?.readStrings()?.forEach { value ->
            val material = resolveMaterial(value)
            if (material != null) materials += material
            else issues += ImportIssue(where, "Malzeme tanınmadı: “$value”, atlandı.")
        }

        val context = resolveContext(field("context", "durum", "baglam", "bağlam")?.stringValue())

        val gains = field("gains", "kazanimlar", "kazanımlar")?.readStrings()
            ?.filter { it.isNotBlank() }
            ?.take(6)
            .orEmpty()

        val value = field("value", "kokDeger", "kökDeğer", "deger")?.stringValue()?.trim().orEmpty()

        val prep = field("prepMinutes", "hazirlik", "hazırlık", "prep")?.let { element ->
            when (element) {
                is JsonPrimitive -> element.contentOrNull?.filter { it.isDigit() }?.toIntOrNull()
                else -> null
            }
        }?.coerceIn(0, 90) ?: 0

        val tip = field("tip", "ipucu", "not")?.stringValue()?.trim().orEmpty()

        val visual = field("visual", "gorsel", "görsel", "scene")?.stringValue()?.trim()?.take(24)

        // Ruh haline özgü yorumlar: {"hircin": "...", "enerjik": "..."}
        val moodNotes = LinkedHashMap<Mood, String>()
        (field("moodNotes", "ruhHaliNotlari", "ruh_hali_notlari", "mood_notes") as? JsonObject)
            ?.forEach { (key, element) ->
                val mood = resolveMood(key)
                val note = (element as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                when {
                    mood == null -> issues += ImportIssue(where, "moodNotes anahtarı tanınmadı: “$key”")
                    note.isBlank() -> Unit
                    else -> moodNotes[mood] = note
                }
            }

        val evidence = field("evidence", "kaynak", "dayanak")?.stringValue()?.trim()?.take(120)

        // Uzak kapak görseli: yalnızca https (http'ye izin verilmez)
        var imageUrl: String? = null
        field("image", "imageUrl", "fotograf", "fotoğraf", "gorselUrl", "görselUrl")
            ?.stringValue()?.trim()?.takeIf { it.isNotEmpty() }?.let { raw ->
                when {
                    raw.startsWith("https://", ignoreCase = true) -> imageUrl = raw.take(500)
                    raw.startsWith("http://", ignoreCase = true) ->
                        issues += ImportIssue(where, "Görsel adresi https olmalı, atlandı: $raw")
                    else -> issues += ImportIssue(where, "Görsel adresi geçersiz, atlandı: $raw")
                }
            }

        val activity = Activity(
            id = id,
            title = title.take(120),
            ages = ages,
            moods = moods.distinct(),
            context = context,
            domain = domain,
            materials = materials.distinct(),
            prepMinutes = prep,
            gains = gains.ifEmpty { listOf("Keşif ve etkileşim") },
            value = value.ifBlank { "Merak" },
            steps = steps,
            tip = tip,
            visualKey = visual?.takeIf { it.isNotBlank() },
            moodNotes = moodNotes,
            evidence = evidence?.takeIf { it.isNotBlank() },
            imageUrl = imageUrl,
            origin = ActivityOrigin.EXTERNAL
        )
        return activity to issues
    }

    // ------------------------------------------------------------------- CSV

    private fun decodeCsv(text: String): ImportResult {
        val issues = mutableListOf<ImportIssue>()
        val rows = text.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .map { splitCsvLine(it) }

        if (rows.isEmpty()) {
            return ImportResult(
                emptyList(), emptySet(),
                listOf(ImportIssue("csv", "CSV boş.", fatal = true)), format = "csv"
            )
        }

        val header = rows.first().map { norm(it) }
        val hasHeader = header.any { it == "title" || it == "baslik" || it == "id" }
        val columns = if (hasHeader) header else DEFAULT_CSV_COLUMNS
        val dataRows = if (hasHeader) rows.drop(1) else rows

        val parsed = mutableListOf<Activity>()
        val seen = mutableSetOf<String>()

        dataRows.forEachIndexed { index, cells ->
            val where = "satır ${index + if (hasHeader) 2 else 1}"
            val row = columns.indices.associate { columns[it] to cells.getOrNull(it).orEmpty() }

            val title = row["title"].orEmpty().ifBlank { row["baslik"].orEmpty() }.trim()
            if (title.isBlank()) {
                issues += ImportIssue(where, "Başlık boş, satır atlandı.", fatal = false)
                return@forEachIndexed
            }
            val domain = resolveDomain(row["domain"].orEmpty().ifBlank { row["gelisim"].orEmpty() })
            if (domain == null) {
                issues += ImportIssue(where, "Gelişim alanı tanınmadı, satır atlandı.", fatal = false)
                return@forEachIndexed
            }
            val ages = parseAges(JsonPrimitive(row["ages"].orEmpty().ifBlank { row["yas"].orEmpty() }))
            if (ages.isEmpty()) {
                issues += ImportIssue(where, "Yaş grubu tanınmadı, satır atlandı.", fatal = false)
                return@forEachIndexed
            }
            val steps = splitList(row["steps"].orEmpty().ifBlank { row["adimlar"].orEmpty() })
            if (steps.isEmpty()) {
                issues += ImportIssue(where, "Adımlar boş, satır atlandı.", fatal = false)
                return@forEachIndexed
            }

            val rawId = row["id"].orEmpty().trim()
            val id = if (rawId.isBlank()) "ext-${slug(title).take(32)}-$index"
            else rawId.replace(Regex("[^A-Za-z0-9_.:-]"), "-").take(60)
            if (!seen.add(id)) {
                issues += ImportIssue(where, "“$id” kimliği tekrar ediyor, atlandı.", fatal = false)
                return@forEachIndexed
            }

            parsed += Activity(
                id = id,
                title = title.take(120),
                ages = ages,
                moods = splitList(row["moods"].orEmpty().ifBlank { row["ruhhali"].orEmpty() })
                    .mapNotNull { resolveMood(it) }
                    .distinct(),
                context = resolveContext(row["context"].orEmpty().ifBlank { row["durum"].orEmpty() }),
                domain = domain,
                materials = splitList(row["materials"].orEmpty().ifBlank { row["malzeme"].orEmpty() })
                    .mapNotNull { resolveMaterial(it) }
                    .distinct(),
                prepMinutes = row["prepminutes"].orEmpty().ifBlank { row["hazirlik"].orEmpty() }
                    .toIntOrNull()?.coerceIn(0, 90) ?: 0,
                gains = splitList(row["gains"].orEmpty().ifBlank { row["kazanimlar"].orEmpty() })
                    .ifEmpty { listOf("Keşif ve etkileşim") },
                value = row["value"].orEmpty().ifBlank { row["kokdeger"].orEmpty() }.ifBlank { "Merak" },
                steps = steps,
                tip = row["tip"].orEmpty().ifBlank { row["ipucu"].orEmpty() },
                visualKey = row["visual"].orEmpty().ifBlank { row["gorsel"].orEmpty() }.ifBlank { null },
                origin = ActivityOrigin.EXTERNAL
            )
        }

        if (parsed.isEmpty()) {
            issues += ImportIssue("csv", "Hiçbir satır okunamadı. Başlık satırını kontrol edin.", fatal = true)
        }
        return ImportResult(parsed, emptySet(), issues, format = "csv")
    }

    private fun splitCsvLine(line: String): List<String> {
        val out = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"'); i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    out += current.toString(); current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        out += current.toString()
        return out.map { it.trim() }
    }

    // -------------------------------------------------------------- şablon

    /** Düzenleyip kendi sunucunuza/GitHub Gist'e koyabileceğiniz örnek katalog. */
    fun template(activities: List<Activity> = emptyList(), hiddenIds: Set<String> = emptySet()): String {
        val source = activities.ifEmpty { SampleExternalActivities.list }
        val body = source.joinToString(",\n") { a ->
            """
            {
              "id": ${quote(a.id)},
              "title": ${quote(a.title)},
              "ages": [${a.ages.joinToString(", ")}],
              "moods": [${a.moods.joinToString(", ") { quote(moodKey(it)) }}],
              ${if (a.context != null) "\"context\": ${quote(contextKey(a.context))},\n              " else ""}"domain": ${quote(domainKey(a.domain))},
              "materials": [${a.materials.joinToString(", ") { quote(materialKey(it)) }}],
              "prepMinutes": ${a.prepMinutes},
              "gains": [${a.gains.joinToString(", ") { quote(it) }}],
              "value": ${quote(a.value)},
              "steps": [
                ${a.steps.joinToString(",\n                ") { quote(it) }}
              ],
              "tip": ${quote(a.tip)},
              "visual": ${quote(a.visualKey ?: visualKeyFor(a))}${moodNotesJson(a)}${evidenceJson(a)}${imageJson(a)}
            }
            """.trimIndent()
        }

        val hidden = if (hiddenIds.isEmpty()) "" else
            ",\n  \"hiddenIds\": [${hiddenIds.joinToString(", ") { quote(it) }}]"

        return """
        {
          "version": 1,
          "notes": "EkransızÇocuk dış katalog. Yaş: 0=6-12 Ay, 1=13-24 Ay, 2=2-3 Yaş, 3=4-5 Yaş, 4=6 Yaş. Gelişim: motor|dil|bil. Ruh hali: enerjik|hircin|sikilmis. Durum: mutfak|ev|yol|yorgun. moodNotes, seçili ruh haline göre yorumu verir.",
          "activities": [
        $body
          ]$hidden
        }
        """.trimIndent()
    }

    /** Herkese açık tek bir JSON kaynağı için örnek 4 etkinlik. */
    fun sampleJson(): String = template(SampleExternalActivities.list)

    // -------------------------------------------------------------- yardımcı

    private fun JsonElement.stringValue(): String? = when (this) {
        is JsonPrimitive -> contentOrNull
        is JsonArray -> joinToString("|") { it.stringValue().orEmpty() }
        else -> null
    }

    private fun JsonObject.intOrNull(key: String): Int? =
        entries.firstOrNull { it.key == key }?.value?.let { (it as? JsonPrimitive)?.contentOrNull?.toIntOrNull() }

    private fun JsonObject.find(key: String): JsonElement? =
        entries.firstOrNull { it.key == key }?.value

    private fun JsonElement?.readStrings(): List<String> = when (this) {
        null -> emptyList()
        is JsonArray -> flatMap { it.readStrings() }
        is JsonPrimitive -> splitList(contentOrNull.orEmpty())
        else -> emptyList()
    }

    private fun splitList(raw: String): List<String> =
        raw.split('|', '\n', ';')
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    private fun parseAges(element: JsonElement?): List<Int> {
        val raw = when (element) {
            null -> emptyList()
            is JsonArray -> element.map { it.stringValue().orEmpty() }
            is JsonPrimitive -> splitList(element.contentOrNull.orEmpty())
            else -> emptyList()
        }.ifEmpty {
            element?.stringValue()?.let { listOf(it) }.orEmpty()
        }

        return raw.mapNotNull { resolveAge(it) }.distinct().sorted()
    }

    private fun resolveAge(raw: String): Int? {
        val n = norm(raw)
        if (n.isEmpty()) return null
        AGE_KEYS[n]?.let { return it }

        val digits = Regex("\\d+").findAll(n).map { it.value.toInt() }.toList()
        if (digits.isEmpty()) return null

        val mentionsMonth = n.contains("ay")
        val mentionsYear = n.contains("yas")

        if (digits.size == 1) {
            val value = digits.first()
            return when {
                mentionsMonth -> when {
                    value <= 12 -> 0
                    value <= 24 -> 1
                    else -> 1
                }
                mentionsYear || value > 4 -> when {
                    value <= 1 -> 1
                    value <= 3 -> 2
                    value <= 5 -> 3
                    else -> 4
                }
                else -> value.coerceIn(0, 4)
            }
        }

        val first = digits.first()
        return when {
            mentionsMonth -> if (first <= 12) 0 else 1
            mentionsYear -> when {
                first <= 3 -> 2
                first <= 5 -> 3
                else -> 4
            }
            first <= 12 -> 0
            first <= 24 -> 1
            first <= 3 -> 2
            first <= 5 -> 3
            else -> 4
        }
    }

    private fun resolveDomain(raw: String?): Domain? {
        val n = norm(raw.orEmpty())
        if (n.isEmpty()) return null
        return Domain.entries.firstOrNull { norm(it.name) == n || norm(it.label) == n || norm(it.short) == n }
            ?: when {
                n.contains("motor") || n.contains("hareket") || n.contains("duyusal") -> Domain.MOTOR
                n.contains("dil") || n.contains("konusma") || n.contains("iletisim") -> Domain.DIL
                n.contains("bil") || n.contains("zihin") || n.contains("kognitif") ||
                    n.contains("problem") -> Domain.BIL
                else -> null
            }
    }

    private fun resolveMood(raw: String?): Mood? {
        val n = norm(raw.orEmpty())
        if (n.isEmpty()) return null
        MOOD_KEYS[n]?.let { return it }
        return when {
            n.contains("enerj") || n.contains("hareket") || n.contains("hiper") -> Mood.ENERJIK
            n.contains("hirc") || n.contains("ofke") || n.contains("sinir") ||
                n.contains("agla") -> Mood.HIRCIN
            n.contains("sikil") || n.contains("durgun") || n.contains("ilgisiz") -> Mood.SIKILMIS
            else -> null
        }
    }

    private fun resolveContext(raw: String?): Context? {
        val n = norm(raw.orEmpty())
        if (n.isEmpty()) return null
        CONTEXT_KEYS[n]?.let { return it }
        return when {
            n.contains("mutfak") || n.contains("yemek") -> Context.MUTFAK
            n.contains("ev") || n.contains("temizlik") -> Context.EV
            n.contains("yol") || n.contains("misafir") -> Context.YOL
            n.contains("yorgun") || n.contains("yatarak") -> Context.YORGUN
            else -> null
        }
    }

    private fun resolveMaterial(raw: String?): Material? {
        val n = norm(raw.orEmpty())
        if (n.isEmpty()) return null
        MATERIAL_KEYS[n]?.let { return it }
        return Material.entries.firstOrNull { norm(it.name) == n || norm(it.label) == n }
            ?: MATERIAL_ALIASES.firstOrNull { (alias, _) -> n.contains(alias) }?.second
    }

    private fun domainKey(domain: Domain): String = domain.name.lowercase(Locale.ROOT)
    private fun moodKey(mood: Mood): String = mood.name.lowercase(Locale.ROOT)
    private fun materialKey(material: Material): String = material.name.lowercase(Locale.ROOT)
    private fun contextKey(context: Context): String = context.name.lowercase(Locale.ROOT)

    private fun moodNotesJson(activity: Activity): String {
        if (activity.moodNotes.isEmpty()) return ""
        val entries = activity.moodNotes.entries.joinToString(",\n                ") { (mood, note) ->
            "${quote(moodKey(mood))}: ${quote(note)}"
        }
        return ",\n              \"moodNotes\": {\n                $entries\n              }"
    }

    private fun evidenceJson(activity: Activity): String =
        activity.evidence?.let { ",\n              \"evidence\": ${quote(it)}" }.orEmpty()

    private fun imageJson(activity: Activity): String =
        activity.imageUrl?.let { ",\n              \"image\": ${quote(it)}" }.orEmpty()

    private fun visualKeyFor(activity: Activity): String = when {
        Material.SU in activity.materials -> "water"
        Material.BLOK in activity.materials -> "blocks"
        Material.TOP in activity.materials -> "ball"
        Material.FENER in activity.materials -> "light"
        Material.AYNA in activity.materials -> "mirror"
        Material.KAGIT in activity.materials -> "paper"
        Material.KOPUK in activity.materials -> "bubbles"
        Material.BANT in activity.materials -> "tape"
        Material.MINDER in activity.materials -> "pillow"
        Material.KAVANOZ in activity.materials || Material.BAKLIYAT in activity.materials -> "jar"
        Material.MANDAL in activity.materials -> "peg"
        Material.IP in activity.materials -> "string"
        Material.TULBENT in activity.materials || Material.BATTANIYE in activity.materials -> "cloth"
        Material.DOGAL in activity.materials -> "nature"
        activity.domain == Domain.DIL -> "talk"
        activity.domain == Domain.BIL -> "puzzle"
        else -> "sprout"
    }

    private fun quote(value: String): String = buildString {
        append('"')
        value.forEach { c ->
            when (c) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\t' -> append("\\t")
                '\r' -> append("\\r")
                else -> append(c)
            }
        }
        append('"')
    }

    private fun slug(value: String): String = norm(value).takeIf { it.isNotEmpty() } ?: "etkinlik"

    private fun norm(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val lower = raw.lowercase(Locale.forLanguageTag("tr"))
        return buildString {
            lower.forEach { c ->
                val mapped = when (c) {
                    'ı', 'î', 'i' -> 'i'
                    'ş', 's' -> 's'
                    'ğ', 'g' -> 'g'
                    'ü', 'û', 'u' -> 'u'
                    'ö', 'o' -> 'o'
                    'ç', 'c' -> 'c'
                    'â', 'a' -> 'a'
                    else -> c
                }
                if (mapped.isLetterOrDigit()) append(mapped)
            }
        }
    }

    private val AGE_KEYS = mapOf(
        "612ay" to 0, "6ay12ay" to 0, "0" to 0, "bebek" to 0,
        "1324ay" to 1, "13ay24ay" to 1, "1" to 1, "emekleme" to 1,
        "23yas" to 2, "2yas" to 2, "3yas" to 2, "2" to 2, "kucukcocuk" to 2,
        "45yas" to 3, "4yas" to 3, "5yas" to 3, "3" to 3, "okuloncesi" to 3,
        "6yas" to 4, "4" to 4, "ilkokul" to 4
    )

    private val MOOD_KEYS = mapOf(
        "enerjik" to Mood.ENERJIK, "energetic" to Mood.ENERJIK,
        "hircin" to Mood.HIRCIN, "ofkeli" to Mood.HIRCIN, "angry" to Mood.HIRCIN,
        "sikilmis" to Mood.SIKILMIS, "bored" to Mood.SIKILMIS
    )

    private val CONTEXT_KEYS = mapOf(
        "mutfak" to Context.MUTFAK, "cooking" to Context.MUTFAK,
        "ev" to Context.EV, "house" to Context.EV,
        "yol" to Context.YOL, "travel" to Context.YOL,
        "yorgun" to Context.YORGUN, "tired" to Context.YORGUN
    )

    private val MATERIAL_KEYS = Material.entries.associate { norm(it.name) to it } +
        mapOf(
            "su" to Material.SU, "sünger" to Material.SU, "sunger" to Material.SU,
            "kap" to Material.KAP, "kase" to Material.KAP, "tabak" to Material.KAP,
            "kasik" to Material.KASIK, "kasık" to Material.KASIK,
            "bant" to Material.BANT, "bantli" to Material.BANT,
            "kagit" to Material.KAGIT, "kalem" to Material.KAGIT, "boya" to Material.KAGIT,
            "minder" to Material.MINDER, "yastik" to Material.MINDER, "yastık" to Material.MINDER,
            "ayna" to Material.AYNA, "kavanoz" to Material.KAVANOZ,
            "mandal" to Material.MANDAL, "fasulye" to Material.BAKLIYAT, "nohut" to Material.BAKLIYAT,
            "battaniye" to Material.BATTANIYE, "tulbent" to Material.TULBENT, "esarp" to Material.TULBENT,
            "kopuk" to Material.KOPUK, "ip" to Material.IP, "kurdele" to Material.IP,
            "top" to Material.TOP, "blok" to Material.BLOK, "lego" to Material.BLOK,
            "fener" to Material.FENER, "yaprak" to Material.DOGAL, "tas" to Material.DOGAL
        )

    private val MATERIAL_ALIASES = listOf(
        "makarna" to Material.BAKLIYAT,
        "pirinc" to Material.BAKLIYAT,
        "mercimek" to Material.BAKLIYAT,
        "surahi" to Material.KAVANOZ,
        "sise" to Material.KAVANOZ,
        "havlu" to Material.TULBENT,
        "carsaf" to Material.BATTANIYE,
        "sabun" to Material.KOPUK,
        "cizim" to Material.KAGIT,
        "resim" to Material.KAGIT,
        "davul" to Material.KAP,
        "tencere" to Material.KAP
    )

    private val DEFAULT_CSV_COLUMNS = listOf(
        "id", "title", "ages", "moods", "context", "domain",
        "materials", "prepminutes", "gains", "value", "steps", "tip", "visual"
    )
}

/** İnternet olmadan denemek için yerleşik örnek dış katalog. */
object SampleExternalActivities {

    val list: List<Activity> = listOf(
        Activity(
            id = "ext-gazete-kalesi",
            title = "Gazete Kâğıdından Dev Kale",
            ages = listOf(2, 3, 4),
            moods = listOf(Mood.ENERJIK, Mood.SIKILMIS),
            domain = Domain.MOTOR,
            materials = listOf(Material.KAGIT, Material.BANT),
            prepMinutes = 2,
            gains = listOf("Kaba motor", "Hayal gücü", "İş birliği"),
            value = "Yardımlaşma",
            steps = listOf(
                "Gazete sayfalarını birlikte buruşturup top hâline getirin.",
                "Topları bantla birleştirerek büyük bir duvar örün.",
                "Duvara yumuşak bir top atın; yıkılınca birlikte yeniden kurun."
            ),
            tip = "Duvar yıkıldığında “Yeniden kurmak da oyunun parçası” diyerek hayal kırıklığını normalleştirin.",
            visualKey = "paper"
        ),
        Activity(
            id = "ext-hikaye-zari",
            title = "Hikâye Zarı: Sıradaki Cümle Sende",
            ages = listOf(3, 4),
            moods = listOf(Mood.SIKILMIS),
            domain = Domain.DIL,
            materials = listOf(Material.KAGIT),
            prepMinutes = 3,
            gains = listOf("İfade edici dil", "Sıra alma", "Yaratıcılık"),
            value = "Sabır",
            steps = listOf(
                "Küçük kâğıtlara birer karakter çizin: kedi, bulut, çocuk, kapı.",
                "Kâğıtları katlayıp bir kaba koyun.",
                "Sırayla bir kâğıt çekip hikâyeye tek cümle ekleyin."
            ),
            tip = "“Senin cümlen hikâyeyi bambaşka yere götürdü” diyerek katkısını somut biçimde adlandırın.",
            visualKey = "talk"
        ),
        Activity(
            id = "ext-mutfak-tarti",
            title = "Mutfakta Kaşık Terazisi",
            ages = listOf(2, 3),
            moods = listOf(Mood.SIKILMIS),
            context = Context.MUTFAK,
            domain = Domain.BIL,
            materials = listOf(Material.KASIK, Material.KAP),
            prepMinutes = 1,
            gains = listOf("Ağır-hafif", "Tahmin", "İnce motor"),
            value = "Merak",
            steps = listOf(
                "İki plastik kap ve bir tahta kaşık hazırlayın.",
                "Bir kaba nohut, diğerine az miktar koyun; hangisi ağır diye sorun.",
                "Kaşıkla aktararak ağırlıkları eşitlemeye çalışın."
            ),
            tip = "Tahmini yanlış çıktığında “Tahmin ettin, denedin, öğrendin” diyerek süreci övün.",
            visualKey = "jar"
        ),
        Activity(
            id = "ext-yol-haritasi",
            title = "Camdan Dışarısı: Yol Haritası",
            ages = listOf(3, 4),
            moods = listOf(Mood.ENERJIK),
            context = Context.YOL,
            domain = Domain.BIL,
            materials = listOf(Material.KAGIT),
            prepMinutes = 1,
            gains = listOf("Gözlem", "Yön-duyu", "Kelime dağarcığı"),
            value = "Sabır",
            steps = listOf(
                "Yola çıkmadan kâğıda basit bir yol çizgisi çizin.",
                "Gördüğünüz kırmızı arabaları çizgiye küçük işaretlerle ekleyin.",
                "Yolculuk sonunda işaretleri birlikte sayın."
            ),
            tip = "“Ben görmemiştim, sen fark ettin” diyerek dikkatini görünür kılın.",
            visualKey = "paper"
        )
    )
}
