package com.ekransizcocuk.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Uzak katalog indirme sonucu. */
sealed interface RemoteFetch {
    data class Success(val text: String, val contentType: String?) : RemoteFetch
    data class Failure(val message: String) : RemoteFetch
}

/**
 * Dış katalog kaynağını indirir.
 *
 * Herhangi bir HTTP(S) adresi olabilir: GitHub Gist/GitHub raw, kendi sunucunuz,
 * Supabase/Firebase Storage'daki herkese açık bir JSON dosyası, Google Apps Script
 * web uygulaması vb. Kimlik doğrulama gerektiren adresler desteklenmez.
 */
object RemoteCatalogClient {

    private const val TIMEOUT_MS = 15_000
    private const val MAX_BYTES = 2_000_000

    suspend fun fetch(rawUrl: String): RemoteFetch = withContext(Dispatchers.IO) {
        val urlText = normalizeUrl(rawUrl)
        if (urlText == null) {
            return@withContext RemoteFetch.Failure(
                "Adres geçersiz. https:// ile başlayan bir bağlantı girin."
            )
        }

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(urlText).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json, text/csv, text/plain;q=0.9")
                setRequestProperty("User-Agent", "EkransizCocuk/4.1 (Android)")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext RemoteFetch.Failure(
                    "Sunucu $code döndü. Bağlantının herkese açık olduğundan emin olun."
                )
            }

            val declared = connection.contentLengthLong
            if (declared > MAX_BYTES) {
                return@withContext RemoteFetch.Failure("Dosya çok büyük (en fazla 2 MB).")
            }

            val contentType = connection.contentType
            val text = connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val buffer = CharArray(8_192)
                val out = StringBuilder()
                while (true) {
                    val read = reader.read(buffer)
                    if (read < 0) break
                    out.append(buffer, 0, read)
                    if (out.length > MAX_BYTES) {
                        return@withContext RemoteFetch.Failure("İçerik 2 MB sınırını aşıyor.")
                    }
                }
                out.toString()
            }

            if (text.isBlank()) {
                return@withContext RemoteFetch.Failure("Sunucu boş yanıt döndü.")
            }
            RemoteFetch.Success(text, contentType)
        } catch (e: IOException) {
            RemoteFetch.Failure("Bağlantı kurulamadı: ${e.message ?: "bilinmeyen ağ hatası"}")
        } catch (e: SecurityException) {
            RemoteFetch.Failure("İnternet izni yok veya adres engelli.")
        } finally {
            connection?.disconnect()
        }
    }

    private fun normalizeUrl(raw: String): String? {
        var text = raw.trim()
        if (text.isEmpty()) return null
        // GitHub blob bağlantısını raw bağlantısına çevir.
        if (text.contains("github.com") && text.contains("/blob/")) {
            text = text.replace("github.com", "raw.githubusercontent.com").replace("/blob/", "/")
        }
        if (!text.startsWith("http://") && !text.startsWith("https://")) {
            text = "https://$text"
        }
        return runCatching { URL(text).toString() }.getOrNull()
    }
}
