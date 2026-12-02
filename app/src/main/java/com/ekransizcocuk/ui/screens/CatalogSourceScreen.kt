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
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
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
import com.ekransizcocuk.data.DefaultCatalogSources
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.SyncState
import com.ekransizcocuk.ui.components.ActivityCard
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.rememberActivityCover
import com.ekransizcocuk.ui.components.EmptyCard
import com.ekransizcocuk.ui.components.InfoCard
import com.ekransizcocuk.ui.components.PrimaryButton
import com.ekransizcocuk.ui.components.SectionTitle
import com.ekransizcocuk.ui.components.Tag
import com.ekransizcocuk.ui.theme.LocalExtraColors

/**
 * Katalog ekranı.
 *
 * Varsayılan akış: hiçbir ayar gerekmez. Uygulama gömülü bulut adresinden etkinlikleri
 * kendiliğinden getirir; bu ekran yalnızca durumu gösterir ve “Şimdi güncelle” sunar.
 * Kendi JSON kaynağını yayınlamak isteyenler için ileri düzey bölüm katlanmış durumdadır.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogSourceScreen(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    val context = LocalContext.current
    var showAdvanced by remember { mutableStateOf(!vm.usingCloudCatalog) }
    var showHelp by remember { mutableStateOf(false) }
    var showAllIssues by remember { mutableStateOf(false) }

    fun importTextFile(uri: Uri) {
        val name = context.displayName(uri) ?: "Seçilen dosya"
        val text = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull()
        vm.importFromText(text.orEmpty(), name)
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? -> if (uri != null) importTextFile(uri) }

    val syncing = vm.syncState == SyncState.SYNCING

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
            Text(text = "Etkinlik kataloğu", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Yeni etkinlikler internetten kendiliğinden gelir. " +
                    "Hiçbir ayar yapmanız gerekmez; yalnızca internet bağlantısı yeterli.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Durum kartı
        item {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = when (vm.syncState) {
                    SyncState.FAILED -> MaterialTheme.colorScheme.error.copy(alpha = 0.10f)
                    else -> extra.indigoBg
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (vm.syncState) {
                                SyncState.SYNCING -> "⏳"
                                SyncState.OK -> "✅"
                                SyncState.OFFLINE -> "📴"
                                SyncState.FAILED -> "⚠️"
                                SyncState.IDLE -> "📡"
                            },
                            fontSize = 30.sp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (vm.syncState) {
                                    SyncState.SYNCING -> "Güncelleniyor…"
                                    SyncState.OK -> "Katalog güncel"
                                    SyncState.OFFLINE -> "Çevrimdışı — kayıtlı katalog kullanılıyor"
                                    SyncState.FAILED -> "Kataloğa ulaşılamadı"
                                    SyncState.IDLE -> "Bulut kataloğu"
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = buildString {
                                    append("${vm.externalActivityCount} bulut + ")
                                    append("${Catalog.activities.size} yerleşik = ")
                                    append("${vm.allActivities.size} etkinlik")
                                    vm.syncedAgoLabel()?.let { append("\nSon güncelleme: $it") }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    PrimaryButton(
                        text = if (syncing) "Getiriliyor…" else "⟳ Şimdi güncelle",
                        onClick = vm::refreshCatalog,
                        enabled = !syncing
                    )
                    if (syncing) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Etkinlikler indiriliyor…",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        // Hata / bilgi
        vm.syncError?.let { error ->
            if (vm.syncState == SyncState.FAILED) {
                item {
                    Spacer(Modifier.height(10.dp))
                    InfoCard(
                        title = "Bağlantı kurulamadı",
                        body = "$error\n\nKayıtlı etkinlikler çalışmaya devam ediyor. " +
                            "İnternet bağlantınızı kontrol edip “Şimdi güncelle”yi deneyin.",
                        bg = MaterialTheme.colorScheme.error.copy(alpha = 0.10f),
                        fg = MaterialTheme.colorScheme.error,
                        emoji = "⚠️"
                    )
                }
            }
        }

        // Yeni gelen etkinlikler
        val externalActivities = vm.allActivities.filter {
            it.origin == com.ekransizcocuk.data.ActivityOrigin.EXTERNAL
        }
        if (externalActivities.isNotEmpty()) {
            item {
                SectionTitle(
                    text = "Buluttan gelen etkinlikler",
                    trailing = "${externalActivities.size} kayıt"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Tag(
                        text = "Kendiliğinden eklendi",
                        bg = MaterialTheme.colorScheme.primaryContainer,
                        fg = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    vm.syncedAgoLabel()?.let {
                        Tag(
                            text = "🕒 $it",
                            bg = MaterialTheme.colorScheme.surfaceVariant,
                            fg = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(externalActivities.take(10), key = { "ext-${it.id}" }) { activity ->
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
            if (externalActivities.size > 10) {
                item {
                    Text(
                        text = "Tümü etkinlik listesinde görünür (+${externalActivities.size - 10})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        // İçe aktarma raporu
        if (vm.lastIssues.isNotEmpty()) {
            item {
                SectionTitle("Katalog notları", trailing = "${vm.lastIssues.size}")
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val visible = if (showAllIssues) vm.lastIssues else vm.lastIssues.take(4)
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
                    if (vm.lastIssues.size > 4) {
                        Text(
                            text = if (showAllIssues) "Daha az göster" else "Tümünü göster",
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

        // İleri düzey
        item {
            Spacer(Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAdvanced = !showAdvanced }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "İleri düzey: kendi kaynağını kullan",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (vm.usingCloudCatalog) {
                                    "Varsayılan bulut kataloğu kullanılıyor."
                                } else {
                                    "Özel kaynak: ${vm.externalSource ?: "—"}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(if (showAdvanced) "⌃" else "⌄", fontSize = 18.sp)
                    }

                    AnimatedVisibility(visible = showAdvanced) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = "Kendi JSON/CSV dosyanızı yayınlayıp adresini girin. " +
                                    "Bir adres girdiğinizde otomatik güncelleme durur, " +
                                    "sizin kaynağınız kullanılır.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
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
                                text = "🌐 Bağlan ve getir",
                                onClick = vm::syncFromUrl,
                                enabled = !vm.importBusy
                            )
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MiniAction("📄 Dosya") {
                                    runCatching {
                                        filePicker.launch(
                                            arrayOf("application/json", "text/csv", "text/plain", "*/*")
                                        )
                                    }
                                }
                                MiniAction("📋 Pano") {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                                        as ClipboardManager
                                    val text = clipboard.primaryClip
                                        ?.takeIf { it.itemCount > 0 }
                                        ?.getItemAt(0)
                                        ?.coerceToText(context)
                                        ?.toString()
                                    vm.importFromText(text.orEmpty(), "Pano")
                                }
                                MiniAction("🧪 Örnek") { vm.importSample() }
                                MiniAction("📋 Şablon") {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                                        as ClipboardManager
                                    clipboard.setPrimaryClip(
                                        ClipData.newPlainText(
                                            "EkransızÇocuk katalog şablonu",
                                            vm.catalogTemplateText()
                                        )
                                    )
                                    vm.showToast("Şablon panoya kopyalandı")
                                }
                                if (!vm.usingCloudCatalog) {
                                    MiniAction("☁️ Varsayılana dön") { vm.clearExternalCatalog() }
                                }
                            }

                            vm.importError?.let { error ->
                                Spacer(Modifier.height(10.dp))
                                InfoCard(
                                    title = "İçe aktarma başarısız",
                                    body = error,
                                    bg = MaterialTheme.colorScheme.error.copy(alpha = 0.10f),
                                    fg = MaterialTheme.colorScheme.error,
                                    emoji = "⚠️"
                                )
                            }
                            vm.importMessage?.let { message ->
                                Spacer(Modifier.height(10.dp))
                                InfoCard(
                                    title = "Katalog güncellendi",
                                    body = message,
                                    bg = extra.successBg,
                                    fg = MaterialTheme.colorScheme.primary,
                                    emoji = "✅"
                                )
                            }

                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Şema rehberi: docs/KATALOG.md · " +
                                    "Örnek: catalog/uzak-katalog.json",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Teknik bilgi (katlanır)
        item {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showHelp = !showHelp }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (showHelp) "Teknik ayrıntıyı gizle" else "Katalog nereden geliyor?",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    AnimatedVisibility(visible = showHelp) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            Text(
                                text = "Uygulama, gömülü adresten (GitHub'da barındırılan " +
                                    "JSON dosyası) etkinlikleri 6 saatte bir kendiliğinden " +
                                    "getirir. İçerik cihaza kaydedilir; internet yoksa son " +
                                    "kayıtlı liste kullanılır. Toplanan kişisel veri yoktur.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Kaynak adresi",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = DefaultCatalogSources.PRIMARY_URL,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        if (vm.allActivities.size == Catalog.activities.size && vm.externalActivityCount == 0) {
            item {
                Spacer(Modifier.height(12.dp))
                EmptyCard(
                    "Bulut kataloğu henüz indirilmedi. İnternet bağlantısı olduğunda " +
                        "etkinlikler otomatik olarak listeye eklenir."
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun MiniAction(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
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
