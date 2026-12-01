package com.ekransizcocuk.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.data.Activity
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Material
import kotlin.math.min

/**
 * Etkinlikler için fotoğraf gerektirmeyen, Canvas ile çizilen sahneler.
 * Görsel ipucu etkinlikte `visual` alanıyla verilebilir; verilmezse
 * malzemelerden ve gelişim alanından türetilir.
 */
enum class ArtScene {
    WATER, BLOCKS, BALL, LIGHT, MIRROR, PAPER, BUBBLES, TAPE,
    PILLOW, JAR, PEG, STRING, CLOTH, NATURE, TALK, PUZZLE, SPROUT
}

fun sceneFor(activity: Activity): ArtScene {
    activity.visualKey?.let { key ->
        when (key.lowercase()) {
            "water", "su" -> return ArtScene.WATER
            "blocks", "blok" -> return ArtScene.BLOCKS
            "ball", "top" -> return ArtScene.BALL
            "light", "fener" -> return ArtScene.LIGHT
            "mirror", "ayna" -> return ArtScene.MIRROR
            "paper", "kagit", "kâğıt" -> return ArtScene.PAPER
            "bubbles", "kopuk", "köpük" -> return ArtScene.BUBBLES
            "tape", "bant" -> return ArtScene.TAPE
            "pillow", "minder", "yastik" -> return ArtScene.PILLOW
            "jar", "kavanoz" -> return ArtScene.JAR
            "peg", "mandal" -> return ArtScene.PEG
            "string", "ip" -> return ArtScene.STRING
            "cloth", "tulbent", "battaniye" -> return ArtScene.CLOTH
            "nature", "doga", "doğa" -> return ArtScene.NATURE
            "talk", "dil" -> return ArtScene.TALK
            "puzzle", "bil" -> return ArtScene.PUZZLE
            "sprout", "filiz" -> return ArtScene.SPROUT
        }
    }
    val materials = activity.materials
    return when {
        Material.SU in materials -> ArtScene.WATER
        Material.BLOK in materials -> ArtScene.BLOCKS
        Material.TOP in materials -> ArtScene.BALL
        Material.FENER in materials -> ArtScene.LIGHT
        Material.AYNA in materials -> ArtScene.MIRROR
        Material.KAGIT in materials -> ArtScene.PAPER
        Material.KOPUK in materials -> ArtScene.BUBBLES
        Material.BANT in materials -> ArtScene.TAPE
        Material.MINDER in materials -> ArtScene.PILLOW
        Material.KAVANOZ in materials || Material.BAKLIYAT in materials -> ArtScene.JAR
        Material.MANDAL in materials -> ArtScene.PEG
        Material.IP in materials -> ArtScene.STRING
        Material.TULBENT in materials || Material.BATTANIYE in materials -> ArtScene.CLOTH
        Material.DOGAL in materials -> ArtScene.NATURE
        activity.domain == Domain.DIL -> ArtScene.TALK
        activity.domain == Domain.BIL -> ArtScene.PUZZLE
        else -> ArtScene.SPROUT
    }
}

private data class ArtPalette(val start: Color, val end: Color, val ink: Color, val accent: Color)

private fun paletteFor(domain: Domain): ArtPalette = when (domain) {
    Domain.MOTOR -> ArtPalette(
        start = Color(0xFF0F766E), end = Color(0xFF22C4AC),
        ink = Color(0xFFEAFBF7), accent = Color(0xFF9BE7D8)
    )
    Domain.DIL -> ArtPalette(
        start = Color(0xFF3730A3), end = Color(0xFF7C6CF5),
        ink = Color(0xFFF0EEFF), accent = Color(0xFFC3BFFB)
    )
    Domain.BIL -> ArtPalette(
        start = Color(0xFFB45309), end = Color(0xFFF6B23C),
        ink = Color(0xFFFFF8EA), accent = Color(0xFFFFD696)
    )
}

