package com.ekransizcocuk.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.ekransizcocuk.data.Activity
import com.ekransizcocuk.data.ActivityImages
import com.ekransizcocuk.ui.AppViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** İndirilen görseller için küçük bellek önbelleği (uygulama oturumu boyunca). */
private object BitmapCache {
    private const val MAX = 24
    private val map = object : LinkedHashMap<String, Bitmap>(MAX, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap>?): Boolean =
            size > MAX
    }

    @Synchronized
    fun get(key: String): Bitmap? = map[key]

    @Synchronized
    fun put(key: String, bitmap: Bitmap) {
        map[key] = bitmap
    }
}

/**
 * Görseli indirir ve belleği korumak için en fazla [maxSide] piksele küçültür.
 * 600x600 kaynak, kartlarda 360 px olarak çözülür.
 */
private suspend fun download(url: String, maxSide: Int): Bitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 12_000
        connection.readTimeout = 15_000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", "EkransizCocuk/4.4 (Android)")
        try {
            if (connection.responseCode !in 200..299) return@runCatching null
            val bytes = connection.inputStream.use { it.readBytes() }
            if (bytes.size > 3_000_000) return@runCatching null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            val longest = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            var sample = 1
            while (longest / (sample * 2) >= maxSide) sample *= 2

            val options = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        } finally {
            connection.disconnect()
        }
    }.getOrNull()
}

/**
 * Etkinlik kapağı.
 *
 * Öncelik sırası:
 *  1. Kullanıcının cihazdan eklediği fotoğraf (varsa)
 *  2. Katalogdan gelen uzak görsel (https)
 *  3. Yerleşik Canvas çizimi (çevrimdışı yedek)
 */
@Composable
fun ActivityCover(
    activity: Activity,
    modifier: Modifier = Modifier,
    localCoverPath: String? = null,
    corner: androidx.compose.ui.unit.Dp = 18.dp,
    emojiSize: Int = 0
) {
    val local = remember(localCoverPath) {
        localCoverPath?.let { path -> File(path).takeIf { it.exists() } }?.let { file ->
            runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
        }
    }

    when {
        local != null -> Image(
            bitmap = local.asImageBitmap(),
            contentDescription = activity.title,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )

        !activity.imageUrl.isNullOrBlank() -> RemoteCover(
            url = activity.imageUrl,
            activity = activity,
            modifier = modifier,
            corner = corner,
            emojiSize = emojiSize
        )

        else -> ActivityArt(
            activity = activity,
            modifier = modifier,
            corner = corner,
            emojiSize = emojiSize
        )
    }
}

@Composable
private fun RemoteCover(
    url: String,
    activity: Activity,
    modifier: Modifier,
    corner: androidx.compose.ui.unit.Dp,
    emojiSize: Int,
    maxSide: Int = 360,
    contentScale: ContentScale = ContentScale.Crop
) {
    val key = "$url@$maxSide"
    var bitmap by remember(key) { mutableStateOf(BitmapCache.get(key)) }
    var failed by remember(key) { mutableStateOf(false) }

    LaunchedEffect(key) {
        if (bitmap == null) {
            val loaded = download(url, maxSide)
            if (loaded != null) {
                BitmapCache.put(key, loaded)
                bitmap = loaded
            } else {
                failed = true
            }
        }
    }

    Crossfade(targetState = bitmap, label = "cover-$url") { image ->
        when {
            image != null -> Image(
                bitmap = image.asImageBitmap(),
                contentDescription = activity.title,
                modifier = modifier,
                contentScale = contentScale
            )

            failed -> ActivityArt(
                activity = activity,
                modifier = modifier,
                corner = corner,
                emojiSize = emojiSize
            )

            else -> Box(
                modifier = modifier.background(
                    androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                ),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(strokeWidth = 2.dp)
            }
        }
    }
}

/** Tam ekran görsel görüntüleyici için yardımcı (detay ekranında kullanılır). */
@Composable
fun CoverOnly(activity: Activity, localCoverPath: String?, modifier: Modifier = Modifier) {
    ActivityCover(
        activity = activity,
        localCoverPath = localCoverPath,
        modifier = modifier.fillMaxSize(),
        corner = 0.dp
    )
}


/** Kullanıcının eklediği kapak dosyasının tam yolu. */
@Composable
fun rememberLocalCoverPath(activityId: String, fileName: String?): String? {
    val context = LocalContext.current
    return remember(activityId, fileName) {
        fileName?.let { java.io.File(context.filesDir, "covers/$it").absolutePath }
    }
}

/**
 * Detay ekranı için büyük görsel.
 * Öncelik: cihazdan eklenen fotoğraf > 4 panelli yerleşik görsel > uzak kapak > Canvas çizimi.
 */
@Composable
fun ActivityHero(
    activity: Activity,
    localCoverPath: String?,
    modifier: Modifier = Modifier
) {
    val storyboard = ActivityImages.storyboard(activity.id)
    val local = remember(localCoverPath) {
        localCoverPath?.let { path -> File(path).takeIf { it.exists() } }?.let { file ->
            runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
        }
    }

    when {
        local != null -> Image(
            bitmap = local.asImageBitmap(),
            contentDescription = activity.title,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )

        storyboard != null -> Image(
            painter = androidx.compose.ui.res.painterResource(storyboard),
            contentDescription = activity.title + " adımları",
            modifier = modifier,
            contentScale = ContentScale.Crop
        )

        !activity.imageUrl.isNullOrBlank() -> RemoteCover(
            url = activity.imageUrl,
            activity = activity,
            modifier = modifier,
            corner = 20.dp,
            emojiSize = 0,
            maxSide = 900
        )

        else -> ActivityArt(
            activity = activity,
            modifier = modifier,
            corner = 20.dp,
            emojiSize = 26
        )
    }
}


/** Ekranlarda tek satırla kullanılır: etkinliğin cihazdaki kapak yolu (varsa). */
@Composable
fun rememberActivityCover(vm: AppViewModel, activityId: String): String? {
    val name = vm.localCoverName(activityId)
    return rememberLocalCoverPath(activityId, name)
}


/**
 * 4 panelli “adım adım” görsel: yerleşik varsa o, yoksa katalogdaki stepImages adresi.
 * İçerik kırpılmadan (Fit) gösterilir; tüm paneller görünür.
 */
@Composable
fun ActivitySteps(
    activity: Activity,
    modifier: Modifier = Modifier,
    corner: androidx.compose.ui.unit.Dp = 20.dp
) {
    val storyboard = ActivityImages.storyboard(activity.id)
    val url = activity.stepImageUrl

    when {
        storyboard != null -> Image(
            painter = androidx.compose.ui.res.painterResource(storyboard),
            contentDescription = activity.title + " adımları",
            modifier = modifier,
            contentScale = ContentScale.Fit
        )

        !url.isNullOrBlank() -> RemoteCover(
            url = url,
            activity = activity,
            modifier = modifier,
            corner = corner,
            emojiSize = 0,
            maxSide = 1200,
            contentScale = ContentScale.Fit
        )

        else -> Box(modifier = modifier)
    }
}

/** Adım görseli var mı? (bölümü göstermek için) */
fun hasStepImage(activity: Activity): Boolean =
    ActivityImages.storyboard(activity.id) != null || !activity.stepImageUrl.isNullOrBlank()
