package com.ekransizcocuk.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** GitHub Releases'tan gelen güncelleme bilgisi. */
data class UpdateInfo(
    val versionName: String,
    val versionCode: Int? = null,
    val tag: String,
    val apkUrl: String,
    val apkName: String,
    val apkSize: Long = 0L,
    val sha256: String? = null,
    val notes: String = "",
    val pageUrl: String = ""
) {
    val sizeLabel: String
        get() = when {
            apkSize <= 0L -> ""
            apkSize >= 1024L * 1024L -> "%.1f MB".format(java.util.Locale.US, apkSize / (1024.0 * 1024.0))
            else -> "${apkSize / 1024} KB"
        }
}

/**
 * Uygulama içi otomatik güncellemenin saf (Android'siz) mantığı:
 *  - sürüm karşılaştırma
 *  - GitHub "latest release" yanıtını ayrıştırma
 *
 * Ağ ve kurulum tarafı [UpdateDownloader] ve `ui.update.UpdateController` içindedir.
 */
object AppUpdate {

    const val REPO = "ege-kilavuz/ekransiz-cocuk"
    const val LATEST_RELEASE_API = "https://api.github.com/repos/$REPO/releases/latest"
    const val RELEASES_PAGE = "https://github.com/$REPO/releases"

    private const val MAX_NOTES = 1400

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /** "v4.18" / "4.18.1" → [4, 18] / [4, 18, 1] */
    fun versionParts(version: String): List<Int> =
        version.trim()
            .removePrefix("v").removePrefix("V")
            .substringBefore('-').substringBefore('+')
            .split('.')
            .mapNotNull { it.trim().toIntOrNull() }

    /** a > b ise pozitif, a < b ise negatif, eşitse 0. Eksik parçalar 0 sayılır. */
    fun compareVersions(a: String, b: String): Int {
        val pa = versionParts(a)
        val pb = versionParts(b)
        val count = maxOf(pa.size, pb.size)
        for (i in 0 until count) {
            val x = pa.getOrElse(i) { 0 }
            val y = pb.getOrElse(i) { 0 }
            if (x != y) return x.compareTo(y)
        }
        return 0
    }

    /** Uzak sürüm, mevcut sürümden yeni mi? */
    fun isNewer(remote: String, current: String): Boolean = compareVersions(remote, current) > 0

    /**
     * GitHub `GET /releases/latest` yanıtını ayrıştırır.
     * Taslak/ön sürüm veya APK eki olmayan yanıtlar için null döner.
     */
    fun parseRelease(text: String): UpdateInfo? {
        val root = runCatching { json.parseToJsonElement(text) }.getOrNull() as? JsonObject ?: return null
        if (root.bool("draft") || root.bool("prerelease")) return null

        val tag = root.str("tag_name")?.trim().orEmpty()
        val version = tag.removePrefix("v").removePrefix("V").trim()
        if (version.isEmpty()) return null

        val assets = root["assets"] as? JsonArray ?: JsonArray(emptyList())
        val asset = assets.mapNotNull { it as? JsonObject }
            .firstOrNull { (it.str("name") ?: "").endsWith(".apk", ignoreCase = true) }
            ?: return null

        val apkUrl = asset.str("browser_download_url") ?: return null
        val apkName = asset.str("name") ?: "ekransizcocuk-$version.apk"
        val size = asset.str("size")?.toLongOrNull() ?: 0L

        val body = root.str("body").orEmpty()

        // SHA-256: önce varlığın "digest" alanı, yoksa sürüm notlarındaki "SHA-256: ..." satırı
        val digest = asset.str("digest")
            ?.removePrefix("sha256:")?.removePrefix("SHA256:")
            ?.takeIf { it.length == 64 && it.all { c -> c.isDigit() || c.lowercaseChar() in 'a'..'f' } }
        val fromBody = Regex("SHA-256[^0-9a-fA-F]*([0-9a-fA-F]{64})").find(body)?.groupValues?.getOrNull(1)
        val sha = (digest ?: fromBody)?.lowercase()

        // Sürüm notlarındaki "versionCode 19" ifadesi (varsa)
        val code = Regex("versionCode\\s*[:=]?\\s*(\\d+)", RegexOption.IGNORE_CASE)
            .find(body)?.groupValues?.getOrNull(1)?.toIntOrNull()

        return UpdateInfo(
            versionName = version,
            versionCode = code,
            tag = tag,
            apkUrl = apkUrl,
            apkName = apkName,
            apkSize = size,
            sha256 = sha,
            notes = body.take(MAX_NOTES),
            pageUrl = root.str("html_url") ?: RELEASES_PAGE
        )
    }

    private fun JsonObject.entry(key: String) = entries.firstOrNull { it.key == key }?.value

    private fun JsonObject.str(key: String): String? =
        (entry(key) as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.bool(key: String): Boolean = str(key) == "true"
}
