package com.ekransizcocuk.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Güncelleme APK'sını indirir ve SHA-256 ile doğrular.
 * GitHub release varlıkları başka bir sunucuya yönlendirebildiği için yönlendirmeler izlenir.
 */
object UpdateDownloader {

    suspend fun download(
        url: String,
        target: File,
        expectedSha256: String? = null,
        onProgress: (Float) -> Unit = {}
    ): File = withContext(Dispatchers.IO) {
        target.parentFile?.mkdirs()
        val part = File(target.parentFile, target.name + ".part")
        if (part.exists()) part.delete()

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "EkransizCocuk-Updater")
                setRequestProperty("Accept", "application/octet-stream")
            }

            val code = connection.responseCode
            if (code !in 200..299) throw IOException("Sunucu $code döndü")

            val total = connection.contentLengthLong
            var read = 0L
            var lastPercent = -1

            connection.inputStream.use { input ->
                part.outputStream().use { out ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        out.write(buffer, 0, n)
                        read += n
                        if (total > 0) {
                            val percent = ((read * 100) / total).toInt()
                            if (percent != lastPercent) {
                                lastPercent = percent
                                onProgress((read.toFloat() / total).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
            }

            if (read < 1024) throw IOException("İndirilen dosya geçersiz görünüyor")

            if (!expectedSha256.isNullOrBlank()) {
                val actual = sha256(part)
                if (!actual.equals(expectedSha256, ignoreCase = true)) {
                    part.delete()
                    throw IOException("Dosya bütünlüğü doğrulanamadı (SHA-256 uyuşmuyor)")
                }
            }

            if (target.exists()) target.delete()
            if (!part.renameTo(target)) {
                part.copyTo(target, overwrite = true)
                part.delete()
            }
            target
        } catch (e: Exception) {
            if (part.exists()) part.delete()
            throw e
        } finally {
            connection?.disconnect()
        }
    }

    /** Dosyanın SHA-256 özeti (küçük harfli hex). */
    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
