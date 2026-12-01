package com.ekransizcocuk.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.data.AfterMood
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Catalog
import com.ekransizcocuk.data.formatClock
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.ActivityHeatmap
import com.ekransizcocuk.ui.components.DailyMinutesChart
import com.ekransizcocuk.ui.components.DomainRadarChart
import com.ekransizcocuk.ui.components.EmptyCard
import com.ekransizcocuk.ui.components.GhostButton
import com.ekransizcocuk.ui.components.InfoCard
import com.ekransizcocuk.ui.components.SectionTitle
import com.ekransizcocuk.ui.components.Tag
import com.ekransizcocuk.ui.theme.LocalExtraColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsScreen(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    val context = LocalContext.current
    val stats = vm.stats()
    val weekCount = stats.weekLogs.size
    val weekPercent = ((weekCount * 100f) / 7f).roundToInt().coerceIn(0, 100)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPadding(bottom = 16)
    ) {
        item {
            SectionTitle("📊 Haftalık gelişim ve detoks karnesi", topPadding = 12)
            WeekRing(
                percent = weekPercent,
                label = "$weekCount/7",
                caption = "haftalık hedef"
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    title = "Kazanılan ekransız süre",
                    value = formatClock(stats.weekMinutes),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Tamamlanan etkinlik",
                    value = "$weekCount",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    title = "Toplam puan",
                    value = "${stats.totalPoints}",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "En uzun seri",
                    value = "${stats.bestStreak} gün",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionTitle("Gelişim haritası", trailing = "Bu hafta")
            DomainRadarChart(
                counts = stats.domainCounts,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                    .padding(14.dp)
            )
        }

        item {
            SectionTitle("Oyun takvimi", trailing = "Son 8 hafta")
            ActivityHeatmap(
                counts = stats.heatmapCounts,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                    .padding(14.dp)
            )
        }

        item {
            SectionTitle("Günlük ekransız süre", trailing = "dakika")
            DailyMinutesChart(
                minutes = stats.dailyMinutes,
                labels = (6 downTo 0).map { vm.shortDayLabel(vm.today - it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                    .padding(14.dp)
            )
        }

        item {
            SectionTitle("Desteklenen gelişim dağılımı")
            if (weekCount == 0) {
                EmptyCard(
                    "Bu hafta henüz kayıt yok. Bir oyun oynayıp günlüğe kaydedince " +
                        "karneniz burada oluşur."
                )
            } else {
                Domain.entries.forEach { domain ->
                    val count = stats.domainCounts[domain] ?: 0
                    val percent = ((count * 100f) / weekCount).roundToInt()
                    Column(modifier = Modifier.padding(bottom = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${domain.emoji} ${domain.label}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "%$percent ($count oyun)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .background(
                                    MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(6.dp)
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(percent / 100f)
                                    .height(12.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary,
                                                extra.indigo
                                            )
                                        ),
                                        RoundedCornerShape(6.dp)
                                    )
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionTitle("Ebeveyn motivasyon rozetleri")
            val badges = listOf(
                Triple("🛡", "Ekran Savar" to "3 gün üst üste", stats.bestStreak >= 3),
                Triple("💞", "Güvenli Bağ" to "5 ipucu uygulandı", stats.processPraiseCount >= 5),
                Triple("🧘", "Sakin Liman" to "3 öfke regülasyonu", stats.allCalmCount >= 3)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                badges.forEach { (emoji, text, unlocked) ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (unlocked) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = emoji,
                                fontSize = 26.sp,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                            Text(
                                text = text.first,
                                style = MaterialTheme.typography.labelMedium,
                                textAlign = TextAlign.Center,
                                color = if (unlocked) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = text.second + if (unlocked) "" else " (kilitli)",
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (weekCount > 0) {
            item {
                Spacer(Modifier.height(14.dp))
                InfoCard(
                    title = "Haftalık geri bildirim",
                    body = if (stats.calmCount > 0) {
                        "Bu hafta çocuğunuzun hırçın olduğu ${stats.calmCount} anda ekran yerine " +
                            "duyusal oyun seçerek özdüzenleme becerisine katkı sağladınız!"
                    } else {
                        "Bu hafta $weekCount ekransız oyunla çocuğunuzu " +
                            "${formatClock(stats.weekMinutes)} ekrandan uzak tuttunuz. " +
                            "Harika gidiyorsunuz!"
                    },
                    bg = extra.indigoBg,
                    fg = extra.indigo,
                    emoji = "📈"
                )
            }
        }

        if (stats.weekValueCounts.isNotEmpty()) {
            item {
                SectionTitle("Bu haftanın kök değerleri")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    stats.weekValueCounts.forEach { (value, count) ->
                        Tag(
                            text = "🌟 $value ×$count",
                            bg = MaterialTheme.colorScheme.surface,
                            fg = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (stats.todayLogs.isNotEmpty()) {
            item { SectionTitle("Son etkinlikler") }
            items(stats.todayLogs.size) { index ->
                val entry = stats.todayLogs[index]
                val activity = vm.findActivity(entry.activityId)
                val mood = AfterMood.fromKey(entry.moodAfter)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(mood?.emoji ?: "🙂", fontSize = 24.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activity?.title ?: "Etkinlik",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${vm.formatDate(entry.day)} · ${entry.minutes} dk tasarruf",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = entry.domain.emoji,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(14.dp))
            GhostButton(
                text = if (vm.showCsv) "Veri tablosunu gizle"
                else "📤 Pilot uygulama için verileri göster (CSV)",
                onClick = vm::toggleCsv
            )
            if (vm.showCsv) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = vm.csvData(),
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
                GhostButton(
                    text = "📋 CSV'yi kopyala",
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                            as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("EkransızÇocuk CSV", vm.csvData()))
                        vm.showToast("CSV kopyalandı")
                    }
                )
                Text(
                    text = "Metni seçip kopyalayarak tablo programına yapıştırabilirsiniz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Spacer(Modifier.height(10.dp))
            GhostButton(
                text = if (vm.resetArmed) "Emin misiniz? Silmek için tekrar dokunun"
                else "Tüm kayıtları sil",
                onClick = vm::requestReset
            )
            Text(
                text = "Veriler yalnızca bu cihazda saklanır; sunucuya gönderilmez.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WeekRing(percent: Int, label: String, caption: String) {
    val extra = LocalExtraColors.current
    val trackColor = MaterialTheme.colorScheme.outline
    val startColor = MaterialTheme.colorScheme.primary
    val endColor = extra.indigo

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(140.dp)) {
            val stroke = 14.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(startColor, endColor, startColor)),
                startAngle = -90f,
                sweepAngle = 360f * (percent / 100f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "%$percent",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
