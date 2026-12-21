package com.ekransizcocuk.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.data.Activity
import com.ekransizcocuk.data.AgeGroup
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Material
import com.ekransizcocuk.data.SafetyWarnings
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.ActivityArt
import com.ekransizcocuk.ui.components.ActivityHero
import com.ekransizcocuk.ui.components.ActivitySteps
import com.ekransizcocuk.ui.components.hasStepImage
import com.ekransizcocuk.ui.components.deleteCoverFile
import com.ekransizcocuk.ui.components.rememberLocalCoverPath
import com.ekransizcocuk.ui.components.saveCoverFromUri
import com.ekransizcocuk.ui.components.DomainIcon
import com.ekransizcocuk.ui.components.DomainTag
import com.ekransizcocuk.ui.components.GhostButton
import com.ekransizcocuk.ui.components.InfoCard
import com.ekransizcocuk.ui.components.PrimaryButton
import com.ekransizcocuk.ui.components.SafetyWarningCard
import com.ekransizcocuk.ui.components.SectionTitle
import com.ekransizcocuk.ui.components.Tag
import com.ekransizcocuk.ui.components.ValueTag
import com.ekransizcocuk.ui.theme.LocalExtraColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(vm: AppViewModel) {
    val activity = vm.selectedActivity ?: return
    val extra = LocalExtraColors.current
    val context = LocalContext.current
    val isFavorite = activity.id in vm.user.favorites
    val playCount = vm.playCount(activity.id)
    val doneSteps = activity.steps.indices.count { it in vm.stepsDone }
    val totalSteps = activity.steps.size
    val effectiveAge = if (activity.isAgeAppropriate(vm.ageIndex)) vm.ageIndex else activity.ages.first()
    val ageGroup = AgeGroup.entries[effectiveAge]
    val warnings = SafetyWarnings.forActivity(activity, effectiveAge)
    val progress = if (totalSteps == 0) 0f else doneSteps.toFloat() / totalSteps
    // Ana ekranda seçilen ruh hali: detayda o ruh haline özgü yorum gösterilir.
    val selectedMood = vm.activeMood
    val moodNote = activity.moodNote(selectedMood)

    val coverName = vm.localCoverName(activity.id)
    val localCoverPath = rememberLocalCoverPath(activity.id, coverName)
    val coverPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val saved = saveCoverFromUri(context, activity.id, uri)
            if (saved != null) {
                vm.setLocalCover(activity.id, saved)
                vm.showToast("Kapak fotoğrafı eklendi")
            } else {
                vm.showToast("Fotoğraf eklenemedi")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPadding(bottom = 16)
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
                    text = if (isFavorite) "★ Favoride" else "☆ Favorile",
                    modifier = Modifier
                        .clickable { vm.toggleFavorite(activity.id) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isFavorite) extra.amber else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { DetailHero(activity, playCount, localCoverPath) }

        item {
            SectionTitle("🧺 Malzemeler")
            if (activity.materials.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("✨", fontSize = 20.sp)
                        Text(
                            "Malzeme gerekmez, hemen başlayabilirsiniz",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activity.materials.forEach { material ->
                        MaterialPill(
                            material = material,
                            haveIt = material in vm.selectedMaterials
                        )
                    }
                }
            }
        }

        item {
            SectionTitle(
                text = "🛠 Nasıl oynanır?",
                trailing = "$doneSteps/$totalSteps adım"
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Adıma dokununca tamamlandı olarak işaretlenir. Sırayla ilerleyin, " +
                    "çocuk sıkılırsa kısa bir mola verin.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
        }

        items(activity.steps.size) { index ->
            val done = index in vm.stepsDone
            Surface(
                onClick = { vm.toggleStep(index) },
                shape = RoundedCornerShape(24.dp),
                color = if (done) extra.successBg else MaterialTheme.colorScheme.surface,
                shadowElevation = if (done) 0.dp else 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                if (done) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primaryContainer,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (done) "✓" else "${index + 1}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (done) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activity.steps[index],
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 17.sp,
                                lineHeight = 25.sp
                            ),
                            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (done) "Tamamlandı ✓" else "Tamamlamak için dokun",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (done) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (hasStepImage(activity)) {
            item {
                SectionTitle("🖼 Aşama aşama görsel", trailing = "Yazılı adımların resmi")
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ActivitySteps(
                        activity = activity,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(430.dp)
                            .padding(6.dp)
                    )
                }
            }
        }

        if (warnings.isNotEmpty()) {
            item {
                SectionTitle("⚠ Güvenlik", trailing = "${warnings.size} uyarı")
            }
        }

        items(warnings.size) { index ->
            SafetyWarningCard(
                text = warnings[index],
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        // Ruh haline özgü yorum: bu etkinlik seçili ruh hâlinde neden işe yarar, nasıl ayarlanır.
        if (selectedMood != null && moodNote != null) {
            item {
                Spacer(Modifier.height(14.dp))
                InfoCard(
                    title = "${selectedMood.emoji} ${selectedMood.label} hâline neden uygun?",
                    body = moodNote,
                    bg = MaterialTheme.colorScheme.primaryContainer,
                    fg = MaterialTheme.colorScheme.onPrimaryContainer,
                    emoji = "🧭"
                )
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                SummaryCard(
                    label = "Kazanım",
                    glyph = "🎯",
                    body = gainSentence(activity.gains),
                    bg = extra.successBg,
                    fg = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label = "Ebeveyn İpucu",
                    glyph = "💬",
                    body = activity.tip,
                    bg = extra.indigoBg,
                    fg = extra.indigo,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🌟", fontSize = 20.sp)
                Column {
                    Text(
                        text = "Kök değer",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = activity.value,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            activity.evidence?.let { evidence ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "📚 Dayanak: $evidence",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        item {
            SectionTitle("⏱️ Odaklanma sayacı")
            TimerCard(vm = vm, ageGroup = ageGroup)
        }

        item {
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = if (doneSteps == totalSteps) "🎉 Hepsi tamam! Günlüğe kaydet"
                else "✅ Etkinliği tamamladım (günlüğe kaydet)",
                onClick = vm::startJournal
            )
            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = "📤 Eşime Gönder (WhatsApp)",
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, vm.shareMessage(activity))
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(intent, "Etkinliği paylaş"))
                    }
                },
                amber = true
            )
            Spacer(Modifier.height(4.dp))
            GhostButton(
                text = if (coverName != null) "🖼 Kendi fotoğrafımı değiştir" else "🖼 Kendi fotoğrafımı ekle",
                onClick = {
                    runCatching { coverPicker.launch(arrayOf("image/*")) }
                }
            )
            if (coverName != null) {
                GhostButton(
                    text = "Fotoğrafı kaldır",
                    onClick = {
                        deleteCoverFile(context, coverName)
                        vm.removeLocalCover(activity.id)
                        vm.showToast("Fotoğraf kaldırıldı")
                    }
                )
            }
            Spacer(Modifier.height(4.dp))
            GhostButton(
                text = "🎲 Başka bir oyun seç",
                onClick = vm::randomActivity
            )
            if (activity.origin == com.ekransizcocuk.data.ActivityOrigin.CUSTOM) {
                Spacer(Modifier.height(4.dp))
                GhostButton(
                    text = "📤 Etkinliği paylaş (kod)",
                    onClick = {
                        val code = vm.shareCodeFor(activity.id) ?: return@GhostButton
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Ekransız Çocuk etkinliği: ${activity.title}")
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Ekransız Çocuk'ta “${activity.title}” etkinliği:\n\n$code\n\n" +
                                    "Uygulamada Etkinlikler → Paylaşılan etkinlik kodunu içe aktar " +
                                    "bölümüne yapıştırın."
                            )
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, "Etkinliği paylaş"))
                        }
                    }
                )
                GhostButton(
                    text = "📋 Paylaşım kodunu kopyala",
                    onClick = {
                        val code = vm.shareCodeFor(activity.id) ?: return@GhostButton
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                            as android.content.ClipboardManager
                        clipboard.setPrimaryClip(
                            android.content.ClipData.newPlainText("Etkinlik kodu", code)
                        )
                        vm.showToast("Etkinlik kodu kopyalandı")
                    }
                )
                GhostButton(
                    text = "✏️ Etkinliği düzenle",
                    onClick = { vm.openCustomForm(activity.id) }
                )
                GhostButton(
                    text = "🗑 Etkinliği sil",
                    onClick = { vm.deleteCustomActivity(activity.id) }
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Bu etkinlik ${activity.ageLabel} için uygundur. " +
                    "Sayaç ${ageGroup.label} için ideal odak süresine (${ageGroup.focusMinutes} dk) ayarlıdır.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailHero(activity: Activity, playCount: Int, localCoverPath: String?) {
    val extra = LocalExtraColors.current
    val (bg, fg) = when (activity.domain) {
        Domain.MOTOR -> extra.motorBg to extra.motorFg
        Domain.DIL -> extra.dilBg to extra.dilFg
        Domain.BIL -> extra.bilBg to extra.bilFg
    }
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = bg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            ActivityHero(
                activity = activity,
                localCoverPath = localCoverPath,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activity.domain.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = fg
                )
                if (playCount > 0) {
                    Tag(text = "🔁 $playCount kez oynandı", bg = fg.copy(alpha = 0.15f), fg = fg)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = activity.title,
                style = MaterialTheme.typography.headlineMedium,
                color = fg
            )
            if (activity.origin == com.ekransizcocuk.data.ActivityOrigin.EXTERNAL) {
                Spacer(Modifier.height(6.dp))
                Tag(text = "📡 Dış katalogdan eklendi", bg = fg.copy(alpha = 0.18f), fg = fg)
            }
            if (activity.origin == com.ekransizcocuk.data.ActivityOrigin.CUSTOM) {
                Spacer(Modifier.height(6.dp))
                Tag(text = "✏️ Kendi etkinliğin", bg = fg.copy(alpha = 0.18f), fg = fg)
            }
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Tag(text = "⏱ ${activity.prepLabel}", bg = fg.copy(alpha = 0.15f), fg = fg)
                Tag(text = "🎈 ${activity.ageLabel}", bg = fg.copy(alpha = 0.15f), fg = fg)
                Tag(text = "${activity.domain.emoji} ${activity.domain.label}", bg = fg.copy(alpha = 0.15f), fg = fg)
            }
        }
    }
}

