package com.ekransizcocuk.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.Screen
import com.ekransizcocuk.ui.components.ActivityCard
import com.ekransizcocuk.ui.components.AgePicker
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.rememberActivityCover
import com.ekransizcocuk.ui.components.EmptyCard
import com.ekransizcocuk.ui.components.GhostButton
import com.ekransizcocuk.ui.components.HeroCard
import com.ekransizcocuk.ui.components.InfoCard
import com.ekransizcocuk.ui.components.MoodPicker
import com.ekransizcocuk.ui.components.PrimaryButton
import com.ekransizcocuk.ui.components.SectionTitle
import com.ekransizcocuk.ui.theme.LocalExtraColors

@Composable
fun HomeScreen(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    val (homeList, fallback) = vm.homeActivities()
    val todayCount = vm.user.logs.count { it.day == vm.today }
    val favorites = vm.favoriteActivities()
    val daily = vm.activityOfTheDay()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPadding(bottom = 16)
    ) {
        item {
            Spacer(Modifier.height(6.dp))
            HeroCard(
                todayCount = todayCount,
                totalPoints = vm.user.logs.size * 30,
                activityCount = vm.allActivities.size
            )
        }

        item {
            SectionTitle("Çocuğunuzun ay / yaş grubu nedir?")
            AgePicker(ageIndex = vm.ageIndex, onSelect = vm::setAge)
            Text(
                text = vm.ageGroup.howTheyPlay,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            SectionTitle(
                text = "Şu an nasıl hissediyor?",
                trailing = "Regülasyon filtresi"
            )
            MoodPicker(selected = vm.mood, onSelect = vm::toggleMood)
        }

        vm.mood?.let { mood ->
            item {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    InfoCard(
                        title = "Regülasyon modu · ${vm.ageGroup.label} · ${mood.label}",
                        body = mood.regulation,
                        bg = extra.indigoBg,
                        fg = extra.indigo,
                        emoji = "🧭"
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = "🔍 Uygun ekransız oyunları listele (${homeList.size} oyun)",
                onClick = vm::showList
            )
        }

        if (vm.showHomeList) {
            if (fallback) {
                item {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        EmptyCard(
                            "Bu ruh hali için tam eşleşme yok; ${vm.ageGroup.label} için " +
                                "tüm uygun oyunlar gösteriliyor."
                        )
                    }
                }
            }
            if (homeList.isEmpty()) {
                item {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        EmptyCard("Bu yaş grubu için oyun bulunamadı.")
                    }
                }
            } else {
                items(homeList, key = { it.id }) { activity ->
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        ActivityCard(
                            activity = activity,
                            isFavorite = activity.id in vm.user.favorites,
                            playCount = vm.playCount(activity.id),
                            playedToday = vm.playedToday(activity.id),
                            onOpen = { vm.openActivity(activity.id) },
                            onFavorite = { vm.toggleFavorite(activity.id) },
                        localCoverPath = rememberActivityCover(vm, activity.id)
                        )
                    }
                }
            }
        }

        item {
            GhostButton(text = "🎲 Bana sürpriz bir oyun seç", onClick = vm::randomActivity)
        }

        if (daily != null) {
            item {
                SectionTitle("🎁 Günün etkinliği", trailing = "Her gün yenilenir")
                ActivityCard(
                    activity = daily,
                    isFavorite = daily.id in vm.user.favorites,
                    playCount = vm.playCount(daily.id),
                    playedToday = vm.playedToday(daily.id),
                    onOpen = { vm.openActivity(daily.id) },
                    onFavorite = { vm.toggleFavorite(daily.id) },
                        localCoverPath = rememberActivityCover(vm, daily.id)
                )
            }
        }

        if (favorites.isNotEmpty()) {
            item { SectionTitle("⭐ Favorilerim", trailing = "${favorites.size} etkinlik") }
            items(favorites, key = { "fav-${it.id}" }) { activity ->
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    ActivityCard(
                        activity = activity,
                        isFavorite = true,
                        playCount = vm.playCount(activity.id),
                        playedToday = vm.playedToday(activity.id),
                        onOpen = { vm.openActivity(activity.id) },
                        onFavorite = { vm.toggleFavorite(activity.id) },
                        localCoverPath = rememberActivityCover(vm, activity.id)
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(18.dp))
            PrimaryButton(
                text = "⏱️ Günlük hayat: zaman kurtarıcı oyunlar",
                onClick = { vm.go(Screen.DAILY) },
                amber = true
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
