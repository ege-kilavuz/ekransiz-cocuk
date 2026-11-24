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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minikkasif.app.data.ActivityItem
import com.minikkasif.app.data.AppState
import com.minikkasif.app.data.Category
import com.minikkasif.app.data.Content
import com.minikkasif.app.data.DateUtils
import com.minikkasif.app.data.MissionStatus
import com.minikkasif.app.data.PendingTask
import com.minikkasif.app.data.Progression
import com.minikkasif.app.data.Rules
import com.minikkasif.app.data.ThemeId

// ==================================================================== ANA EKRAN

@Composable
fun HomeScreen(
    state: AppState,
    remainingMillis: Long,
    onStartTimer: (Int) -> Unit,
    onCancelTimer: () -> Unit,
    onOpenActivity: (String) -> Unit,
    onOpenMissions: () -> Unit,
    onOpenProfiles: () -> Unit,
    onRoutine: (String, Boolean) -> Unit
) {
    val profile = state.activeProfile
    val today = DateUtils.todayKey()
    val day = Progression.today(profile, today)
    val xp = Progression.totalXp(profile)
    val level = Progression.levelFor(xp)
    val next = Progression.nextLevel(xp)
    val streak = Progression.streak(profile, today)
    val timer = state.timer
    val timerRunning = timer != null && timer.endAt > System.currentTimeMillis()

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
                        if (profile.name.isBlank()) "Merhaba, Kaşif!" else "Merhaba, ${profile.name}!",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                    Text(
                        "${level.emoji} ${level.name} · $xp XP",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = onOpenProfiles) {
                    Text("Değiştir", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))
            ThinProgress(Progression.levelProgress(xp))
            Spacer(Modifier.height(5.dp))
            Text(
                next?.let { "Sonraki: ${it.name} · ${(it.xp - xp).coerceAtLeast(0)} XP kaldı" }
                    ?: "En yüksek seviyedesin! 🏆",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }

        AppCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Bu hafta",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        "$streak günlük seri · bugün ${day.timerMinutes} dk",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
                TagChip("🔥 $streak", gold = streak > 0)
            }
            Spacer(Modifier.height(10.dp))
            WeekStrip(
                days = DateUtils.lastDays(7),
                today = today,
                hasProgress = { Progression.dayHasProgress(profile, it) }
            )
        }

        AppCard {
            SectionHeader(title = "Ekransız mola")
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
                            "${timer?.minutes ?: 0} dakikalık mola sürüyor",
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
                    "Kısa bir ekransız mola seç. Süre bitince bildirimle haber veririz.",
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
                    Text("10 dk hızlı başlat", fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Günlük hedef ${state.goalMinutes} dk · ${day.timerMinutes} dk tamam",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (day.timerMinutes >= state.goalMinutes) "Hedef tamam 🌟" else "Devam! 🌿",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(4.dp))
            ThinProgress(
                if (state.goalMinutes <= 0) 0f else day.timerMinutes.toFloat() / state.goalMinutes
            )
        }

        AppCard {
            SectionHeader(
                title = "Günün görevleri",
                actionLabel = "Tümü",
                onAction = onOpenMissions
            )
            val missions = Progression.dailyMissions(today)
            if (missions.isEmpty()) {
                EmptyState("Bugün için görev bulunamadı.")
            } else {
                missions.forEach { item ->
                    MissionRow(
                        item = item,
                        status = Progression.status(profile, item.id, today),
                        onClick = { onOpenActivity(item.id) }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        AppCard {
            SectionHeader("Aile rutinleri")
            Content.routines.forEach { routine ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        routine.label,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = state.routines[routine.id] == true,
                        onCheckedChange = { onRoutine(routine.id, it) }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ==================================================================== GÖREVLER

@Composable
fun MissionsScreen(
    state: AppState,
    onOpenActivity: (String) -> Unit
) {
    var filter by remember { mutableStateOf<Category?>(null) }
    val profile = state.activeProfile
    val today = DateUtils.todayKey()
    val activities = Content.activities.filter { filter == null || it.category == filter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Ekransız keşifler",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            "${Content.activities.size} görev · her biri 8-25 dakika",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ChoiceChip("Tümü", filter == null) { filter = null }
            Category.entries.forEach { category ->
                ChoiceChip(category.label, filter == category) { filter = category }
            }
        }
        activities.forEach { item ->
            MissionRow(
                item = item,
                status = Progression.status(profile, item.id, today),
                onClick = { onOpenActivity(item.id) }
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ==================================================================== YOLCULUK

@Composable
fun JourneyScreen(state: AppState) {
    val profile = state.activeProfile
    val today = DateUtils.todayKey()
    val xp = Progression.totalXp(profile)
    val levelIndex = Progression.levelIndex(xp)
    val totalMinutes = Progression.totalTimerMinutes(profile)
    val streak = Progression.streak(profile, today)
    val nextMark = Progression.nextRaceMark(totalMinutes)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Yolculuk", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Her ekransız dakika seni bir adım ileri taşır.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill("$xp", "XP", Modifier.weight(1f))
            StatPill("$streak", "gün seri", Modifier.weight(1f))
            StatPill("$totalMinutes", "dk toplam", Modifier.weight(1f))
        }

        AppCard {
            SectionHeader("Keşif yarışı")
            Text(
                if (nextMark == null) {
                    "Tüm eşikleri aştın! 🏆"
                } else {
                    "$totalMinutes / $nextMark dk · ${nextMark - totalMinutes} dk kaldı"
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(8.dp))
            ThinProgress(Progression.raceProgress(totalMinutes))
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Rules.raceMarks.forEach { mark ->
                    Text(
                        "$mark",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Content.levels.forEachIndexed { index, level ->
            LevelCard(
                level = level,
                index = index,
                currentIndex = levelIndex,
                xp = xp,
                progress = when {
                    index < levelIndex -> 1f
                    index == levelIndex -> Progression.levelProgress(xp)
                    else -> 0f
                }
            )
        }

        AppCard {
            SectionHeader("Son 7 gün")
            Progression.report(profile, 7).forEach { ReportRow(it) }
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ==================================================================== ÖDÜLLER

@Composable
fun RewardsScreen(state: AppState) {
    val profile = state.activeProfile
    val today = DateUtils.todayKey()
    val xp = Progression.totalXp(profile)
    val unlocked = Content.badges.count { Progression.isBadgeUnlocked(profile, it, today) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Ödüller", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "$unlocked / ${Content.badges.size} başarım · $xp XP",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )

        Content.badges.chunked(2).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { badge ->
                    BadgeCard(
                        badge = badge,
                        value = Progression.badgeValue(profile, badge, today),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        AppCard {
            SectionHeader("Çıkartmalar")
            Content.stickers.forEach { sticker ->
                StickerCard(sticker = sticker, earned = sticker.id in profile.stickers)
                Spacer(Modifier.height(6.dp))
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ==================================================================== PANO

@Composable
fun BoardScreen(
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
        Text("Aile panosu", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Bugünkü ekransız anını paylaş. 💬",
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
                label = { Text("Bir not yaz…") },
                placeholder = { Text("Örn. Bahçede 3 farklı kuş sesi duyduk!") }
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
                    Text("Paylaş", fontSize = 11.sp)
                }
            }
        }

        if (posts.isEmpty()) {
            AppCard {
                Text(
                    "Henüz not yok. İlk notu sen yaz! 🌱",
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
    onApproval: (Boolean) -> Unit,
    onGoal: (Int) -> Unit,
    onRoutine: (String, Boolean) -> Unit,
    onOpenProfiles: () -> Unit,
    onOpenParent: () -> Unit,
    alarmSettingsAvailable: Boolean,
    onAlarmSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AppCard {
            SectionHeader("Görünüm")
            Text(
                "Tema",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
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
            SectionHeader("Deneyim")
            ToggleRow(
                label = "Sesli geri bildirim",
                description = "Mola bitince sesli kutlama yapar.",
                checked = state.soundEnabled,
                onChange = onSound
            )
            ToggleRow(
                label = "Ebeveyn onayı",
                description = "Görevler ebeveyn onayıyla XP kazanır.",
                checked = state.requireApproval,
                onChange = onApproval
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Günlük hedef",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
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
            SectionHeader("Aile rutinleri")
            Content.routines.forEach { routine ->
                ToggleRow(
                    label = routine.label,
                    description = null,
                    checked = state.routines[routine.id] == true,
                    onChange = { onRoutine(routine.id, it) }
                )
            }
        }

        AppCard {
            SectionHeader("Kaşifler")
            Text(
                "${state.profiles.size} / ${Rules.MAX_PROFILES} profil",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = onOpenProfiles, modifier = Modifier.fillMaxWidth()) {
                Text("Profilleri yönet", fontSize = 11.sp)
            }
        }

        AppCard {
            SectionHeader("Ebeveyn alanı")
            Text(
                "Onaylar, PIN ve yedekleme burada.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = onOpenParent, modifier = Modifier.fillMaxWidth()) {
                Text("🔒 Ebeveyn alanını aç", fontSize = 11.sp)
            }
        }

        if (alarmSettingsAvailable) {
            AppCard {
                SectionHeader("Bildirimler")
                Text(
                    "Molaların tam zamanında bitmesi için tam alarm iznini açabilirsin.",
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
            SectionHeader("Hakkında")
            Text(
                "Ekransız Çocuk · 2.0 (Kotlin)\nİnternet izni yok, reklam yok, veri cihazda kalır.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ==================================================================== EBEVEYN

@Composable
fun ParentPanel(
    state: AppState,
    onApprove: (PendingTask) -> Unit,
    onReject: (PendingTask) -> Unit,
    onSetPin: (String) -> Boolean,
    onClearPin: () -> Unit,
    onExport: () -> String,
    onImport: (String) -> Boolean,
    onMessage: (String) -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var showBackup by remember { mutableStateOf(false) }
    var backupImportMode by remember { mutableStateOf(false) }
    var backupText by remember { mutableStateOf("") }

    val profile = state.activeProfile
    val today = DateUtils.todayKey()
    val pending = Progression.pendingToday(profile, today)
    val hasPin = !state.pinHash.isNullOrBlank() && !state.pinSalt.isNullOrBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Ebeveyn alanı", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Sadece yetişkinler için. Onaylar ve yedekleme burada.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )

        AppCard {
            SectionHeader("Bekleyen görevler")
            if (pending.isEmpty()) {
                Text(
                    "Onay bekleyen görev yok. ✓",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            } else {
                pending.forEach { task ->
                    val item = Content.activity(task.activityId)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item?.emoji ?: "❓", fontSize = 22.sp)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                item?.name ?: task.activityId,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                DateUtils.timeAgo(task.at),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.sp
                            )
                        }
                        TextButton(onClick = { onReject(task) }) {
                            Text("Reddet", fontSize = 10.sp)
                        }
                        Button(onClick = { onApprove(task) }) {
                            Text("Onayla", fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        AppCard {
            SectionHeader("Bugünün özeti")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val day = Progression.today(profile, today)
                StatPill("${day.activities.size}", "görev", Modifier.weight(1f))
                StatPill("${day.timerMinutes}", "dk mola", Modifier.weight(1f))
                StatPill("${Progression.totalXp(profile)}", "XP", Modifier.weight(1f))
            }
        }

        AppCard {
            SectionHeader("Ebeveyn PIN'i")
            Text(
                if (hasPin) {
                    "PIN etkin. Ebeveyn alanı PIN ile açılır."
                } else {
                    "PIN yok. İstersen 1-4 haneli bir PIN belirle."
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
            SectionHeader("Cihaz bilgisi")
            Text(
                "Sürüm 2.0 (Kotlin) · paket com.minikkasif.app\n" +
                    "Depolama: yerel SharedPreferences · ağ erişimi yok.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }

        Spacer(Modifier.height(16.dp))
    }

    if (showPinDialog) {
        PinDialog(
            title = if (hasPin) "PIN'i değiştir" else "PIN belirle",
            description = "1-4 haneli bir PIN gir. Bu PIN yalnızca bu cihazda saklanır.",
            confirmLabel = "Kaydet",
            errorText = "1-4 haneli bir PIN gir.",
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
    requireApproval: Boolean,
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
                    TagChip("+${item.xp} XP", gold = true)
                }
                Spacer(Modifier.height(10.dp))
                Text(item.desc, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Text("Malzemeler", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                item.materials.forEach { material ->
                    Text("· $material", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                if (status == MissionStatus.PENDING) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "⏳ Bu görev ebeveyn onayı bekliyor.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            when (status) {
                MissionStatus.OPEN -> Button(onClick = onComplete) {
                    Text(
                        if (requireApproval) "Onaya gönder" else "Tamamladım · +${item.xp} XP",
                        fontSize = 11.sp
                    )
                }

                MissionStatus.PENDING -> TextButton(onClick = onDismiss) {
                    Text("Onay bekliyor", fontSize = 11.sp)
                }

                MissionStatus.DONE -> TextButton(onClick = onDismiss) {
                    Text("Tamamlandı ✓", fontSize = 11.sp)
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
        title = { Text("Kaşif profili", fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= Rules.MAX_NAME) name = it },
                    label = { Text("İsim") },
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
                Text("Kaşifler", fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
                                item.name.ifBlank { "İsimsiz kaşif" },
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                if (item.id == state.activeProfileId) "Aktif profil" else "Geçiş yap",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.sp
                            )
                        }
                        if (item.id == state.activeProfileId) {
                            TagChip("AKTİF", gold = true)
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
                        Text("+ Yeni kaşif", fontSize = 11.sp)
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
                        "Yedek metnini buraya yapıştır. Eski HTML yedeği de okunur; mevcut PIN korunur."
                    } else {
                        "Bu metni kopyala veya paylaş. Yedekte PIN bulunmaz."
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
                        onMessage("Yedek okunamadı. Metni kontrol et.")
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
fun CelebrationDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        text = { Text(body, fontSize = 12.sp) },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Harika!", fontSize = 11.sp) }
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
        Intent.createChooser(intent, "Yedeği paylaş")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}
