package com.ekransizcocuk.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.ui.theme.LocalExtraColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Üç gelişim alanının haftalık dağılımını gösteren radar grafiği. */
@Composable
fun DomainRadarChart(
    counts: Map<Domain, Int>,
    modifier: Modifier = Modifier
) {
    val extra = LocalExtraColors.current
    val colors = MaterialTheme.colorScheme
    val values = Domain.entries.map { counts[it] ?: 0 }
    val max = (values.maxOrNull() ?: 0).coerceAtLeast(1)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            val radius = min(size.width, size.height) * 0.34f
            val center = Offset(size.width / 2f, size.height / 2f)
            val angleStep = (2 * PI / 3).toFloat()

            fun point(index: Int, factor: Float): Offset {
                val angle = (-PI / 2 + angleStep * index).toFloat()
                return Offset(
                    center.x + cos(angle) * radius * factor,
                    center.y + sin(angle) * radius * factor
                )
            }

            // eş merkezli üçgenler
            listOf(1f, 0.66f, 0.33f).forEach { factor ->
                val path = Path().apply {
                    val p0 = point(0, factor); moveTo(p0.x, p0.y)
                    val p1 = point(1, factor); lineTo(p1.x, p1.y)
                    val p2 = point(2, factor); lineTo(p2.x, p2.y)
                    close()
                }
                drawPath(path, colors.outline.copy(alpha = 0.55f), style = Stroke(width = 1.5.dp.toPx()))
            }

            // eksen çizgileri
            repeat(3) { index ->
                drawLine(
                    color = colors.outline,
                    start = center,
                    end = point(index, 1f),
                    strokeWidth = 1.5.dp.toPx()
                )
            }

            // veri poligonu
            val factors = values.map { it.toFloat() / max }
            val dataPath = Path().apply {
                val p0 = point(0, factors[0].coerceAtLeast(0.06f)); moveTo(p0.x, p0.y)
                val p1 = point(1, factors[1].coerceAtLeast(0.06f)); lineTo(p1.x, p1.y)
                val p2 = point(2, factors[2].coerceAtLeast(0.06f)); lineTo(p2.x, p2.y)
                close()
            }
            drawPath(dataPath, colors.primary.copy(alpha = 0.24f))
            drawPath(dataPath, colors.primary, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))

            values.forEachIndexed { index, value ->
                if (value > 0) {
                    drawCircle(
                        color = colors.primary,
                        radius = 4.dp.toPx(),
                        center = point(index, value.toFloat() / max)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Domain.entries.forEach { domain ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(domainColor(domain), RoundedCornerShape(50))
                    )
                    Text(
                        text = " ${domain.short} ${counts[domain] ?: 0}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Text(
            text = "Haftanın oyunları gelişim alanlarına göre dengeleniyor.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "İpucu: ${weakestDomainHint(counts)}",
            style = MaterialTheme.typography.labelSmall,
            color = extra.indigo,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun weakestDomainHint(counts: Map<Domain, Int>): String {
    if (counts.values.sum() == 0) return "İlk oyunu kaydedince bu grafik dolmaya başlar."
    val weakest = Domain.entries.minByOrNull { counts[it] ?: 0 } ?: return ""
    return "${weakest.short} alanı bu hafta daha az çalışılmış; ${weakest.emoji} bir etkinlik ekleyin."
}

@Composable
private fun domainColor(domain: Domain): Color {
    val extra = LocalExtraColors.current
    return when (domain) {
        Domain.MOTOR -> extra.motorFg
        Domain.DIL -> extra.dilFg
        Domain.BIL -> extra.bilFg
    }
}

/** Son 8 haftanın oyun yoğunluğunu gösteren ısı haritası. */
@Composable
fun ActivityHeatmap(
    counts: List<Int>,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val cells = counts.takeLast(56)
    val max = (cells.maxOrNull() ?: 0).coerceAtLeast(1)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
        ) {
            val columns = 8
            val rows = 7
            val gap = 3.dp.toPx()
            val cellW = (size.width - gap * (columns - 1)) / columns
            val cellH = (size.height - gap * (rows - 1)) / rows
            val radius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())

            for (index in 0 until columns * rows) {
                val column = index / rows
                val row = index % rows
                val value = cells.getOrElse(index) { 0 }
                val intensity = value.toFloat() / max
                val color = when {
                    value == 0 -> colors.outline.copy(alpha = 0.35f)
                    intensity < 0.34f -> colors.primary.copy(alpha = 0.35f)
                    intensity < 0.67f -> colors.primary.copy(alpha = 0.62f)
                    else -> colors.primary
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(column * (cellW + gap), row * (cellH + gap)),
                    size = Size(cellW, cellH),
                    cornerRadius = radius
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "8 hafta önce",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
            Text(
                text = "az  ▢▢▣▣  çok",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
            Text(
                text = "bugün",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

/** Son 7 günün ekransız dakikalarını gösteren sütun grafiği. */
@Composable
fun DailyMinutesChart(
    minutes: List<Int>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val values = minutes.takeLast(7)
    val max = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    val extra = LocalExtraColors.current

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            values.forEachIndexed { index, value ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (value > 0) "$value" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((4 + (value.toFloat() / max) * 78).dp)
                            .background(
                                if (value > 0) {
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        listOf(colors.primary, extra.indigo)
                                    )
                                } else {
                                    androidx.compose.ui.graphics.SolidColor(colors.outline.copy(alpha = 0.45f))
                                },
                                RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                            )
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            labels.takeLast(7).forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontSize = 10.sp
                )
            }
        }
    }
}
