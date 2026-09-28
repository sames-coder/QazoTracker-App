package dev.samandar.education.presentation

import android.R.attr.navigationIcon
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.designsystem.component.PremiumBackButton
import dev.samandar.core.designsystem.motion.QazoScreenReveal
import dev.samandar.education.domain.model.Article

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ArticleDetailScreen(
    article: Article,
    onBackClick: () -> Unit
) {
    var fontSize by remember { mutableFloatStateOf(16f) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("O'qish",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground) },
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
                    IconButton(onClick = { if (fontSize > 12f) fontSize-- }) { Icon(Icons.Default.Remove, null) }
                    Text("${fontSize.toInt()}", modifier = Modifier.padding(horizontal = 4.dp),style = MaterialTheme.typography.bodyMedium)
                    IconButton(onClick = { if (fontSize < 24f) fontSize++ }) { Icon(Icons.Default.Add, null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                )
            )
        }
    ) { padding ->
        CompositionLocalProvider(
            LocalOverscrollConfiguration provides null
        ){
            QazoScreenReveal(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(article.title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = article.content,
                        fontSize = fontSize.sp,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = (fontSize * 1.4).sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
