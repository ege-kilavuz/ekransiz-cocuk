package com.ekransizcocuk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.PrimaryButton
import com.ekransizcocuk.ui.theme.LocalExtraColors

/**
 * Güvenlik rehberi maddesinin açıklama sayfası.
 *
 * Listede kısa görünen konu burada başlıklara ayrılır; uyarı kutusu ve kaynak
 * bilgisiyle birlikte okunur. Sayfa sonundaki düğme, maddeyi kontrol listesinde
 * tamamlandı olarak işaretler.
 */
@Composable
fun SafetyDetailScreen(vm: AppViewModel) {
    val guide = vm.selectedSafetyGuide ?: return
    val extra = LocalExtraColors.current
    val done = guide.checkKey in vm.user.checklist

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPadding(bottom = 24),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "‹ Geri",
                    modifier = Modifier
                        .clickable { vm.back() }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "×",
                    modifier = Modifier
                        .clickable { vm.back() }
                        .padding(vertical = 2.dp, horizontal = 10.dp),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { GuideHeader(emoji = guide.emoji, title = guide.title, subtitle = guide.subtitle) }

        itemsIndexed(guide.sections) { index, section ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = section.heading,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = section.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        guide.warning?.let { warning ->
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = extra.bilBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "⚠️ Önemli güvenlik uyarısı",
                            style = MaterialTheme.typography.titleSmall,
                            color = extra.bilFg
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = warning,
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.bilFg.copy(alpha = 0.94f)
                        )
                    }
                }
            }
        }

        guide.source?.let { source ->
            item {
                Text(
                    text = source,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }

        item {
            Spacer(Modifier.height(2.dp))
            PrimaryButton(
                text = if (done) "✓ Tamamlandı · geri al" else "✓ Bu kontrolü tamamladım",
                onClick = {
                    if (!done) {
                        vm.showToast("“${guide.title}” kontrolü tamamlandı")
                    }
                    vm.toggleChecklist(guide.checkKey)
                }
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
                    .padding(top = 6.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun GuideHeader(emoji: String, title: String, subtitle: String) {
    val extra = LocalExtraColors.current
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = extra.successBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 28.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "ÇOCUK GÜVENLİĞİ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
