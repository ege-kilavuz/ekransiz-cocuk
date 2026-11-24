package com.minikkasif.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minikkasif.app.data.AppRepository
import com.minikkasif.app.data.Content
import com.minikkasif.app.data.DateUtils
import com.minikkasif.app.data.PendingTask
import com.minikkasif.app.data.Progression
import com.minikkasif.app.data.TimerOutcome
import com.minikkasif.app.speech.Speaker
import com.minikkasif.app.timer.TimerScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class Tab(val label: String, val emoji: String) {
    HOME("Ana", "🏡"),
    MISSIONS("Görev", "🌿"),
    JOURNEY("Yolculuk", "🧭"),
    REWARDS("Ödüller", "🏅"),
    BOARD("Pano", "💬")
}

@Composable
fun AppRoot(repository: AppRepository) {
    val state by repository.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHost = remember { SnackbarHostState() }
    val notify: (String) -> Unit = { message ->
        scope.launch { snackbarHost.showSnackbar(message) }
    }

    var tabName by rememberSaveable { mutableStateOf(Tab.HOME.name) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showParent by rememberSaveable { mutableStateOf(false) }
    var showGate by remember { mutableStateOf(false) }
    var activityId by rememberSaveable { mutableStateOf<String?>(null) }
    var showProfiles by remember { mutableStateOf(false) }
    var celebrationTitle by remember { mutableStateOf<String?>(null) }
    var celebrationBody by remember { mutableStateOf("") }
    var remaining by remember { mutableStateOf(0L) }

    val tab = Tab.entries.firstOrNull { it.name == tabName } ?: Tab.HOME
    val timer = state.timer

    // Tek zamanlayıcı: süre bitince krediyi yalnızca bir kez işler.
    LaunchedEffect(timer?.endAt) {
        if (timer == null) {
            remaining = 0L
            return@LaunchedEffect
        }
        while (true) {
            val left = timer.endAt - System.currentTimeMillis()
            remaining = left.coerceAtLeast(0L)
            if (left <= 0L) {
                val outcome = repository.settleTimer()
                if (outcome != null) {
                    if (state.soundEnabled) {
                        Speaker.speak(context, "Ekransız molan tamamlandı. Harika gidiyorsun!")
                    }
                    celebrationTitle = "Mola tamamlandı! 🎉"
                    celebrationBody = outcomeMessage(outcome)
                }
                break
            }
            delay(500L)
        }
    }

    val alarmSettingsIntent = TimerScheduler.exactAlarmSettingsIntent(context)
    val openActivity: (String) -> Unit = { activityId = it }

    BackHandler(
        enabled = showSettings || showParent || showGate || showProfiles ||
            activityId != null || celebrationTitle != null
    ) {
        when {
            celebrationTitle != null -> celebrationTitle = null
            activityId != null -> activityId = null
            showProfiles -> showProfiles = false
            showGate -> showGate = false
            showParent -> showParent = false
            showSettings -> showSettings = false
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!showSettings && !showParent) {
                NavigationBar {
                    Tab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tabName = item.name },
                            icon = { Text(item.emoji, fontSize = 15.sp) },
                            label = { Text(item.label, fontSize = 9.sp) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            AppHeader(
                title = when {
                    showParent -> "Ebeveyn alanı"
                    showSettings -> "Ayarlar"
                    else -> tab.label
                },
                subtitle = when {
                    showParent -> "Yetişkin onayı ve yedekleme"
                    showSettings -> "Görünüm, deneyim ve kaşifler"
                    tab == Tab.HOME -> "Bugün de ekransız bir gün 🌿"
                    tab == Tab.MISSIONS -> "${Content.activities.size} görev seni bekliyor"
                    tab == Tab.JOURNEY -> "Seviye ${Progression.levelFor(Progression.totalXp(state.activeProfile)).name}"
                    tab == Tab.REWARDS -> "Başarımlar ve çıkartmalar"
                    else -> "Ailenle paylaş"
                },
                showBack = showSettings || showParent,
                onBack = {
                    if (showParent) showParent = false else showSettings = false
                },
                showSettings = !showSettings && !showParent,
                onSettings = {
                    showSettings = true
                    showParent = false
                }
            )

            Box(modifier = Modifier.weight(1f)) {
                when {
                    showParent -> ParentPanel(
                        state = state,
                        onApprove = { task: PendingTask ->
                            val result = repository.approve(task)
                            if (result == null) {
                                notify("Görev onaylanamadı.")
                            } else {
                                notify(result.message)
                                result.newBadge?.let { badge ->
                                    celebrationTitle = "Yeni başarım! ${badge.emoji}"
                                    celebrationBody = "${badge.name}\n\n${badge.description}"
                                }
                            }
                        },
                        onReject = { task: PendingTask ->
                            if (repository.reject(task)) {
                                notify("Görev reddedildi.")
                            } else {
                                notify("Görev bulunamadı.")
                            }
                        },
                        onSetPin = { pin -> repository.setPin(pin) },
                        onClearPin = { repository.clearPin() },
                        onExport = { repository.exportJson() },
                        onImport = { raw -> repository.importJson(raw) },
                        onMessage = notify
                    )

                    showSettings -> SettingsScreen(
                        state = state,
                        onTheme = { repository.setTheme(it) },
                        onFont = { repository.setFontSize(it) },
                        onSound = { repository.setSoundEnabled(it) },
                        onContrast = { repository.setHighContrast(it) },
                        onApproval = { repository.setRequireApproval(it) },
                        onGoal = { repository.setGoalMinutes(it) },
                        onRoutine = { id, enabled -> repository.setRoutine(id, enabled) },
                        onOpenProfiles = { showProfiles = true },
                        onOpenParent = {
                            if (repository.hasPin()) showGate = true else showParent = true
                        },
                        alarmSettingsAvailable = alarmSettingsIntent != null,
                        onAlarmSettings = {
                            alarmSettingsIntent?.let { intent ->
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    notify("Alarm izni ayarı açılamadı.")
                                }
                            }
                        }
                    )

                    else -> when (tab) {
                        Tab.HOME -> HomeScreen(
                            state = state,
                            remainingMillis = remaining,
                            onStartTimer = { minutes ->
                                if (!repository.startTimer(minutes)) {
                                    notify("Süren mola bitmeden yenisini başlatamazsın.")
                                }
                            },
                            onCancelTimer = {
                                repository.cancelTimer()
                                notify("Mola iptal edildi. XP verilmedi.")
                            },
                            onOpenActivity = openActivity,
                            onOpenMissions = { tabName = Tab.MISSIONS.name },
                            onOpenProfiles = { showProfiles = true },
                            onRoutine = { id, enabled -> repository.setRoutine(id, enabled) }
                        )

                        Tab.MISSIONS -> MissionsScreen(
                            state = state,
                            onOpenActivity = openActivity
                        )

                        Tab.JOURNEY -> JourneyScreen(state)

                        Tab.REWARDS -> RewardsScreen(state)

                        Tab.BOARD -> BoardScreen(
                            state = state,
                            onPost = { text ->
                                val ok = repository.addPost(text)
                                if (!ok) notify("Not boş olamaz.")
                                ok
                            },
                            onDelete = { id ->
                                val ok = repository.deletePost(id)
                                if (!ok) notify("Bu notu silme yetkin yok.")
                                ok
                            }
                        )
                    }
                }
            }
        }
    }

    val activity = activityId?.let { Content.activity(it) }
    if (activity != null) {
        ActivityDetailDialog(
            item = activity,
            status = Progression.status(state.activeProfile, activity.id),
            requireApproval = state.requireApproval,
            onDismiss = { activityId = null },
            onComplete = {
                val result = repository.completeActivity(activity.id)
                activityId = null
                if (result == null) {
                    notify("Bu görev zaten tamamlanmış.")
                } else {
                    notify(result.message)
                    result.newBadge?.let { badge ->
                        celebrationTitle = "Yeni başarım! ${badge.emoji}"
                        celebrationBody = "${badge.name}\n\n${badge.description}"
                    }
                }
            }
        )
    }

    if (showProfiles) {
        ProfileDialog(
            state = state,
            onDismiss = { showProfiles = false },
            onRename = { name ->
                repository.renameActive(name)
                notify(if (name.isBlank()) "İsim temizlendi." else "İsim güncellendi.")
            },
            onAvatar = { repository.setAvatar(it) },
            onColor = { repository.setAvatarColor(it) },
            onAddProfile = {
                val id = repository.addProfile()
                if (id == null) notify("En fazla ${com.minikkasif.app.data.Rules.MAX_PROFILES} kaşif eklenebilir.")
            },
            onSwitchProfile = { id ->
                if (repository.switchProfile(id)) {
                    notify("Kaşif değiştirildi.")
                } else {
                    notify("Mola sürerken kaşif değiştirilemez.")
                }
            }
        )
    }

    if (showGate) {
        PinDialog(
            title = "Ebeveyn doğrulaması",
            description = "Ebeveyn alanını açmak için PIN gir.",
            confirmLabel = "Aç",
            errorText = "PIN hatalı.",
            onDismiss = { showGate = false },
            onSubmit = { pin ->
                if (repository.verifyPin(pin)) {
                    showGate = false
                    showParent = true
                    true
                } else {
                    false
                }
            }
        )
    }

    celebrationTitle?.let { title ->
        CelebrationDialog(
            title = title,
            body = celebrationBody,
            onDismiss = { celebrationTitle = null }
        )
    }
}

@Composable
private fun AppHeader(
    title: String,
    subtitle: String,
    showBack: Boolean,
    onBack: () -> Unit,
    showSettings: Boolean,
    onSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBack) {
            TextButton(onClick = onBack) {
                Text("‹", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(2.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                subtitle,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (showSettings) {
            TextButton(onClick = onSettings) {
                Text("⚙️", fontSize = 17.sp)
            }
        }
    }
}

private fun outcomeMessage(outcome: TimerOutcome): String {
    val parts = mutableListOf<String>()
    parts += "⏱️ ${outcome.minutes} dakika tamamlandı · +${outcome.xp} XP"

    if (outcome.newStickers.isNotEmpty()) {
        val names = outcome.newStickers.mapNotNull { id ->
            Content.stickers.firstOrNull { it.id == id }?.let { "${it.emoji} ${it.name}" }
        }
        if (names.isNotEmpty()) {
            parts += "Yeni çıkartma: ${names.joinToString(", ")}"
        }
    }

    if (outcome.newBadges.isNotEmpty()) {
        val names = outcome.newBadges.joinToString(", ") { "${it.emoji} ${it.name}" }
        parts += "Yeni başarım: $names"
    }

    return parts.joinToString("\n\n")
}
