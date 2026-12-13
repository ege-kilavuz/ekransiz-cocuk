package com.ekransizcocuk.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.data.SafetyGuides
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.SafetyGuideBanner
import com.ekransizcocuk.ui.components.SafetyTopicRow

/**
 * Adacık menüsünden açılan tam ekran çocuk güvenliği listesi.
 *
 * Kurtarıcı sekmesindeki bölümün aynısıdır; ancak uygulamanın her yerinden tek
 * dokunuşla ulaşılır. Her satır kendi açıklama sayfasını açar.
 */
@Composable
fun SafetyListScreen(vm: AppViewModel) {
    val doneCount = SafetyGuides.count { it.checkKey in vm.user.checklist }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPadding(bottom = 24),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 6.dp),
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
                Text(
                    text = "Çocuk Güvenliği",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$doneCount/${SafetyGuides.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            SafetyGuideBanner(
                doneCount = doneCount,
                total = SafetyGuides.size,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        items(SafetyGuides, key = { "list-${it.id}" }) { guide ->
            SafetyTopicRow(
                guide = guide,
                done = guide.checkKey in vm.user.checklist,
                onOpen = { vm.openSafetyGuide(guide.id) }
            )
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Ekransız Çocuk · Ebeveyn Güvenlik Rehberi · Bilgilendirme amaçlıdır, " +
                    "tıbbi tavsiye yerine geçmez.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
