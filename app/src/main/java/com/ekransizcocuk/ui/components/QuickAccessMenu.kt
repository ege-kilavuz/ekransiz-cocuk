package com.ekransizcocuk.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.Screen
import com.ekransizcocuk.ui.theme.LocalExtraColors

/** Adacık menüsündeki tek kısayol. */
data class QuickAction(
    val emoji: String,
    val label: String,
    val hint: String,
    val onClick: () -> Unit
)

/**
 * Sağ alt köşedeki “adacık” hızlı erişim menüsü.
 *
 * Kapalıyken tek satırlık bir hap düğme görünür; dokununca yukarı doğru kısayol
 * hapı açılır. Ekran değişince kendiliğinden kapanır, geri tuşu da kapatır.
 */
@Composable
fun QuickAccessMenu(
    vm: AppViewModel,
    modifier: Modifier = Modifier,
    actions: List<QuickAction>? = null,
    extraActions: List<QuickAction> = emptyList()
) {
    var open by remember { mutableStateOf(false) }

    // Ekran değişince menü kapansın: tam ekran film veya günlük akışını bölmesin.
    LaunchedEffect(vm.screen) { open = false }
    BackHandler(enabled = open) { open = false }

    val entries = actions ?: (defaultActions(vm) + extraActions)
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AnimatedVisibility(
            visible = open,
            enter = fadeIn(tween(140)) +
                slideInVertically(tween(200)) { it / 3 } +
                scaleIn(tween(200), initialScale = 0.9f),
            exit = fadeOut(tween(120)) + slideOutVertically(tween(160)) { it / 4 }
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                entries.forEach { action ->
                    QuickActionPill(action = action) {
                        open = false
                        action.onClick()
                    }
                }
            }
        }

        Surface(
            onClick = { open = !open },
            shape = RoundedCornerShape(50),
            color = primary,
            contentColor = onPrimary,
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = "✦",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.rotate(if (open) 45f else 0f)
                )
                Text(
                    text = if (open) "Kapat" else "Hızlı",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun QuickActionPill(action: QuickAction, onClick: () -> Unit) {
    val extra = LocalExtraColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(extra.successBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(action.emoji, fontSize = 15.sp)
            }
            Column {
                Text(
                    text = action.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = action.hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Menüdeki varsayılan kısayollar. */
private fun defaultActions(vm: AppViewModel): List<QuickAction> = listOf(
    QuickAction(
        emoji = "📚",
        label = "Tüm etkinlikler",
        hint = "Ara, filtrele · malzeme ve adımlar"
    ) { vm.openAllActivities() },
    QuickAction(
        emoji = "🛡",
        label = "Güvenlik rehberi",
        hint = "6 konu · dokununca açılır"
    ) { vm.openSafetyList() },
    QuickAction(
        emoji = "⏱",
        label = "Günlük kurtarıcılar",
        hint = "Mutfak, yol, yorgunluk"
    ) { vm.go(Screen.DAILY) },
    QuickAction(
        emoji = "🎬",
        label = "Ekran yerine sen",
        hint = "65 saniyelik kısa film"
    ) { vm.go(Screen.VIDEO) },
    QuickAction(
        emoji = "💾",
        label = "Karne ve yedekleme",
        hint = "Gelişim, yedek, hatırlatıcı"
    ) { vm.go(Screen.STATS) }
)
