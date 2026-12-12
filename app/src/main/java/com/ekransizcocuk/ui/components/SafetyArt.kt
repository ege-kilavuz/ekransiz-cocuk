package com.ekransizcocuk.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ekransizcocuk.ui.theme.LocalExtraColors

/** Güvenlik rehberi görsellerinin konusu. */
enum class SafetyScene { HOME, SMALL_PART, WATER, TOY, CHECK, SUPERVISION }

/** Rehber kimliğine karşılık gelen çizim. */
fun safetySceneFor(guideId: String): SafetyScene = when (guideId) {
    "ev" -> SafetyScene.HOME
    "kucuk-parca" -> SafetyScene.SMALL_PART
    "su" -> SafetyScene.WATER
    "oyuncak" -> SafetyScene.TOY
    "kesif" -> SafetyScene.CHECK
    else -> SafetyScene.SUPERVISION
}

private val Cream = Color(0xFFF7F4EA)
private val JarBrown = Color(0xFFC9A17B)
private val JarShadow = Color(0xFFA97C52)
private val Wood = Color(0xFFE6D6BE)
private val SoftRed = Color(0xFFC05B4D)
private val SoftBlue = Color(0xFF4E8FA8)
private val SoftAmber = Color(0xFFE0A33E)

/**
 * Güvenlik maddesinin üst görseli.
 *
 * Fotoğraf gerektirmez; cihazda Canvas ile çizilir. Böylece rehber çevrimdışı
 * çalışır ve ekran okuyucular için metin karşılığı başlıkta kalır.
 */
@Composable
fun SafetyIllustration(guideId: String, modifier: Modifier = Modifier) {
    val scene = safetySceneFor(guideId)
    val colors = MaterialTheme.colorScheme
    val extra = LocalExtraColors.current
    val dark = isSystemInDarkTheme()
    val background = if (dark) extra.successBg else Cream
    val tint = if (dark) colors.primary else Color(0xFF2C6F63)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(background)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawSafetyScene(scene = scene, tint = tint)
        }
    }
}

/**
 * Liste satırlarındaki küçük, tek renkli simge.
 * Emoji yerine çizildiği için tüm cihazlarda aynı görünür.
 */
@Composable
fun SafetyGlyph(guideId: String, modifier: Modifier = Modifier) {
    val scene = safetySceneFor(guideId)
    val tint = MaterialTheme.colorScheme.primary
    Canvas(modifier) { drawSafetyGlyph(scene, tint) }
}

// ------------------------------------------------------------- büyük çizim

