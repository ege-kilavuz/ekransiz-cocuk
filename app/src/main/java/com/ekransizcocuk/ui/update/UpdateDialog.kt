package com.ekransizcocuk.ui.update

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ekransizcocuk.ui.components.GhostButton
import com.ekransizcocuk.ui.components.PrimaryButton
import kotlin.math.roundToInt

/**
 * Uygulama içi güncelleme penceresi: denetim, indirme, kurulum ve hata durumlarını gösterir.
 * Görünürlük [UpdateController.visible] üzerinden yönetilir.
 */
@Composable
fun UpdateDialog(controller: UpdateController) {
    if (!controller.visible) return

    val state = controller.state
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    Dialog(onDismissRequest = { controller.dismiss() }) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = colors.surface,
            shadowElevation = 18.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "⬆️ Uygulama güncellemesi",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Şu anki sürüm: v${controller.currentVersion}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(Modifier.height(14.dp))

                when (state) {
                    UpdateState.Idle, UpdateState.Checking -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.size(10.dp))
                            Text("Yeni sürüm denetleniyor…", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    UpdateState.UpToDate -> {
                        Text("✅ Uygulamanız güncel", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "En son sürümü kullanıyorsunuz (v${controller.currentVersion}).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    is UpdateState.Available -> {
                        AvailableContent(state, controller)
                    }

                    is UpdateState.Downloading -> {
                        val percent = (state.progress * 100).roundToInt().coerceIn(0, 100)
                        Text(
                            text = "Yeni sürüm indiriliyor: v${state.info.versionName}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { state.progress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp),
                            color = colors.primary,
                            trackColor = colors.outline
                        )
                        Text(
                            text = buildString {
                                append("%$percent indirildi")
                                if (state.info.sizeLabel.isNotEmpty()) append(" · ${state.info.sizeLabel}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    is UpdateState.Ready -> {
                        Text("✅ İndirme tamamlandı", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "v${state.info.versionName} kuruluma hazır. “Kur”a basınca Android'in " +
                                "kurulum ekranı açılır.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                            !context.packageManager.canRequestPackageInstalls()
                        if (needsPermission) {
                            Text(
                                text = "⚠️ Bilinmeyen kaynaklardan yükleme izni gerekiyor. “Kur” dediğinizde " +
                                    "ayarlara yönlendirileceksiniz; izni açıp geri dönün ve tekrar “Kur”a basın.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.tertiary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        } else {
                            Text(
                                text = "Kurulum ekranı açılmazsa ayarlardan bu uygulama için " +
                                    "“Bilinmeyen kaynaklardan yükleme” iznini açıp tekrar deneyin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }

                    is UpdateState.Failed -> {
                        Text("⚠️ Güncelleme yapılamadı", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                when (state) {
                    UpdateState.Idle, UpdateState.Checking -> {
                        GhostButton(text = "Vazgeç", onClick = controller::dismiss)
                    }

                    UpdateState.UpToDate -> {
                        PrimaryButton(text = "Tamam", onClick = controller::dismiss)
                    }

                    is UpdateState.Available -> {
                        PrimaryButton(
                            text = "⬇️ İndir ve kur" + if (state.info.sizeLabel.isNotEmpty()) " (${state.info.sizeLabel})" else "",
                            onClick = controller::download
                        )
                        Spacer(Modifier.height(6.dp))
                        GhostButton(text = "Şimdi değil", onClick = controller::dismiss)
                        GhostButton(text = "Sürüm sayfasını aç", onClick = controller::openReleasePage)
                    }

                    is UpdateState.Downloading -> {
                        GhostButton(text = "İndirmeyi iptal et", onClick = controller::dismiss)
                    }

                    is UpdateState.Ready -> {
                        PrimaryButton(text = "📲 Kur", onClick = controller::install)
                        Spacer(Modifier.height(6.dp))
                        GhostButton(text = "Sonra", onClick = controller::dismiss)
                    }

                    is UpdateState.Failed -> {
                        PrimaryButton(text = "🔄 Tekrar dene", onClick = controller::retry)
                        Spacer(Modifier.height(6.dp))
                        GhostButton(text = "Sürüm sayfasını aç", onClick = controller::openReleasePage)
                        GhostButton(text = "Kapat", onClick = controller::dismiss)
                    }
                }
            }
        }
    }
}

@Composable
private fun AvailableContent(state: UpdateState.Available, controller: UpdateController) {
    val info = state.info
    val colors = MaterialTheme.colorScheme

    Text(
        text = "🎉 Yeni sürüm hazır: v${info.versionName}",
        style = MaterialTheme.typography.titleMedium
    )
    if (info.apkSize > 0) {
        Text(
            text = "İndirme boyutu: ${info.sizeLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
    if (info.notes.isNotBlank()) {
        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            SelectionContainer {
                Text(
                    text = info.notes.trim(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurface,
                    modifier = Modifier
                        .heightIn(max = 190.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                )
            }
        }
    }
    Text(
        text = "Güncelleme uygulamanın içinden indirilir; verileriniz silinmez.",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Medium,
        color = colors.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp)
    )
}
