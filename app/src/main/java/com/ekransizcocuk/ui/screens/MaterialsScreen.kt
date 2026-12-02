package com.ekransizcocuk.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Material
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.components.ActivityCard
import com.ekransizcocuk.ui.components.AgePicker
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.rememberActivityCover
import com.ekransizcocuk.ui.components.EmptyCard
import com.ekransizcocuk.ui.components.GhostButton
import com.ekransizcocuk.ui.components.SectionTitle
import com.ekransizcocuk.ui.components.SelectChip

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MaterialsScreen(vm: AppViewModel) {
    val materials = vm.availableMaterials()
    val matches = vm.materialMatches()
    val almost = vm.almostMatches()
    val selectedCount = materials.count { it in vm.selectedMaterials }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPadding(bottom = 16)
    ) {
        item {
            SectionTitle("🧺 Evde ne var?", topPadding = 12)
            Text(
                text = "Seçili grup: ${vm.ageGroup.label}" +
                    if (vm.ageIndex < 2) " · küçük parçalar (3,17 cm altı) otomatik gizlendi" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            AgePicker(ageIndex = vm.ageIndex, onSelect = vm::setAge)
        }

        item {
            SectionTitle(
                text = "Malzemelerinize dokunun",
                trailing = "$selectedCount seçili"
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                materials.chunked(3).forEach { rowMaterials ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowMaterials.forEach { material ->
                            MaterialCell(
                                material = material,
                                selected = material in vm.selectedMaterials,
                                onClick = { vm.toggleMaterial(material) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowMaterials.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            if (selectedCount > 0) {
                GhostButton(text = "Seçimi temizle", onClick = vm::clearMaterials)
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
            SectionTitle(
                text = "Şimdi oynayabilirsiniz",
                trailing = "${matches.size} etkinlik"
            )
            if (matches.isEmpty()) {
                EmptyCard(
                    "Henüz tam eşleşme yok. Yukarıdan malzeme ekleyin ya da " +
                        "gelişim alanını “Hepsi” yapın."
                )
            }
        }

        items(matches, key = { "match-${it.id}" }) { activity ->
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

        if (selectedCount > 0 && almost.isNotEmpty()) {
            item {
                SectionTitle(
                    text = "Bir malzeme eksik",
                    trailing = "${almost.size} etkinlik"
                )
            }
            items(almost, key = { "almost-${it.id}" }) { activity ->
                val missing = vm.missingMaterial(activity)
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    ActivityCard(
                        activity = activity,
                        isFavorite = activity.id in vm.user.favorites,
                        playCount = vm.playCount(activity.id),
                        playedToday = vm.playedToday(activity.id),
                        onOpen = { vm.openActivity(activity.id) },
                        onFavorite = { vm.toggleFavorite(activity.id) },
                        localCoverPath = rememberActivityCover(vm, activity.id),
                        footerLabel = missing?.let { "Eksik: ${it.emoji} ${it.label}" }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun MaterialCell(
    material: Material,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) colors.primaryContainer else colors.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) colors.primary else colors.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(material.emoji, fontSize = 25.sp)
            Text(
                text = material.label,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
            if (selected) {
                Text(
                    text = "✓ var",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primary
                )
            }
        }
    }
}
