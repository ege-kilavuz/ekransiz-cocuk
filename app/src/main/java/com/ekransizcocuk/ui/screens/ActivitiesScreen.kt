package com.ekransizcocuk.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Mood
import com.ekransizcocuk.ui.ActivitySort
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.QuickFilter
import com.ekransizcocuk.ui.components.ActivityCard
import com.ekransizcocuk.ui.components.AgePicker
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.EmptyCard
import com.ekransizcocuk.ui.components.GhostButton
import com.ekransizcocuk.ui.components.InfoCard
import com.ekransizcocuk.ui.components.PrimaryButton
import com.ekransizcocuk.ui.components.SectionTitle
import com.ekransizcocuk.ui.components.SelectChip
import com.ekransizcocuk.ui.theme.LocalExtraColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivitiesScreen(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    val results = vm.filteredActivities()
    val daily = vm.activityOfTheDay()
    val filtersActive = vm.searchQuery.isNotBlank() ||
        vm.quickFilter != QuickFilter.ALL ||
        vm.activityMood != null ||
        vm.domainFilter != null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPadding(bottom = 16)
    ) {
        item {
            SectionTitle(
                text = "🎯 Etkinlik kütüphanesi",
                trailing = "${results.size} etkinlik",
                topPadding = 12
            )
            Text(
                text = "Yaş grubunuza uygun, evdeki malzemelerle oynanabilecek " +
                    "ekransız etkinlikleri arayın ve filtreleyin.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = vm.searchQuery,
                onValueChange = vm::setSearch,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Etkinlik, kazanım veya malzeme ara…") },
                leadingIcon = { Text("🔍") },
                trailingIcon = {
                    if (vm.searchQuery.isNotEmpty()) {
                        Text(
                            text = "✕",
                            modifier = Modifier
                                .padding(12.dp)
                                .clickable { vm.setSearch("") },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
            Spacer(Modifier.height(10.dp))
            Text("Yaş grubu", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            AgePicker(ageIndex = vm.ageIndex, onSelect = vm::setAge)
        }

        item {
            SectionTitle("Hızlı filtre")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickFilter.entries.forEach { filter ->
                    SelectChip(
                        label = filter.label,
                        selected = vm.quickFilter == filter,
                        onClick = { vm.chooseQuickFilter(filter) }
                    )
                }
            }
        }

        item {
            SectionTitle("Gelişim alanı")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectChip(
                    label = "Hepsi",
                    selected = vm.domainFilter == null,
                    onClick = { vm.setDomain(null) }
                )
                Domain.entries.forEach { domain ->
                    SelectChip(
                        label = "${domain.emoji} ${domain.label}",
                        selected = vm.domainFilter == domain,
                        onClick = { vm.setDomain(domain) }
                    )
                }
            }
        }

        item {
            SectionTitle("Ruh hali")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Mood.entries.forEach { mood ->
                    SelectChip(
                        label = "${mood.emoji} ${mood.label}",
                        selected = vm.activityMood == mood,
                        onClick = { vm.chooseActivityMood(mood) }
                    )
                }
            }
        }

        if (!filtersActive && daily != null) {
            item {
                SectionTitle("🎁 Günün etkinliği", trailing = "Her gün yenilenir")
                ActivityCard(
                    activity = daily,
                    isFavorite = daily.id in vm.user.favorites,
                    playCount = vm.playCount(daily.id),
                    playedToday = vm.playedToday(daily.id),
                    onOpen = { vm.openActivity(daily.id) },
                    onFavorite = { vm.toggleFavorite(daily.id) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${results.size} sonuç",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Sırala: ${vm.activitySort.label} ⇅",
                    modifier = Modifier
                        .clickable { vm.cycleSort() }
                        .padding(vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (results.isEmpty()) {
            item {
                EmptyCard(
                    "Bu filtrelerle etkinlik bulunamadı. Aramayı temizleyin veya " +
                        "yaş grubunu / gelişim alanını değiştirin."
                )
                GhostButton(
                    text = "Filtreleri temizle",
                    onClick = {
                        vm.setSearch("")
                        vm.chooseQuickFilter(QuickFilter.ALL)
                        vm.setDomain(null)
                        vm.chooseActivityMood(null)
                        vm.chooseActivitySort(ActivitySort.SMART)
                    }
                )
            }
        } else {
            items(results, key = { it.id }) { activity ->
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    ActivityCard(
                        activity = activity,
                        isFavorite = activity.id in vm.user.favorites,
                        playCount = vm.playCount(activity.id),
                        playedToday = vm.playedToday(activity.id),
                        onOpen = { vm.openActivity(activity.id) },
                        onFavorite = { vm.toggleFavorite(activity.id) }
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
            InfoCard(
                title = "Güvenlik filtresi etkin",
                body = if (vm.ageIndex < 2) {
                    "6-24 ay için 3,17 cm (tuvalet kağıdı rulosu) kuralı uygulanıyor: " +
                        "küçük parçalı etkinlikler listede gösterilmez."
                } else {
                    "Küçük parçalı etkinliklerde çocuğu yakından izleyin; " +
                        "parçaları ağzına götürmesine izin vermeyin."
                },
                bg = extra.successBg,
                fg = MaterialTheme.colorScheme.primary,
                emoji = "🛡"
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

