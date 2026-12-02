package com.ekransizcocuk.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File

/**
 * Cihazdan seçilen fotoğrafı etkinlik kapağı olarak kaydeder.
 * Görsel en fazla 1400 px'e küçültülür ve JPEG olarak saklanır (yer kazanmak için).
 *
 * @return kaydedilen dosyanın adı, başarısızsa null
 */
fun saveCoverFromUri(context: Context, activityId: String, uri: Uri): String? = runCatching {
    val safeId = activityId.replace(Regex("[^A-Za-z0-9_.-]"), "_").take(80)
    val dir = File(context.filesDir, "covers").apply { mkdirs() }
    val target = File(dir, "$safeId.jpg")

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
    }

    val maxSide = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
    var sample = 1
    while (maxSide / sample > 1400) sample *= 2

    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    val bitmap: Bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, options)
    } ?: return null

    target.outputStream().use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 86, out)
    }
    bitmap.recycle()
    target.name
}.getOrNull()

/** Kapak dosyasının tam yolu. */
fun coverFile(context: Context, fileName: String): File =
    File(File(context.filesDir, "covers"), fileName)

/** Kullanıcı fotoğrafı kaldırıldığında dosyayı siler. */
fun deleteCoverFile(context: Context, fileName: String) {
    runCatching { coverFile(context, fileName).delete() }
}
