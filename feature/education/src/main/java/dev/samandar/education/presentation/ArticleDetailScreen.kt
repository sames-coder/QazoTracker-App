package dev.samandar.education.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.designsystem.component.PremiumBackButton
import dev.samandar.education.domain.model.Article

private const val MIN_FONT_SIZE = 14f
private const val MAX_FONT_SIZE = 26f
private const val DEFAULT_FONT_SIZE = 17f
private const val FONT_STEP = 1f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationDetailScreen(
    article: Article?,
    onBackClick: () -> Unit,
) {
    var fontSize by remember { mutableFloatStateOf(DEFAULT_FONT_SIZE) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DetailTopBar(
                fontSize = fontSize,
                onFontSizeChange = { fontSize = it },
                onBackClick = onBackClick,
                fontControlsEnabled = article != null
            )
        }
    ) { padding ->
        when {
            article == null -> DetailNotFound(paddingValues = padding, onBackClick = onBackClick)
            article.isLocked -> DetailLocked(paddingValues = padding, onBackClick = onBackClick)
            else -> DetailContent(
                article = article,
                fontSize = fontSize,
                paddingValues = padding
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTopBar(
    fontSize: Float,
    onFontSizeChange: (Float) -> Unit,
    onBackClick: () -> Unit,
    fontControlsEnabled: Boolean,
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                "O'qish",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        },
        navigationIcon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .padding(start = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                PremiumBackButton(onClick = onBackClick)
            }
        },
        actions = {
            AnimatedVisibility(visible = fontControlsEnabled, enter = fadeIn(), exit = fadeOut()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (fontSize > MIN_FONT_SIZE) onFontSizeChange(fontSize - FONT_STEP) },
                        enabled = fontSize > MIN_FONT_SIZE
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Shriftni kichraytirish")
                    }
                    Text(
                        text = "${fontSize.toInt()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                    IconButton(
                        onClick = { if (fontSize < MAX_FONT_SIZE) onFontSizeChange(fontSize + FONT_STEP) },
                        enabled = fontSize < MAX_FONT_SIZE
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Shriftni kattalashtirish")
                    }
                    Spacer(Modifier.width(4.dp))
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun DetailContent(
    article: Article,
    fontSize: Float,
    paddingValues: PaddingValues,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        if (article.categories.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                article.categories.forEach { category ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary.copy(0.1f),
                    ) {
                        Text(
                            category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        Text(
            article.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Outlined.Timer,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f)
                )
                Text(
                    "${article.readTimeMin} daqiqa",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Outlined.RemoveRedEye,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f)
                )
                Text(
                    article.viewCount,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
        ) {
            Spacer(Modifier.height(1.dp))
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = article.description,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = (fontSize * 1.3).sp
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = article.content,
            fontSize = fontSize.sp,
            lineHeight = (fontSize * 1.6).sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(40.dp))
    }
}


@Composable
private fun DetailLocked(
    paddingValues: PaddingValues,
    onBackClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        ) {
            Icon(
                Icons.Outlined.Lock,
                contentDescription = null,
                modifier = Modifier
                    .padding(18.dp)
                    .size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Bu maqola qulflangan",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Ushbu material hozircha mavjud emas. Tez orada ochiladi.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.6f),
            textAlign = TextAlign.Center
        )
    }
}


@Composable
private fun DetailNotFound(
    paddingValues: PaddingValues,
    onBackClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
            Spacer(Modifier.height(16.dp))
            Text(
                "Maqola qidirilmoqda...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.6f)
            )
        }
    }
}