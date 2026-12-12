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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import com.ekransizcocuk.ui.components.SafetyIllustration
import com.ekransizcocuk.ui.theme.LocalExtraColors

/**
 * Güvenlik rehberi maddesinin açıklama sayfası.
 *
 * Üstte konunun çizimi, ardından numarasız başlıklar ve açıklamalar gelir. Uyarı
 * kutusu ve kaynak notu sayfanın sonunda; düğme maddeyi kontrol listesinde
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { GuideTopBar(title = guide.title, done = done, onBack = vm::back) }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    SafetyIllustration(
                        guideId = guide.id,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp)
                    )
                    Text(
                        text = guide.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 4.dp)
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    guide.sections.forEachIndexed { index, section ->
                        if (index > 0) {
                            Spacer(Modifier.height(20.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            Spacer(Modifier.height(20.dp))
                        }
                        Text(
                            text = section.heading,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = section.body,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                lineHeight = 23.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        guide.warning?.let { warning ->
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = extra.bilBg,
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
                                .background(extra.bilFg.copy(alpha = 0.14f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚠", fontSize = 18.sp, color = extra.bilFg)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Önemli güvenlik uyarısı",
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
        }

        guide.source?.let { source ->
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = source,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
                    .padding(top = 2.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun GuideTopBar(title: String, done: Boolean, onBack: () -> Unit) {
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
                .clickable(onClick = onBack)
                .padding(vertical = 4.dp, horizontal = 2.dp),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (done) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}
