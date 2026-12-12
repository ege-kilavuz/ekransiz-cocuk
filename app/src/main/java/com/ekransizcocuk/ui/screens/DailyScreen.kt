package com.ekransizcocuk.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ekransizcocuk.data.BreathingTips
import com.ekransizcocuk.data.Context
import com.ekransizcocuk.data.SafeHomeChecklist
import com.ekransizcocuk.data.SafetyGuide
import com.ekransizcocuk.data.SafetyGuides
import com.ekransizcocuk.data.SoftScreenOffSteps
import com.ekransizcocuk.data.ToyRotationHint
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.Screen
import com.ekransizcocuk.ui.components.ActivityCard
import com.ekransizcocuk.ui.components.AgePicker
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.SafetyGlyph
import com.ekransizcocuk.ui.components.rememberActivityCover
import com.ekransizcocuk.ui.components.EmptyCard
import com.ekransizcocuk.ui.components.InfoCard
import com.ekransizcocuk.ui.components.PrimaryButton
import com.ekransizcocuk.ui.components.SectionTitle
import com.ekransizcocuk.ui.components.SelectChip
import com.ekransizcocuk.ui.components.Tag
import com.ekransizcocuk.ui.theme.LocalExtraColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyScreen(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    val list = vm.contextActivities()
    var showBreathing by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    val checklistCount = SafeHomeChecklist.count { it in vm.user.checklist }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPadding(bottom = 16)
    ) {
        item {
            SectionTitle("⏱️ Günlük hayat kurtarıcıları", topPadding = 12)
            Text(
                text = "Ekranın en çok devreye girdiği anlar için sıfır hazırlıklı, " +
                    "çocuğu görüş alanınızda tutan kısa oyunlar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            // Kısa film: ağlama anında ekran yerine ne yapmalı?
            Surface(
                onClick = { vm.go(Screen.VIDEO) },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🎬", fontSize = 30.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ekran yerine sen",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Ağlama anında ekran yerine ne yapmalı? Sesli 65 saniyelik kısa film",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }
                    Tag(
                        text = "🔊 $VIDEO_DURATION_LABEL",
                        bg = Color.White.copy(alpha = 0.18f),
                        fg = Color.White
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Şu an hangi durumdasınız?", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Context.entries.forEach { ctx ->
                    SelectChip(
                        label = "${ctx.emoji} ${ctx.label}",
                        selected = vm.context == ctx,
                        onClick = { vm.selectContext(ctx) }
                    )
                }
            }
        }

        item {
            SectionTitle("Yaş grubu")
            AgePicker(ageIndex = vm.ageIndex, onSelect = vm::setAge)
        }

        item {
            InfoCard(
                title = "Hepsi sıfır hazırlıklı",
                body = "Bu oyunlar çocuğu yanınızda tutacak şekilde tasarlandı; " +
                    "malzeme aramadan, 2 dakikada başlayabilirsiniz.",
                bg = MaterialTheme.colorScheme.surface,
                fg = MaterialTheme.colorScheme.onSurface,
                emoji = "✨"
            )
            Spacer(Modifier.height(4.dp))
        }

        if (list.isEmpty()) {
            item {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    EmptyCard("Bu durum ve yaş grubu için oyun bulunamadı.")
                }
            }
        } else {
            items(list, key = { "ctx-${it.id}" }) { activity ->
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

        item {
            SectionTitle("Ebeveyn alanı", trailing = "Önce sen iyi ol")
        }

        // 60 saniyelik nefes molası
        item {
            Surface(
                onClick = { showBreathing = true },
                shape = RoundedCornerShape(22.dp),
                color = extra.indigoBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🧘", fontSize = 30.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Önce sen sakinleş",
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.indigo
                        )
                        Text(
                            text = "60 saniyelik 4-4-4 nefes molası",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.indigo.copy(alpha = 0.85f)
                        )
                    }
                    Tag(text = "60 sn", bg = extra.indigo, fg = Color.White)
                }
            }
        }

        // Çocuk güvenliği rehberi: her madde kendi açıklama sayfasını açar.
        item {
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = extra.successBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✓",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Güvenli oyun, mutlu keşif",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "Etkinliklere başlamadan önce çocuğunuzun oyun ortamını ve " +
                                "kullanılacak malzemeleri kontrol edin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "$checklistCount/${SafetyGuides.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        items(SafetyGuides, key = { "safety-${it.id}" }) { guide ->
            SafetyRow(
                guide = guide,
                done = guide.checkKey in vm.user.checklist,
                onOpen = { vm.openSafetyGuide(guide.id) }
            )
        }

        item {
            Text(
                text = "Ekransız Çocuk · Ebeveyn Güvenlik Rehberi",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            )
        }

        // Oyuncak rotasyonu
        item {
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🧸 Oyuncak rotasyonu", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = ToyRotationHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    val rotation = vm.rotationDaysAgo()
                    Text(
                        text = when {
                            rotation == null -> "Henüz kaydedilmedi."
                            rotation == 0 -> "Bugün yapıldı, 2 hafta sonra tekrar bakın."
                            rotation >= 14 -> "2 hafta doldu! Kutuyu açmanın zamanı geldi."
                            else -> "Son rotasyondan $rotation gün geçti."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if ((rotation ?: 0) >= 14) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        onClick = { vm.markToyRotationDone() },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "🔄 Bugün rotasyonu yaptım",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Krizsiz kapatma rehberi
        item {
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .clickable { showGuide = !showGuide }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("📵 Krizsiz ekran kapatma", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Ağlama krizini önleyen 5 psikolojik adım",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(if (showGuide) "⌃" else "⌄", fontSize = 20.sp)
                    }
                    if (showGuide) {
                        Spacer(Modifier.height(10.dp))
                        SoftScreenOffSteps.forEachIndexed { index, step ->
                            Row(
                                modifier = Modifier.padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = "🧘 60 saniye nefes molası ver",
                onClick = { showBreathing = true }
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Unutmayın: sakin bir ebeveyn, sakin bir çocuğun en güçlü regülatörüdür.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showBreathing) {
        BreathingDialog(onDismiss = { showBreathing = false })
    }
}

@Composable
private fun BreathingDialog(onDismiss: () -> Unit) {
    val extra = LocalExtraColors.current
    var seconds by remember { mutableIntStateOf(0) }
    val done = seconds >= 60

    LaunchedEffect(Unit) {
        while (seconds < 60) {
            delay(1_000)
            seconds += 1
        }
    }

    val cycle = seconds % 12
    val phase = when {
        done -> "Bitti"
        cycle < 4 -> "Nefes al"
        cycle < 8 -> "Tut"
        else -> "Ver"
    }
    val phaseRemaining = when {
        cycle < 4 -> 4 - cycle
        cycle < 8 -> 8 - cycle
        else -> 12 - cycle
    }
    val targetSize = if (phase == "Ver") 112.dp else 176.dp
    val circleSize by animateDpAsState(
        targetValue = targetSize,
        animationSpec = tween(durationMillis = 3_800, easing = LinearEasing),
        label = "breathCircle"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🧘 Önce sen sakinleş", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "4 saniye al · 4 saniye tut · 4 saniye ver",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(Modifier.height(20.dp))
                Box(
                    modifier = Modifier.size(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                        extra.indigo.copy(alpha = 0.75f)
                                    )
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (done) "💚" else "$phaseRemaining",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = phase,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = if (done) "Harika, hazırsın. Şimdi çocuğuna dönebilirsin."
                    else "${60 - seconds} saniye kaldı",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = BreathingTips.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                PrimaryButton(
                    text = if (done) "Kapat" else "Bitir",
                    onClick = onDismiss
                )
            }
        }
    }
}

/** Güvenlik rehberi satırı: simge, başlık, kısa açıklama ve ok. */
@Composable
private fun SafetyRow(guide: SafetyGuide, done: Boolean, onOpen: () -> Unit) {
    val extra = LocalExtraColors.current
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(extra.successBg, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                SafetyGlyph(guideId = guide.id, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = guide.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (done) "✓" else "›",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (done) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Spacer(Modifier.height(8.dp))
}
