package com.ekransizcocuk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.data.Activity
import com.ekransizcocuk.data.ActivityBrowser
import com.ekransizcocuk.data.AgeGroup
import com.ekransizcocuk.data.BrowserKind
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.SafetyWarnings
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.SelectChip
import com.ekransizcocuk.ui.components.SafetyWarningCard
import com.ekransizcocuk.ui.theme.LocalExtraColors

/**
 * Uygulama içi çevrimdışı “Tüm Etkinlikler” ekranı.
 *
 * Yerleşik, dış katalog ve kişisel etkinliklerin tamamını tek listede toplar:
 * arama, tür/yaş/gelişim alanı filtreleri, malzeme dizini, genel güvenlik
 * ilkeleri ve her etkinlik için malzemeler, adımlar, ipucu ve güvenlik uyarıları.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AllActivitiesScreen(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    val all = vm.allActivities

    var query by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(BrowserKind.ALL) }
    var ageIndex by remember { mutableStateOf<Int?>(null) }
    var domain by remember { mutableStateOf<Domain?>(null) }
    var expanded by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showIndex by remember { mutableStateOf(false) }
    var showPrinciples by remember { mutableStateOf(false) }

    val visible = ActivityBrowser.filter(
        activities = all,
        query = query,
        kind = kind,
        ageIndex = ageIndex,
        domain = domain
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPadding(bottom = 24),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "←",
                    modifier = Modifier
                        .clickable { vm.back() }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tüm Etkinlikler",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${all.size} etkinlik · açıklama, malzeme, adım ve güvenlik uyarıları",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it.take(80) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Etkinlik, malzeme, kazanım veya adım ara…") },
                leadingIcon = { Text("🔍", modifier = Modifier.padding(start = 12.dp)) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        Text(
                            text = "✕",
                            modifier = Modifier
                                .padding(12.dp)
                                .clickable { query = "" },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BrowserKind.entries.forEach { option ->
                    SelectChip(
                        label = option.label,
                        selected = kind == option,
                        onClick = { kind = option }
                    )
                }
            }
        }

        item {
            Text(
                text = "Yaş grubu",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectChip(
                    label = "Hepsi",
                    selected = ageIndex == null,
                    onClick = { ageIndex = null }
                )
                AgeGroup.entries.forEachIndexed { index, age ->
                    SelectChip(
                        label = age.label,
                        selected = ageIndex == index,
                        onClick = { ageIndex = if (ageIndex == index) null else index }
                    )
                }
            }
        }

        item {
            Text(
                text = "Gelişim alanı",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectChip(
                    label = "Hepsi",
                    selected = domain == null,
                    onClick = { domain = null }
                )
                Domain.entries.forEach { option ->
                    SelectChip(
                        label = "${option.emoji} ${option.label}",
                        selected = domain == option,
                        onClick = { domain = if (domain == option) null else option }
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${visible.size} / ${all.size} etkinlik gösteriliyor",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Malzeme dizini
        item {
            Surface(
                onClick = { showIndex = !showIndex },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🧺 Malzeme dizini",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (showIndex) "▾" else "▸",
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (showIndex) {
                        Spacer(Modifier.height(8.dp))
                        ActivityBrowser.materialIndex(all).forEach { (material, titles) ->
                            Text(
                                text = "${material.emoji} ${material.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                            Text(
                                text = titles.joinToString("; "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val noMat = ActivityBrowser.noMaterialTitles(all)
                        if (noMat.isNotEmpty()) {
                            Text(
                                text = "Malzeme gerekmez",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Text(
                                text = noMat.joinToString("; "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Genel güvenlik ilkeleri
        item {
            Surface(
                onClick = { showPrinciples = !showPrinciples },
                shape = RoundedCornerShape(18.dp),
                color = extra.bilBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚠ Genel güvenlik ilkeleri",
                            style = MaterialTheme.typography.titleSmall,
                            color = extra.bilFg
                        )
                        Text(
                            text = if (showPrinciples) "▾" else "▸",
                            fontSize = 18.sp,
                            color = extra.bilFg
                        )
                    }
                    if (showPrinciples) {
                        Spacer(Modifier.height(6.dp))
                        ActivityBrowser.generalSafetyPrinciples.forEach { principle ->
                            Text(
                                text = "• $principle",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.bilFg.copy(alpha = 0.94f),
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                        Text(
                            text = "Bilgilendirme amaçlıdır, tıbbi tavsiye yerine geçmez.",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.bilFg.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        if (visible.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Bu arama ve filtrelerle etkinlik bulunamadı. Aramayı temizleyin " +
                            "veya filtreleri değiştirin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(visible, key = { "browse-${it.id}" }) { activity ->
                val isOpen = activity.id in expanded
                val warnings = SafetyWarnings.forActivity(
                    activity,
                    ActivityBrowser.effectiveAge(activity, ageIndex)
                )
                BrowseCard(
                    activity = activity,
                    warnings = warnings,
                    open = isOpen,
                    onToggle = {
                        expanded = if (isOpen) expanded - activity.id else expanded + activity.id
                    },
                    onOpenDetail = { vm.openActivity(activity.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrowseCard(
    activity: Activity,
    warnings: List<String>,
    open: Boolean,
    onToggle: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val extra = LocalExtraColors.current
    val color = when (activity.domain) {
        Domain.MOTOR -> extra.motorBg to extra.motorFg
        Domain.DIL -> extra.dilBg to extra.dilFg
        Domain.BIL -> extra.bilBg to extra.bilFg
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(color.first, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(activity.domain.emoji, fontSize = 19.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = buildString {
                            activity.context?.let { append("${it.emoji} ${it.label} · ") }
                            append(activity.ageLabel)
                            append(" · ${activity.prepLabel}")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Malzemeler
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (activity.materials.isEmpty()) {
                    Text(
                        text = "Malzeme gerekmez",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    activity.materials.forEach { material ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${material.emoji} ${material.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Kazanımlar: ${activity.gains.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Kök değer: ${activity.value}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = if (open) "▾ Adımlar, ipucu ve güvenlik" else "▸ Adımlar, ipucu ve güvenlik",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(top = 10.dp, bottom = 4.dp)
            )

            if (open) {
                activity.steps.forEachIndexed { index, step ->
                    Text(
                        text = "${index + 1}. $step",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extra.indigoBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💬 Ebeveyn ipucu: ${activity.tip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.indigo,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                warnings.forEach { warning ->
                    SafetyWarningCard(
                        text = warning,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }

            Text(
                text = "Açıklamayı gör  ›",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDetail)
                    .padding(top = 8.dp)
            )
        }
    }
}
