package dev.samandar.feature.onboarding.presentation.screen.components.introStep

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.designsystem.R


@Composable
fun IntroStep() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.islam),
            contentDescription = null,
            modifier = Modifier
                .size(80.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(22.dp),
                    clip = false
                )
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.primary)
        )

        Spacer(Modifier.height(32.dp))

        Text(
            text = "Qazo Tracker",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "O'qilmay qolgan namozlaringizni tizimlashtirish va ishonchli hisoblab borish.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.8f),
            textAlign = TextAlign.Center,
            lineHeight = 26.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(48.dp))

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PremiumFeatureItem(
                icon = R.drawable.calculator_ic,
                title = "Avtomatik hisoblash",
                subtitle = "Qazo kunlarini aniq hisoblaydi"
            )
            PremiumFeatureItem(
                icon = R.drawable.plan_ic,
                title = "Sanoq va reja",
                subtitle = "Har bir namoz uchun shaxsiy reja"
            )
            PremiumFeatureItem(
                icon = R.drawable.monitoring_ic,
                title = "Kunlik kuzatuv",
                subtitle = "Bajarilgan qazolarni belgilab borish"
            )
        }
    }
}