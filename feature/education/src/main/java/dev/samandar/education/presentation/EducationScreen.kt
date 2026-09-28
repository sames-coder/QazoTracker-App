/*
package dev.samandar.education.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.core.designsystem.component.ComingSoonBanner
import dev.samandar.core.designsystem.component.FeatureCard
import dev.samandar.core.designsystem.component.TopBar
import dev.samandar.core.designsystem.motion.QazoScreenReveal
import dev.samandar.education.R
import dev.samandar.education.data.EducationArticle

// ── Data ──────────────────────────────────────────────────

data class ArticleCategory(val label: String, val color: Color, val textColor: Color)

data class PreviewArticle(
    val title: String,
    val description: String,
    val readTimeMin: Int,
    val viewCount: String,
    val categories: List<ArticleCategory>,
)

// ── Screen ────────────────────────────────────────────────

@Composable
fun EducationScreen(
    articles: List<EducationArticle>,
    onBack: () -> Unit,
    onArticleClick: (EducationArticle) -> Unit,

) {
    EducationComingSoon(
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun EducationComingSoon(
    onBack: () -> Unit = {},
) {
    val scroll = rememberScrollState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopBar(
                scrollValue = scroll.value,
                onBack = onBack,
                title = R.string.edu_title,
                subtitle = R.string.edu_subtitle,
            )
        }
    ) { padding ->
        CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scroll)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(16.dp))

                // Coming soon banner
                ComingSoonBanner(
                    icon = Icons.Outlined.MenuBook,
                    description = stringResource(R.string.edu_coming_soon_desc)
                )

                Spacer(Modifier.height(16.dp))

                // Section title
                SectionTitle(stringResource(R.string.edu_popular_guides))

                Spacer(Modifier.height(12.dp))

                // Preview article cards
                PreviewArticleCards()

                Spacer(Modifier.height(28.dp))

                // Features section title
                SectionTitle(stringResource(R.string.edu_features_title))

                Spacer(Modifier.height(12.dp))

                // Feature list
                val features = listOf(
                    Triple(
                        Icons.Outlined.MenuBook,
                        stringResource(R.string.edu_feature_guides_title),
                        stringResource(R.string.edu_feature_guides_desc)
                    ),
                    Triple(
                        Icons.Outlined.Mosque,
                        stringResource(R.string.edu_feature_fiqh_title),
                        stringResource(R.string.edu_feature_fiqh_desc)
                    ),
                    Triple(
                        Icons.Outlined.Search,
                        stringResource(R.string.edu_feature_search_title),
                        stringResource(R.string.edu_feature_search_desc)
                    ),
                    Triple(
                        Icons.Outlined.Bookmarks,
                        stringResource(R.string.edu_feature_bookmarks_title),
                        stringResource(R.string.edu_feature_bookmarks_desc)
                    ),
                )
                features.forEachIndexed { i, (icon, title, desc) ->
                    FeatureCard(icon = icon, title = title, description = desc, index = i)
                    if (i < features.lastIndex) Spacer(Modifier.height(8.dp))
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

// ── Coming soon banner ────────────────────────────────────

// ── Section title ─────────────────────────────────────────

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 2.dp)
    )
}

// ── Preview article cards ──────────────────────────────────

@Composable
private fun PreviewArticleCards() {
    val articles = listOf(
        PreviewArticle(
            title = stringResource(R.string.edu_preview_title_1),
            description = stringResource(R.string.edu_preview_desc_1),
            readTimeMin = 8,
            viewCount = "2.4k",
            categories = listOf(
                ArticleCategory("Asosiy", Color(0xFFE6F1FB), Color(0xFF185FA5)),
                ArticleCategory("Boshlang'ich", Color(0xFFEAF3DE), Color(0xFF3B6D11)),
            )
        ),
        PreviewArticle(
            title = stringResource(R.string.edu_preview_title_2),
            description = stringResource(R.string.edu_preview_desc_2),
            readTimeMin = 12,
            viewCount = "1.8k",
            categories = listOf(
                ArticleCategory("Fiqh", Color(0xFFFAEEDA), Color(0xFF854F0B)),
                ArticleCategory("O'rta daraja", Color(0xFFEEEDFE), Color(0xFF534AB7)),
            )
        ),
        PreviewArticle(
            title = "Tahorat va uning shartlari",
            description = "To'g'ri tahorat olish tartibi, buzuvchi holatlari va tahorat haqida umumiy bilimlar.",
            readTimeMin = 6,
            viewCount = "3.1k",
            categories = listOf(
                ArticleCategory("Amaliy", Color(0xFFE1F5EE), Color(0xFF0F6E56)),
            )
        ),
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        articles.forEach { article ->
            ArticlePreviewCard(article)
        }
    }
}

@Composable
private fun ArticlePreviewCard(article: PreviewArticle) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.3f))
    ) {
        Box {
            Column(Modifier.padding(18.dp)) {

                // Category badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    article.categories.forEach { cat ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = cat.color
                        ) {
                            Text(
                                cat.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = cat.textColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Title
                Text(
                    article.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(6.dp))

                // Description
                Text(
                    article.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.55f),
                    lineHeight = 19.sp
                )

                Spacer(Modifier.height(14.dp))

                // Footer: read time + views
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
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
                            "${article.viewCount} ko'rildi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f)
                        )
                    }
                }
            }

            // Lock overlay (top-right)
            Icon(
                Icons.Outlined.Lock,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .size(15.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.35f)
            )
        }
    }
}

// ── Feature card ──────────────────────────────────────────
*/



package dev.samandar.education.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.core.designsystem.component.TopBar
import dev.samandar.core.designsystem.motion.QazoScreenReveal
import dev.samandar.education.R
import dev.samandar.education.presentation.components.EducationContent
import dev.samandar.education.presentation.mvi.EducationEffect

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun EducationScreen(
    onBack: (() -> Unit)? = null,
    onNavigateToDetail: (String) -> Unit,
    viewModel: EducationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is EducationEffect.NavigateToArticleDetails -> onNavigateToDetail(effect.articleId)
                is EducationEffect.ShowError -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopBar(
                scrollValue = 0,
                onBack = onBack,
                title = R.string.edu_title,
                subtitle = R.string.edu_subtitle,
            )
        },
    ) { padding ->
        CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
            QazoScreenReveal(index = 0) {
                EducationContent(
                    state = state,
                    paddingValues = padding,
                    onIntent = viewModel::handleIntent,
                )
            }
        }
    }
}
