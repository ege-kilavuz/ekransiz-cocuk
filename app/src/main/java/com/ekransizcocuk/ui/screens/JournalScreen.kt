package com.ekransizcocuk.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.data.AfterMood
import com.ekransizcocuk.data.Difficulty
import com.ekransizcocuk.data.FeedbackTag
import com.ekransizcocuk.ui.AppViewModel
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
fun JournalScreen(vm: AppViewModel) {
    val activity = vm.selectedActivity
    val extra = LocalExtraColors.current
    val observations = listOf(
        "g" to "Göz teması kurduk",
        "p" to "Süreç odaklı övdüm",
        "c" to "Birlikte güldük"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPadding(bottom = 16)
    ) {
        item {
            Text(
                text = "📝 Etkinlik sonrası: 4 kısa soru",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 12.dp)
            )
            if (activity != null) {
                Text(
                    text = "“${activity.title}” nasıl geçti? Yaklaşık 30 saniye sürer; " +
                        "istediğiniz an vazgeçebilirsiniz.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                InfoCard(
                    title = "Neden soruyoruz?",
                    body = "Yanıtlarınız oyun önerilerini çocuğunuza göre ayarlar. " +
                        "Yalnızca bu telefonda saklanır, hiçbir yere gönderilmez.",
                    bg = extra.successBg,
                    fg = MaterialTheme.colorScheme.primary,
                    emoji = "💡"
                )
            } else {
                Spacer(Modifier.height(8.dp))
                EmptyCard("Etkinlik bulunamadı. Lütfen geri dönüp bir etkinlik seçin.")
            }
        }

        item {
            SectionTitle("1. Şu an nasıl?")
            Text(
                text = "Etkinlik bittikten sonraki hâlini seçin.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }

        items(AfterMood.entries.size) { index ->
            val mood = AfterMood.entries[index]
            val selected = vm.journalMood == mood
            Surface(
                onClick = { vm.chooseJournalMood(mood) },
                shape = RoundedCornerShape(18.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(mood.emoji, fontSize = 26.sp)
                    Text(
                        text = mood.label,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) {
                        Text(
                            text = "✓",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            SectionTitle("2. Ekrandan kaç dakika kazandınız?")
            Text(
                text = "Tahmini seçin; karne toplamı buradan hesaplanır.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(15, 30, 45, 60).forEach { minutes ->
                    SelectChip(
                        label = "$minutes${if (minutes == 60) "+" else ""} dk",
                        selected = vm.journalMinutes == minutes,
                        onClick = { vm.chooseJournalMinutes(minutes) }
                    )
                }
            }
        }

        item {
            SectionTitle("3. Birlikte neler yaptınız?")
            Text(
                text = "Birden fazla seçebilirsiniz.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }

        items(observations.size) { index ->
            val (key, label) = observations[index]
            val checked = key in vm.journalObservations
            Surface(
                onClick = { vm.toggleObservation(key) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = checked, onCheckedChange = { vm.toggleObservation(key) })
                    Text(text = label, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        item {
            Spacer(Modifier.height(18.dp))
            SectionTitle("4. Size nasıl geldi?", topPadding = 0)
            Text(
                text = "Bu yanıtlar önerileri kişiselleştirir ve yalnızca bu cihazda saklanır.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Text(
                text = "Etkinliğin zorluğu",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Difficulty.entries.forEach { difficulty ->
                    SelectChip(
                        label = "${difficulty.emoji} ${difficulty.label}",
                        selected = vm.journalDifficulty == difficulty,
                        onClick = { vm.chooseJournalDifficulty(difficulty) }
                    )
                }
            }
        }

        item {
            Surface(
                onClick = vm::toggleJournalRepeat,
                shape = RoundedCornerShape(16.dp),
                color = if (vm.journalRepeatWanted) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = vm.journalRepeatWanted,
                        onCheckedChange = null
                    )
                    Text(
                        text = "🔁 Bu etkinliği tekrar oynarız",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        item {
            Text(
                text = "Neler dikkatinizi çekti?",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FeedbackTag.entries.forEach { tag ->
                    SelectChip(
                        label = "${tag.emoji} ${tag.label}",
                        selected = tag in vm.journalTags,
                        onClick = { vm.toggleJournalTag(tag) }
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = "💾 Kaydet · önerileri güncelle (+30 puan)",
                onClick = vm::saveJournal,
                enabled = vm.journalMood != null && activity != null
            )
            if (vm.journalMood == null) {
                Text(
                    text = "Kaydetmek için 1. soruyu yanıtlayın.",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.indigo,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            GhostButton(text = "Vazgeç", onClick = vm::back)
            Spacer(Modifier.height(8.dp))
        }
    }
}