private fun DrawScope.drawSafetyScene(scene: SafetyScene, tint: Color) {
    val w = size.width
    val h = size.height
    fun x(f: Float) = w * f
    fun y(f: Float) = h * f

    when (scene) {
        SafetyScene.HOME -> {
            // zemin çizgisi
            drawLine(Wood, Offset(x(0.05f), y(0.84f)), Offset(x(0.95f), y(0.84f)), h * 0.012f)

            // yuvarlatılmış masa (sivri köşe koruması vurgulu)
            drawRoundRect(
                color = Wood,
                topLeft = Offset(x(0.14f), y(0.52f)),
                size = Size(x(0.34f), y(0.24f)),
                cornerRadius = CornerRadius(h * 0.06f)
            )
            drawRoundRect(
                color = JarShadow.copy(alpha = 0.35f),
                topLeft = Offset(x(0.14f), y(0.72f)),
                size = Size(x(0.04f), y(0.12f)),
                cornerRadius = CornerRadius(h * 0.015f)
            )
            drawRoundRect(
                color = JarShadow.copy(alpha = 0.35f),
                topLeft = Offset(x(0.44f), y(0.72f)),
                size = Size(x(0.04f), y(0.12f)),
                cornerRadius = CornerRadius(h * 0.015f)
            )
            drawRoundRect(
                color = SoftAmber.copy(alpha = 0.75f),
                topLeft = Offset(x(0.43f), y(0.50f)),
                size = Size(x(0.07f), y(0.05f)),
                cornerRadius = CornerRadius(h * 0.02f)
            )

            // priz + kapak
            drawRoundRect(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(x(0.68f), y(0.30f)),
                size = Size(x(0.14f), y(0.19f)),
                cornerRadius = CornerRadius(h * 0.02f)
            )
            drawCircle(tint, radius = h * 0.012f, center = Offset(x(0.72f), y(0.38f)))
            drawCircle(tint, radius = h * 0.012f, center = Offset(x(0.78f), y(0.38f)))
            drawRoundRect(
                color = tint.copy(alpha = 0.20f),
                topLeft = Offset(x(0.68f), y(0.30f)),
                size = Size(x(0.14f), y(0.19f)),
                cornerRadius = CornerRadius(h * 0.02f),
                style = Stroke(width = h * 0.01f)
            )

            // prizden inen kablo
            val cable = Path().apply {
                moveTo(x(0.75f), y(0.49f))
                cubicTo(x(0.75f), y(0.62f), x(0.86f), y(0.60f), x(0.86f), y(0.78f))
            }
            drawPath(cable, tint.copy(alpha = 0.55f), style = Stroke(width = h * 0.012f, cap = StrokeCap.Round))

            // yerdeki küçük top
            drawCircle(SoftAmber, radius = h * 0.045f, center = Offset(x(0.60f), y(0.78f)))
        }

        SafetyScene.SMALL_PART -> {
            // kavanoz gövdesi
            drawRoundRect(
                color = JarBrown,
                topLeft = Offset(x(0.38f), y(0.40f)),
                size = Size(x(0.24f), y(0.40f)),
                cornerRadius = CornerRadius(h * 0.04f)
            )
            // ağız ve taban
            drawOval(
                color = JarShadow,
                topLeft = Offset(x(0.38f), y(0.365f)),
                size = Size(x(0.24f), y(0.07f))
            )
            drawOval(
                color = Color(0xFF8A6242).copy(alpha = 0.35f),
                topLeft = Offset(x(0.48f), y(0.755f)),
                size = Size(x(0.04f), y(0.05f))
            )
            // iç boşluk
            drawOval(
                color = Cream,
                topLeft = Offset(x(0.405f), y(0.385f)),
                size = Size(x(0.19f), y(0.045f))
            )

            // düşen küçük parça
            drawCircle(SoftRed, radius = h * 0.032f, center = Offset(x(0.50f), y(0.255f)))
            val fall = Path().apply {
                moveTo(x(0.50f), y(0.31f))
                lineTo(x(0.50f), y(0.35f))
            }
            drawPath(fall, SoftRed.copy(alpha = 0.65f), style = Stroke(width = h * 0.012f, cap = StrokeCap.Round))

            // kırmızı yasak işareti
            drawCircle(
                color = SoftRed,
                radius = h * 0.055f,
                center = Offset(x(0.76f), y(0.28f)),
                style = Stroke(width = h * 0.014f)
            )
            drawLine(
                SoftRed,
                Offset(x(0.735f), y(0.255f)),
                Offset(x(0.785f), y(0.305f)),
                h * 0.014f,
                StrokeCap.Round
            )
            drawLine(
                SoftRed,
                Offset(x(0.785f), y(0.255f)),
                Offset(x(0.735f), y(0.305f)),
                h * 0.014f,
                StrokeCap.Round
            )

            // zemin
            drawLine(Wood, Offset(x(0.30f), y(0.84f)), Offset(x(0.70f), y(0.84f)), h * 0.012f)
        }

        SafetyScene.WATER -> {
            // masa
            drawLine(Wood, Offset(x(0.08f), y(0.82f)), Offset(x(0.92f), y(0.82f)), h * 0.014f)

            // kase
            drawOval(
                color = Color.White.copy(alpha = 0.9f),
                topLeft = Offset(x(0.31f), y(0.48f)),
                size = Size(x(0.38f), y(0.28f))
            )
            drawOval(
                color = SoftBlue.copy(alpha = 0.55f),
                topLeft = Offset(x(0.345f), y(0.505f)),
                size = Size(x(0.31f), y(0.19f))
            )
            drawArc(
                color = tint.copy(alpha = 0.55f),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(x(0.33f), y(0.49f)),
                size = Size(x(0.34f), y(0.25f)),
                style = Stroke(width = h * 0.012f)
            )

            // damlalar
            droplet(x(0.50f), y(0.20f), h * 0.05f, SoftBlue)
            droplet(x(0.39f), y(0.28f), h * 0.035f, SoftBlue.copy(alpha = 0.75f))
            droplet(x(0.61f), y(0.28f), h * 0.035f, SoftBlue.copy(alpha = 0.75f))

            // uyarı noktası
            drawCircle(
                color = SoftRed,
                radius = h * 0.038f,
                center = Offset(x(0.76f), y(0.22f)),
                style = Stroke(width = h * 0.012f)
            )
            drawLine(SoftRed, Offset(x(0.76f), y(0.20f)), Offset(x(0.76f), y(0.235f)), h * 0.011f, StrokeCap.Round)
            drawCircle(SoftRed, radius = h * 0.005f, center = Offset(x(0.76f), y(0.25f)))
        }

        SafetyScene.TOY -> {
            drawLine(Wood, Offset(x(0.10f), y(0.84f)), Offset(x(0.90f), y(0.84f)), h * 0.014f)

            // küpler
            drawRoundRect(
                color = tint.copy(alpha = 0.85f),
                topLeft = Offset(x(0.26f), y(0.56f)),
                size = Size(x(0.16f), y(0.16f)),
                cornerRadius = CornerRadius(h * 0.02f)
            )
            drawRoundRect(
                color = SoftAmber,
                topLeft = Offset(x(0.43f), y(0.58f)),
                size = Size(x(0.14f), y(0.14f)),
                cornerRadius = CornerRadius(h * 0.02f)
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(x(0.32f), y(0.42f)),
                size = Size(x(0.14f), y(0.14f)),
                cornerRadius = CornerRadius(h * 0.02f)
            )
            drawRoundRect(
                color = tint.copy(alpha = 0.35f),
                topLeft = Offset(x(0.32f), y(0.42f)),
                size = Size(x(0.14f), y(0.14f)),
                cornerRadius = CornerRadius(h * 0.02f),
                style = Stroke(width = h * 0.008f)
            )

            // top
            drawCircle(SoftRed.copy(alpha = 0.9f), radius = h * 0.07f, center = Offset(x(0.68f), y(0.68f)))
            drawArc(
                color = Color.White.copy(alpha = 0.85f),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(x(0.615f), y(0.615f)),
                size = Size(x(0.13f), y(0.13f)),
                style = Stroke(width = h * 0.012f)
            )
        }

        SafetyScene.CHECK -> {
            // pano
            drawRoundRect(
                color = Color.White.copy(alpha = 0.92f),
                topLeft = Offset(x(0.30f), y(0.20f)),
                size = Size(x(0.40f), y(0.62f)),
                cornerRadius = CornerRadius(h * 0.04f)
            )
            drawRoundRect(
                color = tint.copy(alpha = 0.55f),
                topLeft = Offset(x(0.30f), y(0.20f)),
                size = Size(x(0.40f), y(0.62f)),
                cornerRadius = CornerRadius(h * 0.04f),
                style = Stroke(width = h * 0.01f)
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(x(0.44f), y(0.165f)),
                size = Size(x(0.12f), y(0.075f)),
                cornerRadius = CornerRadius(h * 0.02f)
            )

            // tamamlanmış satırlar
            val rows = listOf(0.33f, 0.47f, 0.61f)
            rows.forEach { top ->
                drawRoundRect(
                    color = tint.copy(alpha = 0.16f),
                    topLeft = Offset(x(0.37f), y(top)),
                    size = Size(x(0.055f), y(0.055f)),
                    cornerRadius = CornerRadius(h * 0.012f)
                )
                val check = Path().apply {
                    moveTo(x(0.381f), y(top + 0.029f))
                    lineTo(x(0.392f), y(top + 0.041f))
                    lineTo(x(0.414f), y(top + 0.013f))
                }
                drawPath(check, tint, style = Stroke(width = h * 0.012f, cap = StrokeCap.Round))
                drawRoundRect(
                    color = tint.copy(alpha = 0.35f),
                    topLeft = Offset(x(0.46f), y(top + 0.017f)),
                    size = Size(x(0.17f), y(0.018f)),
                    cornerRadius = CornerRadius(h * 0.01f)
                )
            }

            // büyük onay
            drawCircle(tint, radius = h * 0.065f, center = Offset(x(0.72f), y(0.74f)))
            val bigCheck = Path().apply {
                moveTo(x(0.693f), y(0.742f))
                lineTo(x(0.713f), y(0.765f))
                lineTo(x(0.750f), y(0.716f))
            }
            drawPath(bigCheck, Color.White, style = Stroke(width = h * 0.016f, cap = StrokeCap.Round))
        }

        SafetyScene.SUPERVISION -> {
            drawLine(Wood, Offset(x(0.10f), y(0.86f)), Offset(x(0.90f), y(0.86f)), h * 0.014f)

            // yetişkin
            drawCircle(tint.copy(alpha = 0.85f), radius = h * 0.075f, center = Offset(x(0.36f), y(0.34f)))
            drawRoundRect(
                color = tint.copy(alpha = 0.85f),
                topLeft = Offset(x(0.28f), y(0.43f)),
                size = Size(x(0.16f), y(0.30f)),
                cornerRadius = CornerRadius(h * 0.07f)
            )

            // çocuk
            drawCircle(SoftAmber, radius = h * 0.055f, center = Offset(x(0.62f), y(0.46f)))
            drawRoundRect(
                color = SoftAmber.copy(alpha = 0.85f),
                topLeft = Offset(x(0.56f), y(0.53f)),
                size = Size(x(0.12f), y(0.22f)),
                cornerRadius = CornerRadius(h * 0.05f)
            )

            // gözetim gözü
            val eye = Path().apply {
                moveTo(x(0.36f), y(0.17f))
                quadraticTo(x(0.50f), y(0.06f), x(0.64f), y(0.17f))
                quadraticTo(x(0.50f), y(0.28f), x(0.36f), y(0.17f))
                close()
            }
            drawPath(eye, Color.White.copy(alpha = 0.9f))
            drawPath(eye, tint.copy(alpha = 0.6f), style = Stroke(width = h * 0.012f))
            drawCircle(tint, radius = h * 0.035f, center = Offset(x(0.50f), y(0.17f)))
            drawCircle(Color.White, radius = h * 0.012f, center = Offset(x(0.51f), y(0.16f)))
        }
    }
}

