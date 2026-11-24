package com.minikkasif.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minikkasif.app.data.ActivityItem
import com.minikkasif.app.data.Badge
import com.minikkasif.app.data.DayReport
import com.minikkasif.app.data.DateUtils
import com.minikkasif.app.data.Level
import com.minikkasif.app.data.MissionStatus
import com.minikkasif.app.data.Post
import com.minikkasif.app.data.Sticker
import com.minikkasif.app.data.ThemeId

// ------------------------------------------------------------------ temel kart

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }
    Surface(
        modifier = modifier.fillMaxWidth().then(clickModifier),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StatPill(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TagChip(text: String, gold: Boolean = false, modifier: Modifier = Modifier) {
    val background = if (gold) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val foreground = if (gold) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(7.dp),
        color = background
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = foreground
        )
    }
}

@Composable
fun AvatarBubble(emoji: String, colorHex: String, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size / 3))
            .background(colorFromHex(colorHex, MaterialTheme.colorScheme.primaryContainer)),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = (size.value * 0.48f).sp)
    }
}

@Composable
fun ProgressRing(progress: Float, centerText: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(76.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxSize(),
            strokeWidth = 8.dp,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            color = MaterialTheme.colorScheme.primary
        )
        Text(centerText, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
    }
}

@Composable
fun ThinProgress(progress: Float, modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(4.dp)),
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun NumberedStep(index: Int, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(9.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                (index + 1).toString(),
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 11.sp)
    }
}

@Composable
fun EmptyState(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(11.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 10.sp
    )
}

// ------------------------------------------------------------------ hafta

@Composable
fun WeekStrip(days: List<String>, today: String, hasProgress: (String) -> Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEach { day ->
            val done = hasProgress(day)
            val isToday = day == today
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    DateUtils.weekdayLabel(day),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(23.dp)
                        .clip(CircleShape)
                        .background(
                            if (done) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        when {
                            done -> "✓"
                            isToday -> "·"
                            else -> ""
                        },
                        color = if (done) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ------------------------------------------------------------------ görev

@Composable
fun MissionRow(
    item: ActivityItem,
    status: MissionStatus,
    onClick: () -> Unit
) {
    val done = status == MissionStatus.DONE
    val pending = status == MissionStatus.PENDING
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarBubble("${item.emoji}", "#e6eee0", 42.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (done) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    when (status) {
                        MissionStatus.DONE -> "Tamamlandı · +${item.xp} XP"
                        MissionStatus.PENDING -> "Onay bekliyor · +${item.xp} XP"
                        MissionStatus.OPEN -> "${item.category.label} · +${item.xp} XP"
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
            Text(
                item.time,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            done -> MaterialTheme.colorScheme.primary
                            pending -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    when {
                        done -> "✓"
                        pending -> "⏳"
                        else -> ""
                    },
                    color = if (done) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 10.sp
                )
            }
        }
    }
}

// ------------------------------------------------------------------ seviye

@Composable
fun LevelCard(
    level: Level,
    index: Int,
    currentIndex: Int,
    xp: Int,
    progress: Float
) {
    val unlocked = index <= currentIndex
    AppCard(
        containerColor = if (index == currentIndex) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarBubble(level.emoji, "#fcf1d8", 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    level.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (unlocked) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    level.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
                Spacer(Modifier.height(6.dp))
                ThinProgress(progress)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                when {
                    index == currentIndex -> "Buradasın"
                    unlocked -> "✓ Açıldı"
                    else -> "🔒 ${level.xp} XP"
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End
            )
        }
    }
}

// ------------------------------------------------------------------ rozet / sticker

@Composable
fun BadgeCard(badge: Badge, value: Int, modifier: Modifier = Modifier) {
    val unlocked = value >= badge.target
    AppCard(
        modifier = modifier,
        containerColor = if (unlocked) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (unlocked) badge.emoji else "🔒",
                fontSize = 28.sp,
                modifier = Modifier.width(40.dp),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    badge.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    if (unlocked) "Başarım açıldı! ✨" else badge.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "${value.coerceAtMost(badge.target)} / ${badge.target}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(3.dp))
                ThinProgress(value.toFloat() / badge.target.coerceAtLeast(1))
            }
        }
    }
}

@Composable
fun StickerCard(sticker: Sticker, earned: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (earned) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        border = BorderStroke(
            1.dp,
            if (earned) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (earned) sticker.emoji else "🔒",
                fontSize = 24.sp,
                modifier = Modifier.width(34.dp),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.width(6.dp))
            Column {
                Text(sticker.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    sticker.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
        }
    }
}

// ------------------------------------------------------------------ rapor / pano

@Composable
fun ReportRow(report: DayReport) {
    val maxUnits = maxOf(
        report.activityCount.toFloat() / com.minikkasif.app.data.Rules.DAY_GOAL,
        report.minutes.toFloat() / com.minikkasif.app.data.Rules.MINUTE_GOAL
    )
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.width(50.dp)) {
            Text(
                DateUtils.weekdayLabel(report.day),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                DateUtils.shortDate(report.day),
                fontSize = 8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(Modifier.weight(1f).padding(horizontal = 6.dp)) {
            ThinProgress(maxUnits.coerceIn(0f, 1f))
        }
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(105.dp)) {
            Text(
                "${report.activityCount} görev",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "${report.minutes} dk · ${report.xp} XP",
                fontSize = 8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PostCard(post: Post, canDelete: Boolean, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        AvatarBubble(post.avatar, post.avatarColor, 34.dp)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    post.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    DateUtils.timeAgo(post.at),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp
                )
                if (canDelete) {
                    TextButton(onClick = onDelete) {
                        Text("Sil", fontSize = 9.sp)
                    }
                }
            }
            Text(post.text, fontSize = 11.sp)
        }
    }
}

// ------------------------------------------------------------------ tema seçici

@Composable
fun ThemeOption(
    theme: ThemeId,
    selected: Boolean,
    onClick: () -> Unit
) {
    val (start, end) = themeSwatch(theme)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Brush.linearGradient(listOf(start, end)))
            )
            Spacer(Modifier.width(9.dp))
            Column {
                Text("${theme.emoji} ${theme.label}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (selected) "Aktif konsept" else "Geçiş için dokun",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
        }
    }
}

fun colorFromHex(hex: String, fallback: Color): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    fallback
}
