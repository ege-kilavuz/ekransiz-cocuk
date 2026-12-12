package com.ekransizcocuk.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ekransizcocuk.notification.ReminderScheduler
import com.ekransizcocuk.ui.components.AppHeader
import com.ekransizcocuk.ui.components.AppToast
import com.ekransizcocuk.ui.components.BottomBar
import com.ekransizcocuk.ui.screens.ActivitiesScreen
import com.ekransizcocuk.ui.screens.CatalogSourceScreen
import com.ekransizcocuk.ui.screens.DailyScreen
import com.ekransizcocuk.ui.screens.DetailScreen
import com.ekransizcocuk.ui.screens.HomeScreen
import com.ekransizcocuk.ui.screens.JournalScreen
import com.ekransizcocuk.ui.screens.MaterialsScreen
import com.ekransizcocuk.ui.screens.OnboardingScreen
import com.ekransizcocuk.ui.screens.SafetyDetailScreen
import com.ekransizcocuk.ui.screens.StatsScreen
import com.ekransizcocuk.ui.screens.VideoScreen

@Composable
fun App(vm: AppViewModel) {
    BackHandler(enabled = vm.canGoBack()) { vm.back() }

    // Açılışta ve uygulama öne geldiğinde bulut kataloğunu kendiliğinden tazele.
    LaunchedEffect(Unit) { vm.maybeAutoSync() }

    // Hatırlatıcı durumu değiştiğinde WorkManager işini eşitle.
    val context = LocalContext.current
    LaunchedEffect(vm.user.remindersEnabled, vm.user.reminderHour) {
        ReminderScheduler.sync(
            context = context,
            enabled = vm.user.remindersEnabled,
            hour = vm.user.reminderHour
        )
    }

    if (!vm.user.onboardingDone) {
        OnboardingScreen(vm)
        return
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.systemBars.only(
                        androidx.compose.foundation.layout.WindowInsetsSides.Top +
                            androidx.compose.foundation.layout.WindowInsetsSides.Horizontal
                    ))
            ) {
                if (vm.screen != Screen.VIDEO) {
                    AppHeader()
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = vm.screen,
                        transitionSpec = {
                            val forward = targetState.ordinal >= initialState.ordinal
                            if (forward) {
                                (fadeIn(tween(180)) + slideInHorizontally(tween(220)) { it / 12 })
                                    .togetherWith(fadeOut(tween(120)))
                            } else {
                                (fadeIn(tween(180)) + slideInHorizontally(tween(220)) { -it / 12 })
                                    .togetherWith(fadeOut(tween(120)))
                            }
                        },
                        label = "screen",
                        modifier = Modifier.fillMaxSize()
                    ) { screen ->
                        when (screen) {
                            Screen.HOME -> HomeScreen(vm)
                            Screen.ACTIVITIES -> ActivitiesScreen(vm)
                            Screen.MATERIALS -> MaterialsScreen(vm)
                            Screen.DAILY -> DailyScreen(vm)
                            Screen.STATS -> StatsScreen(vm)
                            Screen.DETAIL -> DetailScreen(vm)
                            Screen.JOURNAL -> JournalScreen(vm)
                            Screen.CATALOG -> CatalogSourceScreen(vm)
                            Screen.VIDEO -> VideoScreen(vm)
                            Screen.SAFETY_DETAIL -> SafetyDetailScreen(vm)
                        }
                    }
                }

                if (vm.screen != Screen.VIDEO) {
                    BottomBar(
                        current = vm.currentTab(),
                        onSelect = vm::go,
                        tabs = BottomTabs
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 96.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppToast(message = vm.toast, onDismiss = vm::dismissToast)
            }
        }
    }
}
