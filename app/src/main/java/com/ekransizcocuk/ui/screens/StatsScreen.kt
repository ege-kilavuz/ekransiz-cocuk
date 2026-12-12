package com.ekransizcocuk.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ekransizcocuk.data.AfterMood
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Catalog
import com.ekransizcocuk.data.formatClock
import com.ekransizcocuk.notification.ReminderScheduler
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.ActivityHeatmap
import com.ekransizcocuk.ui.components.DailyMinutesChart
import com.ekransizcocuk.ui.components.DomainRadarChart
import com.ekransizcocuk.ui.components.EmptyCard
import com.ekransizcocuk.ui.components.GhostButton
import com.ekransizcocuk.ui.components.InfoCard
import com.ekransizcocuk.ui.components.PrimaryButton
import com.ekransizcocuk.ui.components.SectionTitle
import com.ekransizcocuk.ui.components.SelectChip
import com.ekransizcocuk.ui.components.Tag
import com.ekransizcocuk.ui.theme.LocalExtraColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsScreen(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val stats = vm.stats()

    val exportBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            output.write(vm.backupJson().toByteArray(Charsets.UTF_8))
                        } ?: error("Dosya açılamadı")
                    }
                }.isSuccess
                vm.showToast(if (ok) "Yedek dosyası kaydedildi 📤" else "Yedek kaydedilemedi")
            }
        }
    }

    val importBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)
                            ?.bufferedReader(Charsets.UTF_8)
                            ?.use { it.readText() }
                    }
                }.getOrNull()
                if (text.isNullOrBlank()) {
                    vm.showToast("Yedek dosyası okunamadı")
                } else {
                    vm.prepareRestore(text)
                }
            }
        }
    }

    val requestNotifications = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            vm.setRemindersEnabled(true)
            vm.showToast("Günlük hatırlatıcı açıldı 🔔")
        } else {
            vm.setRemindersEnabled(false)
            vm.showToast("Bildirim izni verilmedi; hatırlatıcı kapalı kaldı")
        }
    }

    fun enableReminders() {
        val needsRuntimePermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        when {
            needsRuntimePermission -> requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            !NotificationManagerCompat.from(context).areNotificationsEnabled() ->
                vm.showToast("Bildirimler sistem ayarlarından kapalı; izin verip tekrar deneyin")
            else -> {
                ReminderScheduler.ensureChannel(context)
                vm.setRemindersEnabled(true)
                vm.showToast("Günlük hatırlatıcı açıldı 🔔")
            }
        }
    }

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
            SectionTitle(
                text = "🧠 Öğrenen öneriler",
                trailing = "${vm.feedbackCount()} geri bildirim"
            )
            LearnedSuggestions(vm)
        }

        item {
            SectionTitle("Yedekleme", trailing = "JSON")
            InfoCard(
                title = "Verileriniz yalnızca bu cihazda",
                body = "Telefon değiştirmeden önce yedek alın: yaş grubu, favoriler, günlük " +
                    "kayıtları ve listeler tek dosyada saklanır. Cihazdan eklediğiniz kapak " +
                    "fotoğrafları yedeğe dahil değildir.",
                bg = extra.indigoBg,
                fg = extra.indigo,
                emoji = "🗂"
            )
            Spacer(Modifier.height(4.dp))
            PrimaryButton(
                text = "📤 Yedek dosyası oluştur",
                onClick = { exportBackup.launch(vm.backupFileName()) }
            )
            GhostButton(
                text = "📥 Yedekten geri yükle",
                onClick = {
                    vm.cancelRestore()
                    importBackup.launch(
                        arrayOf("application/json", "text/plain", "application/octet-stream")
                    )
                }
            )
            vm.restoreError?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        item {
            SectionTitle(
                "Günlük hatırlatıcı",
                trailing = if (vm.user.remindersEnabled) "Açık" else "Kapalı"
            )
            InfoCard(
                title = "Ekranı bırakmayı kolaylaştırın",
                body = "Her gün seçtiğiniz saatte bugünün ekransız oyununu hatırlatan tek bir " +
                    "bildirim gönderilir. Bildirimler reklam içermez; tercihinizi istediğiniz " +
                    "an kapatabilirsiniz.",
                bg = MaterialTheme.colorScheme.surfaceVariant,
                fg = MaterialTheme.colorScheme.onSurfaceVariant,
                emoji = "🔔"
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Günlük hatırlat",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (vm.user.remindersEnabled) {
                                "Saat ${"%02d".format(vm.user.reminderHour)}:00 · yalnızca cihazda"
                            } else {
                                "Kapalıyken hiçbir bildirim gönderilmez"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = vm.user.remindersEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                enableReminders()
                            } else {
                                vm.setRemindersEnabled(false)
                                vm.showToast("Hatırlatıcı kapatıldı")
                            }
                        }
                    )
                }
            }
            if (vm.user.remindersEnabled) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Hatırlatma saati",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(9, 12, 19, 21).forEach { hour ->
                        SelectChip(
                            label = "%02d:00".format(hour),
                            selected = vm.user.reminderHour == hour,
                            onClick = { vm.setReminderHour(hour) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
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

    val pending = vm.pendingRestore
    val pendingState = pending?.state
    if (pendingState != null) {
        AlertDialog(
            onDismissRequest = vm::cancelRestore,
            title = { Text("Yedek geri yüklensin mi?") },
            text = {
                Text(
                    "${pending.logCount} günlük kaydı ve ${pending.favoriteCount} favori " +
                        "mevcut kayıtların yerine geçecek. Cihazınızdaki kapak fotoğrafları korunur. " +
                        "Bu işlem geri alınamaz."
                )
            },
            confirmButton = {
                TextButton(onClick = vm::applyRestore) { Text("Geri yükle") }
            },
            dismissButton = {
                TextButton(onClick = vm::cancelRestore) { Text("Vazgeç") }
            }
        )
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

/** Ebeveyn geri bildirimlerinden öğrenilen önerileri gösterir. */
@Composable
private fun LearnedSuggestions(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    val suggestions = vm.learnedSuggestions()
    val insight = vm.learnedInsight

    InfoCard(
        title = if (vm.feedbackCount() == 0) "Henüz geri bildirim yok" else "Cihazınızda öğrenilenler",
        body = insight ?: "Etkinlik sonunda verdiğiniz kısa yanıtlar bu listeyi kişiselleştirir. " +
            "Hiçbir veri cihazdan çıkmaz.",
        bg = extra.successBg,
        fg = MaterialTheme.colorScheme.primary,
        emoji = "🧠"
    )

    if (suggestions.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        suggestions.forEach { suggestion ->
            val activity = suggestion.activity
            Surface(
                onClick = { vm.openActivity(activity.id) },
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
                    Text(activity.domain.emoji, fontSize = 24.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activity.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = suggestion.reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "›",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    } else if (vm.feedbackCount() > 0) {
        Spacer(Modifier.height(6.dp))
        EmptyCard("Bu yaş grubu için öneri bulunamadı.")
    }
}
