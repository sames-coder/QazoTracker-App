package dev.samandar.education.presentation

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
import dev.samandar.education.data.EducationArticle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
    article: EducationArticle,
    onBackClick: () -> Unit
) {
    var fontSize by remember { mutableFloatStateOf(16f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reading", style = MaterialTheme.typography.titleSmall) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                },
                actions = {
                    IconButton(onClick = { if (fontSize > 12f) fontSize-- }) { Icon(Icons.Default.Remove, null) }
                    Text("${fontSize.toInt()}", modifier = Modifier.padding(horizontal = 4.dp))
                    IconButton(onClick = { if (fontSize < 24f) fontSize++ }) { Icon(Icons.Default.Add, null) }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(article.title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Text(
                text = article.content,
                fontSize = fontSize.sp,
                lineHeight = (fontSize * 1.4).sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}