/** Etkinliğin sahnesini çizer. */
@Composable
fun ActivityArt(
    activity: Activity,
    modifier: Modifier = Modifier,
    corner: Dp = 18.dp,
    emojiSize: Int = 0
) {
    val palette = paletteFor(activity.domain)
    val scene = sceneFor(activity)
    val shape = RoundedCornerShape(corner)

    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(palette.start, palette.end)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.86f, size.height * 0.12f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.minDimension * 0.38f,
                center = Offset(size.width * 0.08f, size.height * 0.95f)
            )
            drawScene(scene, palette)
        }
        if (emojiSize > 0) {
            Text(
                text = activity.domain.emoji,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp),
                fontSize = emojiSize.sp
            )
        }
    }
}

/** Liste kartları için küçük kare görsel. */
@Composable
fun ActivityThumb(activity: Activity, size: Dp = 56.dp) {
    ActivityArt(
        activity = activity,
        modifier = Modifier.size(size),
        corner = 16.dp,
        emojiSize = if (size >= 56.dp) 13 else 0
    )
}

private fun DrawScope.drawScene(scene: ArtScene, palette: ArtPalette) {
    val ink = palette.ink
    val accent = palette.accent
    val w = size.width
    val h = size.height
    val s = min(w, h)
    val cx = w / 2f
    val cy = h / 2f
    val stroke = Stroke(width = s * 0.045f, cap = StrokeCap.Round)

    when (scene) {
        ArtScene.WATER -> {
            // kase
            drawArc(
                color = ink.copy(alpha = 0.9f),
                startAngle = 0f, sweepAngle = 180f, useCenter = false,
                topLeft = Offset(cx - s * 0.30f, cy - s * 0.02f),
                size = Size(s * 0.60f, s * 0.42f),
                style = Stroke(width = s * 0.06f, cap = StrokeCap.Round)
            )
            // su dalgası
            val wave = Path().apply {
                moveTo(cx - s * 0.22f, cy + s * 0.10f)
                quadraticBezierTo(cx - s * 0.10f, cy + s * 0.02f, cx, cy + s * 0.10f)
                quadraticBezierTo(cx + s * 0.10f, cy + s * 0.18f, cx + s * 0.22f, cy + s * 0.10f)
            }
            drawPath(wave, accent.copy(alpha = 0.9f), style = stroke)
            // damlalar
            listOf(
                Offset(cx - s * 0.02f, cy - s * 0.30f) to s * 0.055f,
                Offset(cx + s * 0.16f, cy - s * 0.22f) to s * 0.038f,
                Offset(cx - s * 0.18f, cy - s * 0.24f) to s * 0.030f
            ).forEach { (offset, radius) ->
                drawCircle(ink.copy(alpha = 0.85f), radius, offset)
            }
        }

        ArtScene.BLOCKS -> {
            val bw = s * 0.26f
            val bh = s * 0.16f
            listOf(
                Offset(cx - bw * 0.5f, cy + s * 0.22f),
                Offset(cx - bw * 1.15f, cy + s * 0.02f),
                Offset(cx + bw * 0.15f, cy + s * 0.02f),
                Offset(cx - bw * 0.5f, cy - s * 0.18f)
            ).forEachIndexed { index, offset ->
                drawRoundRect(
                    color = if (index % 2 == 0) ink else accent,
                    topLeft = Offset(offset.x, offset.y),
                    size = Size(bw, bh),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.04f)
                )
            }
        }

        ArtScene.BALL -> {
            drawCircle(ink, radius = s * 0.26f, center = Offset(cx, cy))
            drawArc(
                color = palette.start.copy(alpha = 0.55f),
                startAngle = 200f, sweepAngle = 120f, useCenter = false,
                topLeft = Offset(cx - s * 0.26f, cy - s * 0.26f),
                size = Size(s * 0.52f, s * 0.52f),
                style = Stroke(width = s * 0.05f, cap = StrokeCap.Round)
            )
            drawArc(
                color = palette.start.copy(alpha = 0.4f),
                startAngle = 20f, sweepAngle = 120f, useCenter = false,
                topLeft = Offset(cx - s * 0.14f, cy - s * 0.26f),
                size = Size(s * 0.52f, s * 0.52f),
                style = Stroke(width = s * 0.05f, cap = StrokeCap.Round)
            )
            drawCircle(accent, radius = s * 0.06f, center = Offset(cx - s * 0.10f, cy + s * 0.10f))
        }

        ArtScene.LIGHT -> {
            // fener gövdesi
            drawRoundRect(
                color = ink,
                topLeft = Offset(cx - s * 0.30f, cy - s * 0.10f),
                size = Size(s * 0.24f, s * 0.20f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.05f)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx - s * 0.09f, cy - s * 0.15f),
                size = Size(s * 0.09f, s * 0.30f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.03f)
            )
            // ışık konisi
            val beam = Path().apply {
                moveTo(cx + s * 0.02f, cy - s * 0.14f)
                lineTo(cx + s * 0.40f, cy - s * 0.30f)
                lineTo(cx + s * 0.40f, cy + s * 0.30f)
                lineTo(cx + s * 0.02f, cy + s * 0.14f)
                close()
            }
            drawPath(beam, Color.White.copy(alpha = 0.22f))
            drawCircle(Color.White.copy(alpha = 0.40f), radius = s * 0.05f, center = Offset(cx + s * 0.16f, cy - s * 0.10f))
        }

        ArtScene.MIRROR -> {
            drawRoundRect(
                color = ink.copy(alpha = 0.92f),
                topLeft = Offset(cx - s * 0.22f, cy - s * 0.30f),
                size = Size(s * 0.44f, s * 0.60f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.10f)
            )
            drawOval(
                color = palette.start.copy(alpha = 0.45f),
                topLeft = Offset(cx - s * 0.14f, cy - s * 0.22f),
                size = Size(s * 0.28f, s * 0.44f)
            )
            drawCircle(accent, radius = s * 0.045f, center = Offset(cx - s * 0.08f, cy - s * 0.08f))
            drawCircle(accent, radius = s * 0.045f, center = Offset(cx + s * 0.08f, cy - s * 0.08f))
        }

        ArtScene.PAPER -> {
            rotate(degrees = -6f, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(cx - s * 0.24f, cy - s * 0.30f),
                    size = Size(s * 0.48f, s * 0.60f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.04f)
                )
                repeat(3) { index ->
                    val y = cy - s * 0.16f + index * s * 0.13f
                    drawLine(
                        color = palette.start.copy(alpha = 0.35f),
                        start = Offset(cx - s * 0.16f, y),
                        end = Offset(cx + s * 0.16f, y),
                        strokeWidth = s * 0.025f,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(accent, radius = s * 0.06f, center = Offset(cx + s * 0.10f, cy + s * 0.22f))
            }
        }

        ArtScene.BUBBLES -> {
            listOf(
                Offset(cx - s * 0.16f, cy + s * 0.10f) to s * 0.16f,
                Offset(cx + s * 0.12f, cy - s * 0.12f) to s * 0.21f,
                Offset(cx + s * 0.24f, cy + s * 0.18f) to s * 0.10f,
                Offset(cx - s * 0.20f, cy - s * 0.20f) to s * 0.08f
            ).forEach { (offset, radius) ->
                drawCircle(ink.copy(alpha = 0.18f), radius, offset)
                drawCircle(ink.copy(alpha = 0.75f), radius, offset, style = Stroke(width = s * 0.028f))
                drawCircle(Color.White.copy(alpha = 0.55f), radius * 0.22f, Offset(offset.x - radius * 0.3f, offset.y - radius * 0.3f))
            }
        }

        ArtScene.TAPE -> {
            drawLine(
                color = ink.copy(alpha = 0.9f),
                start = Offset(cx - s * 0.34f, cy + s * 0.22f),
                end = Offset(cx + s * 0.34f, cy + s * 0.22f),
                strokeWidth = s * 0.07f,
                cap = StrokeCap.Round
            )
            val zig = Path().apply {
                moveTo(cx - s * 0.30f, cy - s * 0.24f)
                lineTo(cx - s * 0.16f, cy + s * 0.02f)
                lineTo(cx - s * 0.02f, cy - s * 0.24f)
                lineTo(cx + s * 0.12f, cy + s * 0.02f)
                lineTo(cx + s * 0.26f, cy - s * 0.24f)
            }
            drawPath(zig, accent, style = Stroke(width = s * 0.05f, cap = StrokeCap.Round))
            drawCircle(ink, radius = s * 0.05f, center = Offset(cx + s * 0.05f, cy + s * 0.22f))
        }

        ArtScene.PILLOW -> {
            drawRoundRect(
                color = ink.copy(alpha = 0.9f),
                topLeft = Offset(cx - s * 0.34f, cy + s * 0.02f),
                size = Size(s * 0.68f, s * 0.26f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.12f)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx - s * 0.22f, cy - s * 0.24f),
                size = Size(s * 0.44f, s * 0.24f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.10f)
            )
            drawCircle(Color.White.copy(alpha = 0.35f), radius = s * 0.05f, center = Offset(cx - s * 0.12f, cy - s * 0.12f))
        }

        ArtScene.JAR -> {
            drawRoundRect(
                color = ink.copy(alpha = 0.22f),
                topLeft = Offset(cx - s * 0.24f, cy - s * 0.22f),
                size = Size(s * 0.48f, s * 0.56f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.10f)
            )
            drawRoundRect(
                color = ink.copy(alpha = 0.85f),
                topLeft = Offset(cx - s * 0.26f, cy - s * 0.30f),
                size = Size(s * 0.52f, s * 0.10f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.04f)
            )
            listOf(
                Offset(cx - s * 0.12f, cy + s * 0.16f) to s * 0.045f,
                Offset(cx + s * 0.02f, cy + s * 0.20f) to s * 0.038f,
                Offset(cx + s * 0.14f, cy + s * 0.12f) to s * 0.030f,
                Offset(cx - s * 0.02f, cy + s * 0.06f) to s * 0.026f
            ).forEach { (offset, radius) -> drawCircle(accent, radius, offset) }
        }

        ArtScene.PEG -> {
            repeat(3) { index ->
                val x = cx - s * 0.24f + index * s * 0.24f
                drawRoundRect(
                    color = if (index == 1) accent else ink,
                    topLeft = Offset(x - s * 0.06f, cy - s * 0.22f),
                    size = Size(s * 0.12f, s * 0.44f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.05f)
                )
                drawLine(
                    color = palette.start.copy(alpha = 0.45f),
                    start = Offset(x, cy - s * 0.08f),
                    end = Offset(x, cy + s * 0.10f),
                    strokeWidth = s * 0.02f
                )
            }
        }

        ArtScene.STRING -> {
            val wave = Path().apply {
                moveTo(cx - s * 0.34f, cy + s * 0.04f)
                cubicTo(
                    cx - s * 0.14f, cy - s * 0.24f,
                    cx + s * 0.10f, cy + s * 0.26f,
                    cx + s * 0.34f, cy - s * 0.02f
                )
            }
            drawPath(wave, ink.copy(alpha = 0.85f), style = Stroke(width = s * 0.035f, cap = StrokeCap.Round))
            listOf(
                Offset(cx - s * 0.20f, cy - s * 0.10f),
                Offset(cx - s * 0.02f, cy + s * 0.04f),
                Offset(cx + s * 0.16f, cy + s * 0.06f)
            ).forEachIndexed { index, offset ->
                drawCircle(
                    color = if (index == 1) accent else ink,
                    radius = s * 0.06f,
                    center = offset
                )
            }
        }

        ArtScene.CLOTH -> {
            repeat(3) { index ->
                val offsetY = cy - s * 0.20f + index * s * 0.18f
                val wave = Path().apply {
                    moveTo(cx - s * 0.34f, offsetY)
                    quadraticBezierTo(cx - s * 0.10f, offsetY - s * 0.10f, cx + s * 0.06f, offsetY)
                    quadraticBezierTo(cx + s * 0.22f, offsetY + s * 0.10f, cx + s * 0.34f, offsetY)
                }
                drawPath(
                    wave,
                    if (index == 1) accent else ink.copy(alpha = 0.75f),
                    style = Stroke(width = s * 0.05f, cap = StrokeCap.Round)
                )
            }
        }

        ArtScene.NATURE -> {
            val leaf = Path().apply {
                moveTo(cx - s * 0.10f, cy + s * 0.28f)
                cubicTo(
                    cx - s * 0.32f, cy + s * 0.06f,
                    cx - s * 0.12f, cy - s * 0.28f,
                    cx + s * 0.22f, cy - s * 0.26f
                )
                cubicTo(
                    cx + s * 0.24f, cy + s * 0.02f,
                    cx + s * 0.10f, cy + s * 0.24f,
                    cx - s * 0.10f, cy + s * 0.28f
                )
                close()
            }
            drawPath(leaf, accent.copy(alpha = 0.92f))
            drawLine(
                color = palette.start.copy(alpha = 0.55f),
                start = Offset(cx - s * 0.09f, cy + s * 0.26f),
                end = Offset(cx + s * 0.18f, cy - s * 0.22f),
                strokeWidth = s * 0.028f,
                cap = StrokeCap.Round
            )
            repeat(3) { index ->
                val t = 0.25f + index * 0.2f
                drawLine(
                    color = palette.start.copy(alpha = 0.35f),
                    start = Offset(cx - s * 0.09f + s * 0.27f * t, cy + s * 0.26f - s * 0.48f * t),
                    end = Offset(cx - s * 0.09f + s * 0.27f * t + s * 0.10f, cy + s * 0.26f - s * 0.48f * t - s * 0.08f),
                    strokeWidth = s * 0.02f,
                    cap = StrokeCap.Round
                )
            }
        }

        ArtScene.TALK -> {
            drawRoundRect(
                color = ink.copy(alpha = 0.92f),
                topLeft = Offset(cx - s * 0.34f, cy - s * 0.28f),
                size = Size(s * 0.44f, s * 0.30f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.10f)
            )
            drawPath(
                Path().apply {
                    moveTo(cx - s * 0.20f, cy + s * 0.02f)
                    lineTo(cx - s * 0.16f, cy + s * 0.14f)
                    lineTo(cx - s * 0.08f, cy + s * 0.02f)
                    close()
                },
                ink.copy(alpha = 0.92f)
            )
            drawRoundRect(
                color = accent.copy(alpha = 0.95f),
                topLeft = Offset(cx - s * 0.02f, cy + s * 0.02f),
                size = Size(s * 0.38f, s * 0.26f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.09f)
            )
            drawPath(
                Path().apply {
                    moveTo(cx + s * 0.18f, cy + s * 0.28f)
                    lineTo(cx + s * 0.14f, cy + s * 0.38f)
                    lineTo(cx + s * 0.26f, cy + s * 0.28f)
                    close()
                },
                accent.copy(alpha = 0.95f)
            )
        }

        ArtScene.PUZZLE -> {
            val piece = s * 0.22f
            listOf(
                Offset(cx - piece * 1.02f, cy - piece * 1.02f),
                Offset(cx + piece * 0.02f, cy - piece * 1.02f),
                Offset(cx - piece * 1.02f, cy + piece * 0.02f),
                Offset(cx + piece * 0.02f, cy + piece * 0.02f)
            ).forEachIndexed { index, offset ->
                drawRoundRect(
                    color = if (index == 0 || index == 3) ink else ink.copy(alpha = 0.55f),
                    topLeft = offset,
                    size = Size(piece, piece),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.04f)
                )
            }
            drawCircle(accent, radius = piece * 0.30f, center = Offset(cx, cy))
        }

        ArtScene.SPROUT -> {
            drawRoundRect(
                color = accent.copy(alpha = 0.9f),
                topLeft = Offset(cx - s * 0.20f, cy + s * 0.10f),
                size = Size(s * 0.40f, s * 0.22f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.05f)
            )
            drawLine(
                color = ink,
                start = Offset(cx, cy + s * 0.10f),
                end = Offset(cx, cy - s * 0.18f),
                strokeWidth = s * 0.05f,
                cap = StrokeCap.Round
            )
            drawOval(
                color = ink,
                topLeft = Offset(cx - s * 0.26f, cy - s * 0.18f),
                size = Size(s * 0.26f, s * 0.16f)
            )
            drawOval(
                color = ink.copy(alpha = 0.85f),
                topLeft = Offset(cx + s * 0.00f, cy - s * 0.30f),
                size = Size(s * 0.26f, s * 0.16f)
            )
        }
    }
}