private fun DrawScope.droplet(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx, cy - r)
        cubicTo(cx + r * 0.95f, cy + r * 0.1f, cx + r * 0.75f, cy + r, cx, cy + r)
        cubicTo(cx - r * 0.75f, cy + r, cx - r * 0.95f, cy + r * 0.1f, cx, cy - r)
        close()
    }
    drawPath(path, color)
}

// ------------------------------------------------------------- küçük simge

private fun DrawScope.drawSafetyGlyph(scene: SafetyScene, tint: Color) {
    val s = size.minDimension
    val stroke = Stroke(width = s * 0.085f, cap = StrokeCap.Round)

    when (scene) {
        SafetyScene.HOME -> {
            val roof = Path().apply {
                moveTo(s * 0.12f, s * 0.46f)
                lineTo(s * 0.50f, s * 0.16f)
                lineTo(s * 0.88f, s * 0.46f)
            }
            drawPath(roof, tint, style = stroke)
            drawRoundRect(
                color = tint,
                topLeft = Offset(s * 0.24f, s * 0.46f),
                size = Size(s * 0.52f, s * 0.40f),
                cornerRadius = CornerRadius(s * 0.10f),
                style = stroke
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(s * 0.43f, s * 0.63f),
                size = Size(s * 0.14f, s * 0.23f),
                cornerRadius = CornerRadius(s * 0.03f)
            )
        }

        SafetyScene.SMALL_PART -> {
            drawCircle(
                color = tint,
                radius = s * 0.27f,
                center = Offset(s * 0.44f, s * 0.42f),
                style = stroke
            )
            drawLine(tint, Offset(s * 0.64f, s * 0.62f), Offset(s * 0.84f, s * 0.82f), s * 0.10f, StrokeCap.Round)
            drawCircle(tint, radius = s * 0.07f, center = Offset(s * 0.44f, s * 0.42f))
        }

        SafetyScene.WATER -> {
            droplet(s * 0.50f, s * 0.44f, s * 0.30f, tint)
            drawArc(
                color = tint.copy(alpha = 0.55f),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(s * 0.20f, s * 0.62f),
                size = Size(s * 0.60f, s * 0.22f),
                style = Stroke(width = s * 0.07f)
            )
        }

        SafetyScene.TOY -> {
            drawRoundRect(
                color = tint,
                topLeft = Offset(s * 0.14f, s * 0.50f),
                size = Size(s * 0.34f, s * 0.34f),
                cornerRadius = CornerRadius(s * 0.06f),
                style = stroke
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(s * 0.46f, s * 0.24f),
                size = Size(s * 0.32f, s * 0.32f),
                cornerRadius = CornerRadius(s * 0.06f),
                style = stroke
            )
            drawCircle(tint, radius = s * 0.035f, center = Offset(s * 0.31f, s * 0.67f))
        }

        SafetyScene.CHECK -> {
            drawRoundRect(
                color = tint,
                topLeft = Offset(s * 0.22f, s * 0.15f),
                size = Size(s * 0.56f, s * 0.72f),
                cornerRadius = CornerRadius(s * 0.08f),
                style = stroke
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(s * 0.40f, s * 0.10f),
                size = Size(s * 0.20f, s * 0.12f),
                cornerRadius = CornerRadius(s * 0.04f)
            )
            val check = Path().apply {
                moveTo(s * 0.33f, s * 0.52f)
                lineTo(s * 0.44f, s * 0.63f)
                lineTo(s * 0.67f, s * 0.36f)
            }
            drawPath(check, tint, style = stroke)
        }

        SafetyScene.SUPERVISION -> {
            drawCircle(tint, radius = s * 0.13f, center = Offset(s * 0.36f, s * 0.36f), style = stroke)
            drawArc(
                color = tint,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(s * 0.16f, s * 0.46f),
                size = Size(s * 0.40f, s * 0.36f),
                style = stroke
            )
            drawCircle(tint.copy(alpha = 0.6f), radius = s * 0.09f, center = Offset(s * 0.68f, s * 0.46f), style = stroke)
            drawArc(
                color = tint.copy(alpha = 0.6f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(s * 0.54f, s * 0.54f),
                size = Size(s * 0.28f, s * 0.24f),
                style = stroke
            )
        }
    }
}
