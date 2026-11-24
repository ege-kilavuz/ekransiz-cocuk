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
import com.minikkasif.app.data.Progression
import com.minikkasif.app.speech.Speaker
import com.minikkasif.app.timer.TimerScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class Tab(val label: String, val emoji: String) {
    PANEL("Panel", "🏠"),
    ACTIVITIES("Etkinlikler", "🧩"),
    REPORT("Rapor", "📊"),
    GUIDE("Rehber", "📚"),
    NOTES("Notlar", "📝")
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

    var tabName by rememberSaveable { mutableStateOf(Tab.PANEL.name) }
    var showSettings by remember { mutableStateOf(false) }
    var showGate by remember { mutableStateOf(false) }
    var activityId by rememberSaveable { mutableStateOf<String?>(null) }
    var showProfiles by remember { mutableStateOf(false) }
    var infoTitle by remember { mutableStateOf<String?>(null) }
    var infoBody by remember { mutableStateOf("") }
    var remaining by remember { mutableStateOf(0L) }

    val tab = Tab.entries.firstOrNull { it.name == tabName } ?: Tab.PANEL
    val timer = state.timer

    // Tek zamanlayıcı: süre bitince kaydı yalnızca bir kez işler.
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
                        Speaker.speak(context, "Ekransız süre tamamlandı. Çocuğunuzla güzel bir zaman geçirdiniz.")
                    }
                    infoTitle = "Ekransız süre tamamlandı"
                    infoBody = "${outcome.minutes} dakikalık ekransız süre kaydedildi.\n\n" +
                        "Birlikte geçirdiğiniz zaman için teşekkürler."
                }
                break
            }
            delay(500L)
        }
    }

    val alarmSettingsIntent = TimerScheduler.exactAlarmSettingsIntent(context)
    val openActivity: (String) -> Unit = { activityId = it }

    BackHandler(
        enabled = showSettings || showGate || showProfiles ||
            activityId != null || infoTitle != null
    ) {
        when {
            infoTitle != null -> infoTitle = null
            activityId != null -> activityId = null
            showProfiles -> showProfiles = false
            showGate -> showGate = false
            showSettings -> showSettings = false
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!showSettings) {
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
                title = if (showSettings) "Ayarlar" else tab.label,
                subtitle = when {
                    showSettings -> "Tercihler, güvenlik ve yedekleme"
                    tab == Tab.PANEL -> "Bugünkü ekransız özet"
                    tab == Tab.ACTIVITIES -> "${Content.activities.size} etkinlik · birlikte yapın"
                    tab == Tab.REPORT -> "Ekransız zaman ve etkinlik geçmişi"
                    tab == Tab.GUIDE -> "Ekran süresi için pratik öneriler"
                    else -> "Gözlemlerinizi kaydedin"
                },
                showBack = showSettings,
                onBack = { showSettings = false },
                showSettings = !showSettings,
                onSettings = {
                    if (repository.hasPin()) {
                        showGate = true
                    } else {
                        showSettings = true
                    }
                }
            )

            Box(modifier = Modifier.weight(1f)) {
                if (showSettings) {
                    SettingsScreen(
                        state = state,
                        onTheme = { repository.setTheme(it) },
                        onFont = { repository.setFontSize(it) },
                        onSound = { repository.setSoundEnabled(it) },
                        onContrast = { repository.setHighContrast(it) },
                        onGoal = { repository.setGoalMinutes(it) },
                        onRoutine = { id, enabled -> repository.setRoutine(id, enabled) },
                        onOpenProfiles = { showProfiles = true },
                        onSetPin = { pin -> repository.setPin(pin) },
                        onClearPin = { repository.clearPin() },
                        onExport = { repository.exportJson() },
                        onImport = { raw -> repository.importJson(raw) },
                        onMessage = notify,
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
                } else {
                    when (tab) {
                        Tab.PANEL -> PanelScreen(
                            state = state,
                            remainingMillis = remaining,
                            onStartTimer = { minutes ->
                                if (!repository.startTimer(minutes, updateGoal = false)) {
                                    notify("Süren bir ekransız zaman varken yenisi başlatılamaz.")
                                }
                            },
                            onCancelTimer = {
                                repository.cancelTimer()
                                notify("Ekransız süre iptal edildi.")
                            },
                            onOpenActivity = openActivity,
                            onOpenActivities = { tabName = Tab.ACTIVITIES.name },
                            onOpenProfiles = { showProfiles = true },
                            onRoutine = { id, enabled -> repository.setRoutine(id, enabled) }
                        )

                        Tab.ACTIVITIES -> ActivitiesScreen(
                            state = state,
                            onOpenActivity = openActivity
                        )

                        Tab.REPORT -> ReportScreen(state)

                        Tab.GUIDE -> GuideScreen()

                        Tab.NOTES -> NotesScreen(
                            state = state,
                            onPost = { text ->
                                val ok = repository.addPost(text)
                                if (!ok) notify("Not boş olamaz.")
                                ok
                            },
                            onDelete = { id ->
                                val ok = repository.deletePost(id)
                                if (!ok) notify("Not bulunamadı.")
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
            onDismiss = { activityId = null },
            onComplete = {
                val result = repository.completeActivity(activity.id)
                activityId = null
                if (result == null) {
                    notify("Bu etkinlik bugün zaten işaretlenmiş.")
                } else {
                    notify(result.message)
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
                if (id == null) notify("En fazla ${com.minikkasif.app.data.Rules.MAX_PROFILES} çocuk profili eklenebilir.")
            },
            onSwitchProfile = { id ->
                if (repository.switchProfile(id)) {
                    notify("Çocuk profili değiştirildi.")
                } else {
                    notify("Süre devam ederken profil değiştirilemez.")
                }
            }
        )
    }

    if (showGate) {
        PinDialog(
            title = "Ebeveyn kilidi",
            description = "Ayarları açmak için PIN'inizi girin.",
            confirmLabel = "Aç",
            errorText = "PIN hatalı.",
            onDismiss = { showGate = false },
            onSubmit = { pin ->
                if (repository.verifyPin(pin)) {
                    showGate = false
                    showSettings = true
                    true
                } else {
                    false
                }
            }
        )
    }

    infoTitle?.let { title ->
        InfoDialog(
            title = title,
            body = infoBody,
            onDismiss = { infoTitle = null }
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
