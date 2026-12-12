package com.ekransizcocuk.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.data.Activity
import com.ekransizcocuk.data.AgeGroup
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Mood
import com.ekransizcocuk.ui.Screen
import com.ekransizcocuk.ui.BottomTab
import com.ekransizcocuk.ui.theme.LocalExtraColors

@Composable
fun AppHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.92f))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "🌱 EkransızÇocuk",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = "KVKK anonim mod",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
    topPadding: Int = 20
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = topPadding.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(text = text, style = MaterialTheme.typography.titleLarge)
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) colors.primary else colors.surface,
        contentColor = if (selected) colors.onPrimary else colors.onSurface,
        shadowElevation = if (selected) 0.dp else 1.dp,
        modifier = modifier.height(44.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgePicker(ageIndex: Int, onSelect: (Int) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AgeGroup.entries.forEachIndexed { index, age ->
            SelectChip(
                label = age.label,
                selected = index == ageIndex,
                onClick = { onSelect(index) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodPicker(selected: Mood?, onSelect: (Mood) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 3
    ) {
        Mood.entries.forEach { mood ->
            val isSelected = mood == selected
            val colors = MaterialTheme.colorScheme
            Surface(
                onClick = { onSelect(mood) },
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) colors.primaryContainer else colors.surface,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp)
                    .then(
                        if (isSelected) Modifier.border(2.dp, colors.primary, RoundedCornerShape(20.dp))
                        else Modifier
                    )
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(mood.emoji, fontSize = 24.sp)
                    Text(
                        text = mood.label,
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = mood.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun HeroCard(todayCount: Int, totalPoints: Int, activityCount: Int) {
    val extra = LocalExtraColors.current
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, shape)
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(extra.heroStart, extra.heroMid, extra.heroEnd))
            )
            .padding(20.dp)
    ) {
        Box(
            modifier = Modifier
                .size(130.dp)
                .offset(x = 210.dp, y = (-46).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f))
        )
        Column {
            Text(
                text = "Merhaba 👋",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            Text(
                text = "Bugün ekransız bir an yaratalım",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatPill("🌿 Bugün: $todayCount oyun")
                StatPill("✨ $totalPoints puan")
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatPill("📚 $activityCount etkinlik")
                StatPill("🧸 Malzeme dostu")
            }
        }
    }
}

@Composable
private fun StatPill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.20f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}

@Composable
fun DomainTag(domain: Domain) {
    val extra = LocalExtraColors.current
    val (bg, fg) = when (domain) {
        Domain.MOTOR -> extra.motorBg to extra.motorFg
        Domain.DIL -> extra.dilBg to extra.dilFg
        Domain.BIL -> extra.bilBg to extra.bilFg
    }
    Tag(text = "${domain.emoji} ${domain.label}", bg = bg, fg = fg)
}

@Composable
fun ValueTag(text: String) {
    Tag(
        text = "🌟 $text",
        bg = MaterialTheme.colorScheme.primaryContainer,
        fg = MaterialTheme.colorScheme.onPrimaryContainer
    )
}

@Composable
fun Tag(text: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(50), color = bg) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DomainIcon(domain: Domain, size: Int = 48) {
    val extra = LocalExtraColors.current
    val (bg, fg) = when (domain) {
        Domain.MOTOR -> extra.motorBg to extra.motorFg
        Domain.DIL -> extra.dilBg to extra.dilFg
        Domain.BIL -> extra.bilBg to extra.bilFg
    }
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(domain.emoji, fontSize = (size * 0.5f).sp, color = fg)
    }
}

@Composable
fun ActivityCard(
    activity: Activity,
    isFavorite: Boolean,
    playCount: Int,
    playedToday: Boolean,
    onOpen: () -> Unit,
    onFavorite: () -> Unit,
    footerLabel: String? = null,
    localCoverPath: String? = null
) {
    val colors = MaterialTheme.colorScheme
    val extra = LocalExtraColors.current
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ActivityCover(
                activity = activity,
                localCoverPath = localCoverPath,
                modifier = Modifier.size(56.dp),
                corner = 16.dp,
                emojiSize = 13
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onFavorite),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isFavorite) "★" else "☆",
                            fontSize = 24.sp,
                            color = if (isFavorite) LocalExtraColors.current.amber
                            else colors.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "${activity.prepLabel} · ${activity.gains.take(2).joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DomainTag(activity.domain)
                    if (playCount > 0) {
                        Tag(
                            text = "🔁 $playCount",
                            bg = colors.surfaceVariant,
                            fg = colors.onSurfaceVariant
                        )
                    }
                    if (playedToday) {
                        Tag(
                            text = "Bugün ✓",
                            bg = extra.successBg,
                            fg = colors.primary
                        )
                    }
                }
                if (footerLabel != null) {
                    Spacer(Modifier.height(6.dp))
                    Tag(text = footerLabel, bg = extra.bilBg, fg = extra.bilFg)
                }
                if (activity.origin == com.ekransizcocuk.data.ActivityOrigin.EXTERNAL) {
                    Spacer(Modifier.height(6.dp))
                    Tag(
                        text = "📡 Dış kaynak",
                        bg = extra.indigoBg,
                        fg = extra.indigo
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Açıklamayı gör  ›",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary
                )
            }
        }
    }
}

