package com.ekransizcocuk.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.components.AgePicker
import com.ekransizcocuk.ui.components.InfoCard
import com.ekransizcocuk.ui.components.PrimaryButton
import com.ekransizcocuk.ui.theme.LocalExtraColors

/**
 * İlk açılış tanıtımı: uygulamanın ne yaptığını, reklamsız/çevrimdışı olduğunu ve
 * verilerin cihazda kaldığını anlatır; son adımda yaş grubu seçilir.
 */
@Composable
fun OnboardingScreen(vm: AppViewModel) {
    val extra = LocalExtraColors.current
    var step by rememberSaveable { mutableIntStateOf(0) }
    var selectedAge by rememberSaveable { mutableIntStateOf(vm.ageIndex) }
    val lastStep = 2

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            StepDots(current = step, total = lastStep + 1)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center
            ) {
                when (step) {
                    0 -> WelcomeStep()
                    1 -> HowItWorksStep()
                    else -> AgeStep(
                        selectedAge = selectedAge,
                        onSelect = { selectedAge = it },
                        extraIndigo = extra.indigo,
                        extraIndigoBg = extra.indigoBg
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    Box(modifier = Modifier.weight(1f)) {
                        com.ekransizcocuk.ui.components.GhostButton(
                            text = "Geri",
                            onClick = { step -= 1 }
                        )
                    }
                }
                Box(modifier = Modifier.weight(if (step > 0) 2f else 1f)) {
                    PrimaryButton(
                        text = if (step == lastStep) "Başlayalım 🌱" else "Devam",
                        onClick = {
                            if (step == lastStep) {
                                vm.completeOnboarding(selectedAge)
                            } else {
                                step += 1
                            }
                        }
                    )
                }
            }
            Text(
                text = "Reklamsız · Çevrimdışı · KVKK anonim",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            )
        }
    }
}

@Composable
private fun StepDots(current: Int, total: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (index == current) 22.dp else 8.dp, 8.dp)
                    .background(
                        color = if (index == current) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        shape = CircleShape
                    )
            )
        }
    }
}

@Composable
private fun WelcomeStep() {
    val extra = LocalExtraColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "🌱", fontSize = 64.sp)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "EkransızÇocuk",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "6 ay – 6 yaş için ekransız oyun rehberi",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FeaturePill("🚫 Reklamsız")
            FeaturePill("📴 Çevrimdışı")
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FeaturePill("🔒 Veri cihazda")
            FeaturePill("👨‍👩‍👧 Ebeveyn odaklı")
        }
        Spacer(Modifier.height(22.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = extra.indigoBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Çocuğunuzun ruh haline ve yaşına uygun oyunları saniyeler içinde bulun; " +
                    "malzemeler evde varsa hemen başlayın.",
                style = MaterialTheme.typography.bodyMedium,
                color = extra.indigo,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
private fun FeaturePill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun HowItWorksStep() {
    val extra = LocalExtraColors.current
    Column {
        Text(
            text = "Nasıl çalışır?",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        InfoCard(
            title = "1 · Ruh halini seçin",
            body = "Enerjik, hırçın ya da sıkılmış… Uygulama o ana uygun oyunları öne çıkarır.",
            bg = extra.indigoBg,
            fg = extra.indigo,
            emoji = "🌊"
        )
        Spacer(Modifier.height(10.dp))
        InfoCard(
            title = "2 · Evdeki malzemeleri işaretleyin",
            body = "“Evde ne var?” tersine filtre, eksik malzemeli oyunları gizler; hazırlık süresini gösterir.",
            bg = MaterialTheme.colorScheme.primaryContainer,
            fg = MaterialTheme.colorScheme.onPrimaryContainer,
            emoji = "🧺"
        )
        Spacer(Modifier.height(10.dp))
        InfoCard(
            title = "3 · Oynayın ve karneye ekleyin",
            body = "Adım adım yönergeler, yaşa uygun odak sayacı ve haftalık gelişim karneyi sizi bekliyor.",
            bg = MaterialTheme.colorScheme.surfaceVariant,
            fg = MaterialTheme.colorScheme.onSurfaceVariant,
            emoji = "📊"
        )
    }
}

@Composable
private fun AgeStep(
    selectedAge: Int,
    onSelect: (Int) -> Unit,
    extraIndigo: androidx.compose.ui.graphics.Color,
    extraIndigoBg: androidx.compose.ui.graphics.Color
) {
    Column {
        Text(
            text = "Çocuğunuz kaç yaşında?",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Yaş grubunu seçin; oyun listesi ve odak süresi buna göre ayarlanır. " +
                "Daha sonra ana ekrandan değiştirebilirsiniz.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
        )
        AgePicker(ageIndex = selectedAge, onSelect = onSelect)
        Spacer(Modifier.height(24.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = extraIndigoBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🔒 Gizlilik sözü",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = extraIndigo
                )
                Text(
                    text = "İsim, fotoğraf, konum veya hesap istemiyoruz. Tüm veriler yalnızca " +
                        "bu cihazda saklanır, sunucuya gönderilmez. Yedeği istediğinizde kendiniz alırsınız.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extraIndigo,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}
