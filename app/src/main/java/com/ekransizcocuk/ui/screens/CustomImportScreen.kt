package com.ekransizcocuk.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.GhostButton
import com.ekransizcocuk.ui.components.InfoCard
import com.ekransizcocuk.ui.components.PrimaryButton
import com.ekransizcocuk.ui.components.SectionTitle
import com.ekransizcocuk.ui.theme.LocalExtraColors

/**
 * Başka bir velinin paylaştığı etkinlik kodunu yapıştırıp kütüphaneye ekleme ekranı.
 *
 * Kod `EC-ETKINLIK1:...` biçimindedir veya ham JSON olabilir. İçe aktarılan etkinlik
 * yeni bir kimlikle bu cihazın kişisel etkinliklerine eklenir; ağ bağlantısı gerekmez.
 */
@Composable
fun CustomImportScreen(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ContentPadding(bottom = 24),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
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
                        .clickable { vm.back() }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Etkinlik kodunu içe aktar",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            InfoCard(
                title = "Nasıl çalışır?",
                body = "Bir veli kendi etkinliğini sizinle paylaştıysa size “EC-ETKINLIK1:” ile " +
                    "başlayan bir kod göndermiştir. Kodu buraya yapıştırın; etkinlik kütüphanenize " +
                    "eklenir, çevrimdışı çalışır ve yalnızca bu cihazda saklanır.",
                bg = extra.successBg,
                fg = MaterialTheme.colorScheme.primary,
                emoji = "📥"
            )
        }

        item {
            SectionTitle("Etkinlik kodu")
            OutlinedTextField(
                value = vm.customImportText,
                onValueChange = vm::updateCustomImportText,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("EC-ETKINLIK1:… kodunu buraya yapıştırın") },
                minLines = 4,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }

        item {
            GhostButton(
                text = "📋 Panodan yapıştır",
                onClick = {
                    val clip = runCatching {
                        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        manager.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
                    }.getOrNull()
                    if (clip.isNullOrBlank()) {
                        vm.showToast("Pano boş görünüyor")
                    } else {
                        vm.updateCustomImportText(clip)
                    }
                }
            )
        }

        vm.customImportError?.let { error ->
            item {
                Text(
                    text = "⚠ $error",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            PrimaryButton(
                text = "📥 Etkinliği içe aktar",
                onClick = { vm.importCustomActivity() },
                enabled = vm.customImportText.isNotBlank()
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GhostButton(text = "Vazgeç", onClick = vm::back)
            }
        }
    }
}
