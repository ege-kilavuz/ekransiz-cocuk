package com.ekransizcocuk.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.data.AgeGroup
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Material
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.components.ContentPadding
import com.ekransizcocuk.ui.components.GhostButton
import com.ekransizcocuk.ui.components.InfoCard
import com.ekransizcocuk.ui.components.PrimaryButton
import com.ekransizcocuk.ui.components.SectionTitle
import com.ekransizcocuk.ui.components.SelectChip
import com.ekransizcocuk.ui.theme.LocalExtraColors

/**
 * Ebeveynin kendi etkinliğini eklediği/düzenlediği form.
 *
 * Zorunlu alanlar başlık, yaş grubu ve en az bir adımdır; diğerleri boş bırakılırsa
 * uygun varsayılanlar atanır. Kaydedilen etkinlik listeye, favorilere, günlüğe ve
 * güvenlik uyarılarına hemen dahil olur; tüm veriler cihazda kalır.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomActivityScreen(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    val editing = vm.editingCustom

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
                    text = if (editing) "Etkinliği düzenle" else "Kendi etkinliğini ekle",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            InfoCard(
                title = "Nasıl çalışır?",
                body = "Evde yaptığınız bir oyunu tarif edin. Kaydettiğinizde etkinlik " +
                    "kütüphanenize eklenir; çocuğunuzun yaşına göre listelenir, günlüğe " +
                    "yazılır ve malzemesine göre güvenlik uyarıları gösterilir. " +
                    "Yalnızca bu cihazda saklanır.",
                bg = extra.successBg,
                fg = MaterialTheme.colorScheme.primary,
                emoji = "💡"
            )
        }

        item {
            SectionTitle("Etkinliğin adı")
            FormField(
                value = vm.customTitle,
                onValueChange = vm::updateCustomTitle,
                placeholder = "Örn: Duygu kavanozu",
                singleLine = true
            )
        }

        item {
            SectionTitle("Hangi yaşlara uygun?")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AgeGroup.entries.forEachIndexed { index, age ->
                    SelectChip(
                        label = age.label,
                        selected = index in vm.customAges,
                        onClick = { vm.toggleCustomAge(index) }
                    )
                }
            }
            if (0 in vm.customAges) {
                Text(
                    text = "1 yaş altı seçili olduğu için küçük parçalı malzemeler gizlendi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        item {
            SectionTitle("Gelişim alanı")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Domain.entries.forEach { domain ->
                    SelectChip(
                        label = "${domain.emoji} ${domain.label}",
                        selected = vm.customDomain == domain,
                        onClick = { vm.chooseCustomDomain(domain) }
                    )
                }
            }
        }

        item {
            SectionTitle("Malzemeler (isteğe bağlı)")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Material.entries
                    .filter { !(0 in vm.customAges && it.smallPart) }
                    .forEach { material ->
                        SelectChip(
                            label = "${material.emoji} ${material.label}",
                            selected = material in vm.customMaterials,
                            onClick = { vm.toggleCustomMaterial(material) }
                        )
                    }
            }
        }

        item {
            SectionTitle("Adımlar")
            Text(
                text = "Her satıra bir adım yazın. En az bir adım zorunludur.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            FormField(
                value = vm.customSteps,
                onValueChange = vm::updateCustomSteps,
                placeholder = "1. Kavanozu yıkayıp kurulayın\n2. Renkli kâğıtları kesin\n3. Çocukla birlikte yüz ifadeleri çizin",
                singleLine = false,
                minLines = 4
            )
        }

        item {
            SectionTitle("Kazanımlar (isteğe bağlı)")
            FormField(
                value = vm.customGains,
                onValueChange = vm::updateCustomGains,
                placeholder = "Virgülle ayırın: duyguları adlandırma, ince motor",
                singleLine = true
            )
        }

        item {
            SectionTitle("Kök değer (isteğe bağlı)")
            FormField(
                value = vm.customValue,
                onValueChange = vm::updateCustomValue,
                placeholder = "Örn: Merak, sabır, paylaşma",
                singleLine = true
            )
        }

        item {
            SectionTitle("Ebeveyn ipucu (isteğe bağlı)")
            FormField(
                value = vm.customTip,
                onValueChange = vm::updateCustomTip,
                placeholder = "Çocuğunuza nasıl eşlik edeceğinize dair kısa bir not",
                singleLine = false,
                minLines = 2
            )
        }

        vm.customError?.let { error ->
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
            Spacer(Modifier.height(10.dp))
            PrimaryButton(
                text = if (editing) "💾 Değişiklikleri kaydet" else "💾 Etkinliği kaydet",
                onClick = { vm.saveCustomActivity() }
            )
            Spacer(Modifier.height(6.dp))
            GhostButton(text = "Vazgeç", onClick = vm::back)
        }
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else minLines,
        shape = RoundedCornerShape(18.dp),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            imeAction = if (singleLine) ImeAction.Next else ImeAction.Default
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}
