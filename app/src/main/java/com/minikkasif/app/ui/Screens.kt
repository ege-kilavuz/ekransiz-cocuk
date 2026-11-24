package com.minikkasif.app.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minikkasif.app.data.ActivityItem
import com.minikkasif.app.data.AppState
import com.minikkasif.app.data.Category
import com.minikkasif.app.data.Content
import com.minikkasif.app.data.DateUtils
import com.minikkasif.app.data.MissionStatus
import com.minikkasif.app.data.Progression
import com.minikkasif.app.data.Rules
import com.minikkasif.app.data.ThemeId

// ==================================================================== PANEL

@Composable
fun PanelScreen(
    state: AppState,
    remainingMillis: Long,
    onStartTimer: (Int) -> Unit,
    onCancelTimer: () -> Unit,
    onOpenActivity: (String) -> Unit,
    onOpenActivities: () -> Unit,
    onOpenProfiles: () -> Unit,
    onRoutine: (String, Boolean) -> Unit
) {
    val profile = state.activeProfile
    val today = DateUtils.todayKey()
    val day = Progression.today(profile, today)
    val streak = Progression.streak(profile, today)
    val timer = state.timer
    val timerRunning = timer != null && timer.endAt > System.currentTimeMillis()
    val goal = state.goalMinutes.coerceAtLeast(1)
    val percent = ((day.timerMinutes * 100) / goal).coerceIn(0, 100)
    val left = (goal - day.timerMinutes).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarBubble(profile.avatar, profile.avatarColor, 54.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Bugünkü özet",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        profile.name.ifBlank { "Çocuğunuz" },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                    Text(
                        "${DateUtils.weekdayLabel(today)} · ${DateUtils.shortDate(today)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
                TextButton(onClick = onOpenProfiles) {
                    Text("Değiştir", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("${day.timerMinutes}", "dk ekransız", Modifier.weight(1f))
                StatPill("${day.activities.size}", "etkinlik", Modifier.weight(1f))
                StatPill("%$percent", "hedef", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            ThinProgress(if (goal <= 0) 0f else day.timerMinutes.toFloat() / goal)
            Spacer(Modifier.height(5.dp))
            Text(
                if (left == 0) "Günlük hedef tamamlandı 🎯"
                else "Günlük hedefe $left dk kaldı",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }

        AppCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Bu hafta", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        "$streak gün üst üste · bugün ${day.timerMinutes} dk",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
                TagChip("📅 $streak gün", gold = streak > 0)
            }
            Spacer(Modifier.height(10.dp))
            WeekStrip(
                days = DateUtils.lastDays(7),
                today = today,
                hasProgress = { Progression.dayHasProgress(profile, it) }
            )
        }

        AppCard {
            SectionHeader(title = "Ekransız süre")
            if (timerRunning) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⏳", fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            DateUtils.formatClock(remainingMillis),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "${timer?.minutes ?: 0} dakikalık süre devam ediyor",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                    }
                    OutlinedButton(onClick = onCancelTimer) {
                        Text("İptal", fontSize = 11.sp)
                    }
                }
            } else {
                Text(
                    "Çocuğunuzun ekransız geçireceği süreyi başlatın. Süre bitince bildirim gelir.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Rules.timerChoices.forEach { minutes ->
                        Button(
                            onClick = { onStartTimer(minutes) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("$minutes dk", fontSize = 11.sp)
                        }
                    }
                }
                TextButton(onClick = { onStartTimer(10) }) {
                    Text("10 dakika hızlı başlat", fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Bugünkü hedef $goal dk · ${day.timerMinutes} dk tamamlandı",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (left == 0) "Hedef tamam" else "$left dk kaldı",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(4.dp))
            ThinProgress(if (goal <= 0) 0f else day.timerMinutes.toFloat() / goal)
        }

        AppCard {
            SectionHeader(
                title = "Bugün için öneriler",
                actionLabel = "Tümü",
                onAction = onOpenActivities
            )
            val suggestions = Progression.dailyMissions(today)
            if (suggestions.isEmpty()) {
                EmptyState("Bugün için öneri bulunamadı.")
            } else {
                suggestions.forEach { item ->
                    ActivityRow(
                        item = item,
                        status = Progression.status(profile, item.id, today),
                        onClick = { onOpenActivity(item.id) }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        AppCard {
            SectionHeader("Aile kuralları")
            Content.routines.forEach { routine ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(routine.label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            routine.description,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.routines[routine.id] == true,
                        onCheckedChange = { onRoutine(routine.id, it) }
                    )
                }
            }
        }

        AppCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
            Text(
                "Günün ipucu 💡",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.height(5.dp))
            Text(
                Content.tipForDay(today),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ==================================================================== ETKİNLİKLER

@Composable
fun ActivitiesScreen(
    state: AppState,
    onOpenActivity: (String) -> Unit
) {
    var category by remember { mutableStateOf<Category?>(null) }
    var minAge by remember { mutableStateOf(0) }
    val profile = state.activeProfile
    val today = DateUtils.todayKey()
    val activities = Content.activities.filter { item ->
        (category == null || item.category == category) &&
            (minAge == 0 || item.minAge <= minAge)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Etkinlik kütüphanesi",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            "${Content.activities.size} etkinlik · birlikte yapabileceğiniz ekransız fikirler",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ChoiceChip("Tümü", category == null) { category = null }
            Category.entries.forEach { item ->
                ChoiceChip(item.label, category == item) { category = item }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ChoiceChip("Tüm yaşlar", minAge == 0) { minAge = 0 }
            ChoiceChip("4 yaş ve üzeri", minAge == 4) { minAge = 4 }
            ChoiceChip("5 yaş ve üzeri", minAge == 5) { minAge = 5 }
        }
        if (activities.isEmpty()) {
            EmptyState("Bu filtreye uygun etkinlik yok.")
        } else {
            activities.forEach { item ->
                ActivityRow(
                    item = item,
                    status = Progression.status(profile, item.id, today),
                    onClick = { onOpenActivity(item.id) }
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ==================================================================== RAPOR

@Composable
fun ReportScreen(state: AppState) {
    val context = LocalContext.current
    var range by rememberSaveable { mutableStateOf(7) }
    val profile = state.activeProfile
    val report = Progression.report(profile, range)
    val totalMinutes = report.sumOf { it.minutes }
    val totalActivities = report.sumOf { it.activityCount }
    val activeDays = report.count { it.minutes > 0 || it.activityCount > 0 }
    val average = if (range > 0) totalMinutes / range else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("İlerleme raporu", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Ekransız süreler ve birlikte yapılan etkinlikler",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ChoiceChip("Son 7 gün", range == 7) { range = 7 }
            ChoiceChip("Son 30 gün", range == 30) { range = 30 }
        }

        AppCard {
            SectionHeader("Özet")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("$totalMinutes", "dk ekransız", Modifier.weight(1f))
                StatPill("$totalActivities", "etkinlik", Modifier.weight(1f))
                StatPill("$activeDays", "aktif gün", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Günlük ortalama $average dk · ${report.size} günlük dönem",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }

        AppCard {
            SectionHeader("Günlük dağılım")
            report.forEach { ReportRow(it) }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    val text = buildString {
                        appendLine("Ekransız Çocuk · ${if (range == 7) "Son 7 gün" else "Son 30 gün"}")
                        appendLine("Toplam ekransız süre: $totalMinutes dk")
                        appendLine("Toplam etkinlik: $totalActivities")
                        appendLine("Aktif gün: $activeDays")
                        appendLine("Günlük ortalama: $average dk")
                        if (profile.name.isNotBlank()) appendLine("Çocuk: ${profile.name}")
                    }
                    shareText(context, text.trim())
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Raporu paylaş", fontSize = 11.sp)
            }
        }

        AppCard {
            SectionHeader("Not")
            Text(
                "Bu rapor yalnızca bu cihazda tutulur. Veriler hiçbir sunucuya gönderilmez.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ==================================================================== REHBER

@Composable
fun GuideScreen() {
    var expanded by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Ebeveyn rehberi", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Ekran süresi ve birlikte zaman için pratik öneriler",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )

        AppCard {
            SectionHeader("Genel çerçeve")
            Content.screenTimeRows.forEach { (age, text) ->
                Row(modifier = Modifier.padding(vertical = 3.dp)) {
                    TagChip(age, gold = true)
                    Spacer(Modifier.width(8.dp))
                    Text(text, fontSize = 10.sp, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Bu bilgiler genel bilgilendirme amaçlıdır; çocuğunuzun ihtiyaçları için uzmana danışabilirsiniz.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.sp
            )
        }

        Content.guides.forEach { article ->
            GuideCard(
                article = article,
                expanded = expanded == article.id,
                onToggle = { expanded = if (expanded == article.id) "" else article.id }
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ==================================================================== NOTLAR

@Composable
fun NotesScreen(
    state: AppState,
    onPost: (String) -> Boolean,
    onDelete: (String) -> Boolean
) {
    var text by rememberSaveable { mutableStateOf("") }
    val posts = state.board.sortedByDescending { it.at }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Gözlem notları", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Çocuğunuzun ekran alışkanlıkları ve deneyimleriniz",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )

        AppCard {
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= Rules.MAX_POST) text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 80.dp),
                label = { Text("Gözlem notu") },
                placeholder = { Text("Örn. Bu hafta akşam yemeğinde telefonları sepete koyduk; akşamlar daha sakin geçti.") }
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${text.length} / ${Rules.MAX_POST}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { if (onPost(text)) text = "" },
                    enabled = text.isNotBlank()
                ) {
                    Text("Kaydet", fontSize = 11.sp)
                }
            }
        }

        if (posts.isEmpty()) {
            AppCard {
                Text(
                    "Henüz not yok. İlk gözleminizi ekleyin.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        } else {
            AppCard {
                posts.forEach { post ->
                    PostCard(
                        post = post,
                        canDelete = post.profileId == state.activeProfileId,
                        onDelete = { onDelete(post.id) }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ==================================================================== AYARLAR

@Composable
fun SettingsScreen(
    state: AppState,
    onTheme: (ThemeId) -> Unit,
    onFont: (Int) -> Unit,
    onSound: (Boolean) -> Unit,
    onContrast: (Boolean) -> Unit,
    onGoal: (Int) -> Unit,
    onRoutine: (String, Boolean) -> Unit,
    onOpenProfiles: () -> Unit,
    onSetPin: (String) -> Boolean,
    onClearPin: () -> Unit,
    onExport: () -> String,
    onImport: (String) -> Boolean,
    onMessage: (String) -> Unit,
    alarmSettingsAvailable: Boolean,
    onAlarmSettings: () -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var showBackup by remember { mutableStateOf(false) }
    var backupImportMode by remember { mutableStateOf(false) }
    var backupText by remember { mutableStateOf("") }

    val hasPin = !state.pinHash.isNullOrBlank() && !state.pinSalt.isNullOrBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AppCard {
            SectionHeader("Çocuk profilleri")
            Text(
                "${state.profiles.size} / ${Rules.MAX_PROFILES} profil · ${state.activeProfile.name.ifBlank { "İsimsiz" }} seçili",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = onOpenProfiles, modifier = Modifier.fillMaxWidth()) {
                Text("Profilleri yönet", fontSize = 11.sp)
            }
        }

        AppCard {
            SectionHeader("Görünüm")
            Text("Tema", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ThemeId.entries.forEach { theme ->
                    ThemeOption(
                        theme = theme,
                        selected = state.theme == theme,
                        onClick = { onTheme(theme) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Yazı boyutu · ${state.fontSize}",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
            Slider(
                value = state.fontSize.toFloat(),
                onValueChange = { onFont(it.toInt()) },
                valueRange = 13f..22f,
                steps = 8
            )
            ToggleRow(
                label = "Yüksek kontrast",
                description = "Yazıları ve kenarlıkları belirginleştirir.",
                checked = state.highContrast,
                onChange = onContrast
            )
        }

        AppCard {
            SectionHeader("Ekransız hedef")
            Text(
                "Günlük ekransız süre hedefi",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Rules.timerChoices.forEach { minutes ->
                    ChoiceChip(
                        text = "$minutes dk",
                        selected = state.goalMinutes == minutes,
                        onClick = { onGoal(minutes) }
                    )
                }
            }
        }

        AppCard {
            SectionHeader("Aile kuralları")
            Content.routines.forEach { routine ->
                ToggleRow(
                    label = routine.label,
                    description = routine.description,
                    checked = state.routines[routine.id] == true,
                    onChange = { onRoutine(routine.id, it) }
                )
            }
        }

        AppCard {
            SectionHeader("Bildirimler")
            ToggleRow(
                label = "Sesli bildirim",
                description = "Süre bitince sesli geri bildirim verir.",
                checked = state.soundEnabled,
                onChange = onSound
            )
            if (alarmSettingsAvailable) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Sürenin tam zamanında bitmesi için tam alarm iznini açabilirsiniz.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onAlarmSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("Tam alarm iznini aç", fontSize = 11.sp)
                }
            }
        }

        AppCard {
            SectionHeader("Güvenlik")
            Text(
                if (hasPin) {
                    "PIN etkin. Ayarlar açılırken PIN sorulur."
                } else {
                    "PIN yok. Ayarları korumak için 1-4 haneli bir PIN belirleyin."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { showPinDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (hasPin) "PIN'i değiştir" else "PIN belirle", fontSize = 10.sp)
                }
                if (hasPin) {
                    OutlinedButton(
                        onClick = {
                            onClearPin()
                            onMessage("PIN kaldırıldı.")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("PIN'i kaldır", fontSize = 10.sp)
                    }
                }
            }
        }

        AppCard {
            SectionHeader("Yedekleme")
            Text(
                "Yedekte PIN yer almaz. İçe aktarırken mevcut PIN korunur.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        backupText = onExport()
                        backupImportMode = false
                        showBackup = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Dışa aktar", fontSize = 10.sp)
                }
                OutlinedButton(
                    onClick = {
                        backupText = ""
                        backupImportMode = true
                        showBackup = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("İçe aktar", fontSize = 10.sp)
                }
            }
        }

        AppCard {
            SectionHeader("Hakkında")
            Text(
                "Ekransız Çocuk · Ebeveyn Paneli\n" +
                    "Sürüm 3.0 · paket com.minikkasif.app\n" +
                    "İnternet izni yok, reklam yok, veri cihazda kalır.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }

        Spacer(Modifier.height(16.dp))
    }

    if (showPinDialog) {
        PinDialog(
            title = if (hasPin) "PIN'i değiştir" else "PIN belirle",
            description = "1-4 haneli bir PIN girin. Bu PIN yalnızca bu cihazda saklanır.",
            confirmLabel = "Kaydet",
            errorText = "1-4 haneli bir PIN girin.",
            onDismiss = { showPinDialog = false },
            onSubmit = { pin ->
                val ok = onSetPin(pin)
                if (ok) onMessage("PIN kaydedildi. 🔒")
                ok
            }
        )
    }

    if (showBackup) {
        BackupDialog(
            initialText = backupText,
            importMode = backupImportMode,
            onDismiss = { showBackup = false },
            onImport = onImport,
            onMessage = onMessage
        )
    }
}

// ==================================================================== DİYALOGLAR

@Composable
fun ActivityDetailDialog(
    item: ActivityItem,
    status: MissionStatus,
    onDismiss: () -> Unit,
    onComplete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.emoji, fontSize = 26.sp)
                Spacer(Modifier.width(8.dp))
                Text(item.name, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    TagChip(item.category.label)
                    TagChip(item.time)
                    TagChip(item.age)
                }
                Spacer(Modifier.height(10.dp))
                Text(item.desc, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Kazanım: ${item.benefit}",
                        modifier = Modifier.padding(9.dp),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Malzemeler", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                item.materials.forEach { material ->
                    Text(
                        "· $material",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("Adımlar", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(5.dp))
                item.steps.forEachIndexed { index, step ->
                    NumberedStep(index, step)
                    Spacer(Modifier.height(5.dp))
                }
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "💡 ${item.tip}",
                        modifier = Modifier.padding(9.dp),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                if (status == MissionStatus.DONE) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Bu etkinlik bugün için kaydedildi. ✓",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            when (status) {
                MissionStatus.OPEN -> Button(onClick = onComplete) {
                    Text("Yapıldı olarak işaretle", fontSize = 11.sp)
                }

                MissionStatus.PENDING -> TextButton(onClick = onDismiss) {
                    Text("Onay bekliyor", fontSize = 11.sp)
                }

                MissionStatus.DONE -> TextButton(onClick = onDismiss) {
                    Text("Bugün yapıldı ✓", fontSize = 11.sp)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Kapat", fontSize = 11.sp) }
        }
    )
}

@Composable
fun ProfileDialog(
    state: AppState,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit,
    onAvatar: (String) -> Unit,
    onColor: (String) -> Unit,
    onAddProfile: () -> Unit,
    onSwitchProfile: (String) -> Unit
) {
    val profile = state.activeProfile
    var name by remember(profile.id) { mutableStateOf(profile.name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Çocuk profili", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= Rules.MAX_NAME) name = it },
                    label = { Text("Çocuğun adı") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { onRename(name) }) {
                        Text("Kaydet", fontSize = 10.sp)
                    }
                    Text(
                        "${name.length} / ${Rules.MAX_NAME}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 9.sp,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Avatar", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Content.avatars.chunked(6).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { avatar ->
                            Surface(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable { onAvatar(avatar) },
                                shape = RoundedCornerShape(11.dp),
                                color = if (profile.avatar == avatar) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = BorderStroke(
                                    if (profile.avatar == avatar) 2.dp else 1.dp,
                                    if (profile.avatar == avatar) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(avatar, fontSize = 19.sp)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text("Renk", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Content.avatarColors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(colorFromHex(color, MaterialTheme.colorScheme.surfaceVariant))
                                .clickable { onColor(color) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (profile.avatarColor == color) {
                                Text("✓", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Çocuklar", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                state.profiles.values.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarBubble(item.avatar, item.avatarColor, 34.dp)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                item.name.ifBlank { "İsimsiz profil" },
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                if (item.id == state.activeProfileId) "Seçili profil" else "Geçiş yap",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.sp
                            )
                        }
                        if (item.id == state.activeProfileId) {
                            TagChip("SEÇİLİ", gold = true)
                        } else {
                            TextButton(onClick = { onSwitchProfile(item.id) }) {
                                Text("Seç", fontSize = 10.sp)
                            }
                        }
                    }
                }
                if (state.profiles.size < Rules.MAX_PROFILES) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(onClick = onAddProfile, modifier = Modifier.fillMaxWidth()) {
                        Text("+ Yeni çocuk ekle", fontSize = 11.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Kapat", fontSize = 11.sp) }
        }
    )
}

@Composable
fun PinDialog(
    title: String,
    description: String,
    confirmLabel: String,
    errorText: String,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Boolean
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = pin,
                    onValueChange = { value ->
                        if (value.length <= 4 && value.all { it.isDigit() }) {
                            pin = value
                            error = null
                        }
                    },
                    label = { Text("PIN") },
                    singleLine = true,
                    isError = error != null,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (onSubmit(pin)) onDismiss() else error = errorText
            }) {
                Text(confirmLabel, fontSize = 11.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Vazgeç", fontSize = 11.sp) }
        }
    )
}

@Composable
fun BackupDialog(
    initialText: String,
    importMode: Boolean,
    onDismiss: () -> Unit,
    onImport: (String) -> Boolean,
    onMessage: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialText) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (importMode) "Yedeği içe aktar" else "Yedeği dışa aktar",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    if (importMode) {
                        "Yedek metnini buraya yapıştırın. Eski HTML yedeği de okunur; mevcut PIN korunur."
                    } else {
                        "Bu metni kopyalayın veya paylaşın. Yedekte PIN bulunmaz."
                    },
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("JSON") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
                if (!importMode) {
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString(text))
                            onMessage("Yedek kopyalandı. 📋")
                        }) {
                            Text("Kopyala", fontSize = 10.sp)
                        }
                        TextButton(onClick = {
                            shareText(context, text)
                            onMessage("Paylaşım açıldı.")
                        }) {
                            Text("Paylaş", fontSize = 10.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (importMode) {
                    if (onImport(text)) {
                        onMessage("Yedek içe aktarıldı. ✓")
                        onDismiss()
                    } else {
                        onMessage("Yedek okunamadı. Metni kontrol edin.")
                    }
                } else {
                    clipboard.setText(AnnotatedString(text))
                    onMessage("Yedek kopyalandı. 📋")
                }
            }) {
                Text(if (importMode) "İçe aktar" else "Kopyala", fontSize = 11.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Kapat", fontSize = 11.sp) }
        }
    )
}

@Composable
fun InfoDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = { Text(body, fontSize = 12.sp) },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Tamam", fontSize = 11.sp) }
        }
    )
}

// ==================================================================== KÜÇÜK PARÇALAR

@Composable
fun ToggleRow(
    label: String,
    description: String?,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            description?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun ChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(9.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(
        Intent.createChooser(intent, "Raporu paylaş")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}