@Composable
private fun MaterialPill(material: Material, haveIt: Boolean) {
    val extra = LocalExtraColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (haveIt) extra.successBg else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (haveIt) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(material.emoji, fontSize = 18.sp)
            Text(
                text = material.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (haveIt) {
                Text(
                    text = "✓",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun TimerCard(vm: AppViewModel, ageGroup: AgeGroup) {
    val extra = LocalExtraColors.current
    val remaining = vm.remainingSeconds
    val isOvertime = vm.elapsedSeconds >= vm.targetSeconds

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isOvertime) "Hedef süre doldu 🌿" else "Kalan süre",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = com.ekransizcocuk.data.formatMinutes(remaining),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = if (isOvertime) extra.amber else extra.indigo
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { vm.timerProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = buildString {
                    append("Geçen süre: ${vm.timerLabel()} · ")
                    append("${ageGroup.label} için ideal: ${ageGroup.focusMinutes} dk")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = vm::toggleTimer,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (vm.timerRunning) extra.amber
                        else MaterialTheme.colorScheme.primary,
                        contentColor = if (vm.timerRunning) extra.onAmber else Color.White
                    )
                ) {
                    Text(
                        text = if (vm.timerRunning) "⏸ Duraklat" else "▶️ Sayaç başlat",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = vm::resetTimer,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("↺", style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Realistik beklenti: ${ageGroup.label} çocukları genelde " +
                    "${ageGroup.focusMinutes} dakika odaklanır. Süre dolunca mola vermek normaldir.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/** Kazanım maddelerini tek cümlede, doğal Türkçe bağlaçlarla birleştirir. */
private fun gainSentence(gains: List<String>): String {
    val items = gains.map { it.trim() }.filter { it.isNotEmpty() }
    if (items.isEmpty()) return "Bu etkinlik çocuğun gelişimini destekler."
    val joined = when (items.size) {
        1 -> items[0]
        2 -> "${items[0]} ve ${items[1]}"
        else -> items.dropLast(1).joinToString(", ") + " ve " + items.last()
    }
    return joined.replaceFirstChar { char ->
        if (char.isLowerCase()) char.titlecase() else char.toString()
    } + "."
}

/** Görseldeki alt bilgi şeridi gibi: başlık, simge ve kısa açıklama. */
@Composable
private fun SummaryCard(
    label: String,
    glyph: String,
    body: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(glyph, fontSize = 18.sp)
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = fg
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