@Composable
fun InfoCard(
    title: String,
    body: String,
    bg: Color,
    fg: Color = MaterialTheme.colorScheme.onSurface,
    emoji: String? = null
) {
    Surface(shape = RoundedCornerShape(20.dp), color = bg) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = listOfNotNull(emoji, title).joinToString(" "),
                style = MaterialTheme.typography.titleSmall,
                color = fg
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = 0.92f)
            )
        }
    }
}

/**
 * “⚠ Önemli güvenlik uyarısı” kutusu.
 *
 * Güvenlik rehberi ve etkinlik detayında aynı görünümü kullanır: yumuşak zemin,
 * daire içinde uyarı simgesi, kalın başlık ve açıklama.
 */
@Composable
fun SafetyWarningCard(
    text: String,
    modifier: Modifier = Modifier,
    title: String = "Önemli güvenlik uyarısı"
) {
    val extra = LocalExtraColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = extra.bilBg,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(extra.bilFg.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("⚠", fontSize = 18.sp, color = extra.bilFg)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.bilFg
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.bilFg.copy(alpha = 0.94f)
                )
            }
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    amber: Boolean = false,
    enabled: Boolean = true
) {
    val extra = LocalExtraColors.current
    val shape = RoundedCornerShape(20.dp)
    val bg = if (amber) {
        Brush.linearGradient(listOf(Color(0xFFF59E0B), extra.amber))
    } else {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.primary,
                extra.indigo
            )
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (amber) extra.onAmber else Color.White,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun EmptyCard(text: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(14.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun BottomBar(
    current: Screen,
    onSelect: (Screen) -> Unit,
    tabs: List<BottomTab>
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = colors.surface,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                tabs.forEach { tab ->
                    val selected = current == tab.screen
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) colors.primaryContainer else Color.Transparent)
                            .clickable { onSelect(tab.screen) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(tab.emoji, fontSize = 19.sp)
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) colors.primary else colors.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppToast(message: String?, onDismiss: () -> Unit) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.onBackground,
                shadowElevation = 8.dp,
                modifier = Modifier.clickable(onClick = onDismiss)
            ) {
                Text(
                    text = message.orEmpty(),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.background,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun ContentPadding(bottom: Int = 24): PaddingValues = PaddingValues(
    start = 16.dp,
    end = 16.dp,
    top = 4.dp,
    bottom = bottom.dp
)

@Composable
fun HorizontalDividerSpace(height: Int = 8) {
    Spacer(Modifier.height(height.dp))
}
