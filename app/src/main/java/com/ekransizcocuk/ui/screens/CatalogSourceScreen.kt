package com.ekransizcocuk.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.data.Catalog
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.components.ActivityArt
import com.ekransizcocuk.ui.components.ActivityCard
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.EmptyCard
import com.ekransizcocuk.ui.components.InfoCard
import com.ekransizcocuk.ui.components.PrimaryButton
import com.ekransizcocuk.ui.components.SectionTitle
import com.ekransizcocuk.ui.components.Tag
import com.ekransizcocuk.ui.theme.LocalExtraColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogSourceScreen(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    val context = LocalContext.current
    var showHelp by remember { mutableStateOf(false) }
    var showAllIssues by remember { mutableStateOf(false) }

    fun importTextFile(uri: Uri) {
        val name = context.displayName(uri) ?: "Seçilen dosya"
        val text = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull()
        if (text.isNullOrBlank()) {
            vm.importFromText("", name)
        } else {
            vm.importFromText(text, name)
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) importTextFile(uri)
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "‹ Etkinlikler",
                    modifier = Modifier
                        .clickable { vm.back() }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            Text(
                text = "📡 Dış katalog",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Etkinlikleri uygulamanın içine gömmeden, dışarıdaki bir JSON/CSV " +
                    "kaynağından ekleyin. Kaynağı güncellediğinizde uygulama yeni listeyi alır.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CatalogStat("Yerleşik", Catalog.activities.size.toString(), Modifier.weight(1f))
                    CatalogStat("Dış kaynak", vm.externalActivityCount.toString(), Modifier.weight(1f))
                    CatalogStat("Toplam", vm.allActivities.size.toString(), Modifier.weight(1f))
                    if (vm.hiddenActivityCount > 0) {
                        CatalogStat("Gizli", vm.hiddenActivityCount.toString(), Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            SectionTitle("1 · Adresten getir")
            OutlinedTextField(
                value = vm.sourceUrl,
                onValueChange = vm::updateSourceUrl,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("https://…/activities.json") },
                leadingIcon = { Text("🔗") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = if (vm.importBusy) "İndiriliyor…" else "🌐 Bağlan ve getir",
                onClick = vm::syncFromUrl,
                enabled = !vm.importBusy
            )
            Text(
                text = "Herkese açık bir bağlantı olmalı. GitHub “blob” bağlantıları otomatik " +
                    "olarak “raw” adresine çevrilir. Kimlik doğrulama gerektiren adresler desteklenmez.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        item {
            SectionTitle("2 · Dosya, pano veya örnek")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniAction("📄 Dosyadan içe aktar") {
                    runCatching { filePicker.launch(arrayOf("application/json", "text/csv", "text/plain", "*/*")) }
                }
                MiniAction("📋 Panodan yapıştır") {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val text = clipboard.primaryClip
                        ?.takeIf { it.itemCount > 0 }
                        ?.getItemAt(0)
                        ?.coerceToText(context)
                        ?.toString()
                    if (text.isNullOrBlank()) {
                        vm.importFromText("", "Pano")
                    } else {
                        vm.importFromText(text, "Pano")
                    }
                }
                MiniAction("🧪 Örnek kataloğu dene") { vm.importSample() }
                MiniAction("📋 Şablonu kopyala") {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(
                        ClipData.newPlainText("EkransızÇocuk katalog şablonu", vm.catalogTemplateText())
                    )
                    vm.showToast("Katalog şablonu panoya kopyalandı")
                }
                MiniAction("📤 Şablonu paylaş") {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, vm.catalogTemplateText())
                    }
                    runCatching { context.startActivity(Intent.createChooser(intent, "Katalog şablonunu paylaş")) }
                }
            }
        }

        if (vm.importBusy) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = "Katalog indiriliyor ve doğrulanıyor…",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        vm.importError?.let { error ->
            item {
                Spacer(Modifier.height(12.dp))
                InfoCard(
                    title = "İçe aktarma başarısız",
                    body = error,
                    bg = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    fg = MaterialTheme.colorScheme.error,
                    emoji = "⚠️"
                )
            }
        }

        vm.importMessage?.let { message ->
            item {
                Spacer(Modifier.height(12.dp))
                InfoCard(
                    title = "Katalog güncellendi",
                    body = message,
                    bg = extra.successBg,
                    fg = MaterialTheme.colorScheme.primary,
                    emoji = "✅"
                )
            }
        }

        // Kaynak bilgisi
        if (vm.externalActivityCount > 0) {
            item {
                SectionTitle("3 · Aktif kaynak")
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = vm.externalSource ?: "Bilinmeyen kaynak",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = buildString {
                                append("${vm.externalActivityCount} dış etkinlik")
                                vm.syncedAtLabel()?.let { append(" · $it") }
                                if (vm.external.hiddenIds.isNotEmpty()) {
                                    append(" · ${vm.external.hiddenIds.size} gizli kayıt")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Tag(
                                text = "📦 ${vm.external.format.uppercase()}",
                                bg = extra.indigoBg,
                                fg = extra.indigo
                            )
                            Tag(
                                text = "🌱 ${vm.allActivities.size} etkinlik kullanımda",
                                bg = MaterialTheme.colorScheme.primaryContainer,
                                fg = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Sorunlar
        if (vm.lastIssues.isNotEmpty()) {
            item {
                SectionTitle("İçe aktarma raporu", trailing = "${vm.lastIssues.size} not")
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val visible = if (showAllIssues) vm.lastIssues else vm.lastIssues.take(5)
                    visible.forEach { issue ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (issue.fatal) MaterialTheme.colorScheme.error.copy(alpha = 0.10f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${issue.location} — ${issue.message}",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (issue.fatal) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (vm.lastIssues.size > 5) {
                        Text(
                            text = if (showAllIssues) "Daha az göster" else "Tümünü göster (${vm.lastIssues.size})",
                            modifier = Modifier
                                .clickable { showAllIssues = !showAllIssues }
                                .padding(vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Önizleme
        val externalActivities = vm.allActivities.filter {
            it.origin == com.ekransizcocuk.data.ActivityOrigin.EXTERNAL
        }
        if (externalActivities.isNotEmpty()) {
            item {
                SectionTitle("Gelen etkinlikler", trailing = "${externalActivities.size} kayıt")
            }
            items(externalActivities.take(8), key = { "ext-${it.id}" }) { activity ->
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    ActivityCard(
                        activity = activity,
                        isFavorite = activity.id in vm.user.favorites,
                        playCount = vm.playCount(activity.id),
                        playedToday = vm.playedToday(activity.id),
                        onOpen = { vm.openActivity(activity.id) },
                        onFavorite = { vm.toggleFavorite(activity.id) }
                    )
                }
            }
        }

        item {
            SectionTitle("Şema ve yayınlama")
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showHelp = !showHelp }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Nasıl kendi kataloğumu yayınlarım?", style = MaterialTheme.typography.titleSmall)
                        Text(if (showHelp) "⌃" else "⌄", fontSize = 18.sp)
                    }
                    AnimatedVisibility(visible = showHelp) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            HelpStep(
                                "1",
                                "“Şablonu kopyala” ile başlangıç JSON'unu alın; etkinlikleri düzenleyin."
                            )
                            HelpStep(
                                "2",
                                "Dosyayı herkese açık bir yere koyun: GitHub Gist (raw), " +
                                    "GitHub deposunda public dosya, Supabase/Firebase Storage, " +
                                    "kendi sunucunuz veya bir Apps Script web uygulaması."
                            )
                            HelpStep(
                                "3",
                                "Bağlantıyı yukarıdaki alana yapıştırıp “Bağlan ve getir” deyin. " +
                                    "Liste cihaza kaydedilir, çevrimdışı da açılır."
                            )
                            HelpStep(
                                "4",
                                "Bir etkinliği kaldırmak için JSON'daki “hiddenIds” listesine " +
                                    "kimliğini ekleyin. Aynı kimlikle kayıt gönderirseniz yerleşik " +
                                    "etkinliği günceller."
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Örnek kayıt",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = """
{
  "version": 1,
  "activities": [{
    "id": "ext-1",
    "title": "Kâğıt köprü",
    "ages": [2, 3],
    "moods": ["enerjik"],
    "domain": "motor",
    "materials": ["kagit", "bant"],
    "prepMinutes": 2,
    "gains": ["Denge", "Hayal gücü"],
    "value": "Sabır",
    "steps": ["İki sandalyeyi aralıklı koyun.", "Kâğıtları bantla köprü yapın."],
    "tip": "Düştüğünde “Yeniden deneyelim” deyin."
  }]
}
                                    """.trimIndent(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Yaş: 0=6-12 ay, 1=13-24 ay, 2=2-3 yaş, 3=4-5 yaş, 4=6 yaş. " +
                                    "Gelişim: motor | dil | bil. Ruh hali: enerjik | hircin | sikilmis. " +
                                    "Durum: mutfak | ev | yol | yorgun. Listeler “|” ile ayrılabilir.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (vm.externalActivityCount > 0) {
            item {
                SectionTitle("Kaldır")
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { vm.clearExternalCatalog() }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Dış kataloğu kaldır",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Yalnızca dış kaynaktan gelen etkinlikler silinir; " +
                                "kayıtlarınız ve favorileriniz korunur.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (vm.allActivities.size == Catalog.activities.size && vm.externalActivityCount == 0) {
            item {
                Spacer(Modifier.height(12.dp))
                EmptyCard(
                    "Henüz dış katalog eklenmedi. “Örnek kataloğu dene” ile nasıl çalıştığını " +
                        "hemen görebilirsiniz."
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun CatalogStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MiniAction(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

private fun Context.displayName(uri: Uri): String? = runCatching {
    contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }
}.getOrNull()

@Composable
private fun HelpStep(step: String, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = step,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = text, style = MaterialTheme.typography.bodySmall)
    }
}
