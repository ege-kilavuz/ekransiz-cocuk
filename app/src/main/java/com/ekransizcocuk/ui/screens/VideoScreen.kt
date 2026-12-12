package com.ekransizcocuk.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.ekransizcocuk.R
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.Screen
import kotlinx.coroutines.delay

private val VideoCream = Color(0xFFFFFCF5)
private val VideoTeal = Color(0xFF0F766E)

/** Uygulamaya gömülü filmin süresi; kart ve oynatıcı etiketlerinde kullanılır. */
const val VIDEO_DURATION_LABEL = "65 sn"

/** Videonun ana fikri; hem oynatıcı içinde hem ekranın sonunda gösterilir. */
private val VideoTakeaways = listOf(
    "Her ağlamada ekran vermek, sakinleşmeyi değil ekrana kaçmayı öğretir.",
    "İhtiyacı bir ekran değil; senin sakinliğin ve yakınlığın.",
    "Önce sen sakinleş, sonra duyguyu adlandır: “Üzüldün, yanındayım.”"
)

/**
 * "Ekran yerine sen" kısa filmi.
 *
 * Video uygulamanın içinde (res/raw) durur: internet gerekmez, veri toplanmaz.
 * Oynatıcı yaşam döngüsüne duyarlıdır; uygulama arka plana geçince durur ve
 * ekrandan çıkınca kaynaklarını bırakır.
 */
@Composable
fun VideoScreen(vm: AppViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            // Film seslidir: ses odağı iste, başka bir uygulama çalıyorsa onu duraklat.
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true
            )
            val uri = Uri.parse("android.resource://${context.packageName}/${R.raw.ekran_yerine_sen}")
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = true
        }
    }

    var muted by remember { mutableStateOf(false) }

    var isPlaying by remember { mutableStateOf(false) }
    var ended by remember { mutableStateOf(false) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var scrubMs by remember { mutableStateOf<Float?>(null) }
    var showNotes by remember { mutableStateOf(false) }
    var released by remember { mutableStateOf(false) }

    fun replay() {
        ended = false
        showNotes = false
        positionMs = 0L
        player.seekTo(0L)
        player.play()
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (!playing) positionMs = player.currentPosition
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    durationMs = player.duration.coerceAtLeast(0L)
                }
                if (playbackState == Player.STATE_ENDED) {
                    ended = true
                    positionMs = player.duration.coerceAtLeast(0L)
                }
            }
        }
        player.addListener(listener)
        onDispose {
            released = true
            player.removeListener(listener)
            player.release()
        }
    }

    // Arka plana geçince videoyu durdur; dönünce kullanıcı devam ettirir.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) player.pause()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(player) {
        while (!released) {
            if (scrubMs == null) positionMs = player.currentPosition
            delay(200)
        }
    }

    val total = durationMs.coerceAtLeast(1L)
    val sliderValue = (scrubMs ?: positionMs.toFloat()).coerceIn(0f, total.toFloat())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    this.player = player
                }
            },
            update = { view -> view.player = player },
            onRelease = { view -> view.player = null },
            modifier = Modifier.fillMaxSize()
        )

        // Üst ve alt okunabilirlik degradeleri
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.62f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(160.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Üst çubuk: geri + başlık + notlar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { vm.go(Screen.DAILY) },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "←",
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.titleLarge,
                        color = VideoCream
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🎬 Ekran yerine sen",
                        style = MaterialTheme.typography.titleMedium,
                        color = VideoCream
                    )
                    Text(
                        text = "$VIDEO_DURATION_LABEL · sesli kısa film",
                        style = MaterialTheme.typography.bodySmall,
                        color = VideoCream.copy(alpha = 0.78f)
                    )
                }
                Surface(
                    onClick = {
                        muted = !muted
                        player.volume = if (muted) 0f else 1f
                    },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = if (muted) 0.30f else 0.16f)
                ) {
                    Text(
                        text = if (muted) "🔇" else "🔊",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = { showNotes = !showNotes },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = if (showNotes) 0.30f else 0.16f)
                ) {
                    Text(
                        text = "ℹ️",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Zaman çizelgesi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        when {
                            ended -> replay()
                            isPlaying -> player.pause()
                            else -> player.play()
                        }
                    },
                    shape = CircleShape,
                    color = VideoCream
                ) {
                    Box(
                        modifier = Modifier.size(42.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isPlaying) "❚❚" else "▶",
                            fontSize = 13.sp,
                            color = VideoTeal
                        )
                    }
                }
                Slider(
                    value = sliderValue,
                    onValueChange = { scrubMs = it },
                    onValueChangeFinished = {
                        val target = scrubMs
                        if (target != null) {
                            player.seekTo(target.toLong())
                            positionMs = target.toLong()
                            if (ended && target < total - 500) ended = false
                        }
                        scrubMs = null
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = VideoCream,
                        activeTrackColor = VideoCream,
                        inactiveTrackColor = VideoCream.copy(alpha = 0.32f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                )
                Text(
                    text = "${formatTime(scrubMs?.toLong() ?: positionMs)} / ${formatTime(durationMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = VideoCream.copy(alpha = 0.85f)
                )
            }
            Spacer(Modifier.height(6.dp))
        }

        // Ortada oynatma / bitiş katmanı veya notlar
        when {
            ended -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                VideoCard(
                    title = "Videodan akılda kalsın",
                    actions = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { replay() },
                                shape = RoundedCornerShape(50),
                                color = VideoCream,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "↻ Tekrar izle",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 11.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VideoTeal,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Surface(
                                onClick = { vm.go(Screen.DAILY) },
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Kurtarıcı",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 11.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VideoCream,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                )
            }

            showNotes -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showNotes = false }
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                VideoCard(title = "Videonun ana fikri") {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Kapatmak için ℹ️ simgesine dokun.",
                        style = MaterialTheme.typography.labelSmall,
                        color = VideoCream.copy(alpha = 0.65f)
                    )
                }
            }

            !isPlaying -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.26f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { player.play() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    onClick = { player.play() },
                    shape = CircleShape,
                    color = VideoCream,
                    shadowElevation = 6.dp
                ) {
                    Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                        Text(text = "▶", fontSize = 34.sp, color = VideoTeal)
                    }
                }
            }
        }
    }
}

/** Oynatıcı üzerinde gösterilen yarı saydam bilgi kartı. */
@Composable
private fun VideoCard(
    title: String,
    actions: @Composable (() -> Unit)? = null,
    body: @Composable (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0E211D).copy(alpha = 0.97f),
        shadowElevation = 10.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = VideoCream
            )
            Spacer(Modifier.height(8.dp))
            VideoTakeaways.forEach { line ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("•", color = VideoCream.copy(alpha = 0.7f))
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall,
                        color = VideoCream.copy(alpha = 0.9f)
                    )
                }
            }
            body?.invoke()
            if (actions != null) {
                Spacer(Modifier.height(16.dp))
                actions()
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val safe = ms.coerceAtLeast(0L) / 1000
    val minutes = safe / 60
    val seconds = safe % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
