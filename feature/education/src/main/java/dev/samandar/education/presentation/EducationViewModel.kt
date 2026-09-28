package dev.samandar.education.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.education.domain.model.Article
import dev.samandar.education.domain.usecase.GetArticlesUseCase
import dev.samandar.education.presentation.mvi.EducationEffect
import dev.samandar.education.presentation.mvi.EducationIntent
import dev.samandar.education.presentation.mvi.EducationState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EducationViewModel @Inject constructor(
    private val getArticlesUseCase: GetArticlesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(EducationState())
    val state: StateFlow<EducationState> = _state.asStateFlow()

    private val _effect = Channel<EducationEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        handleIntent(EducationIntent.LoadArticles)
    }

    fun handleIntent(intent: EducationIntent) {
        when (intent) {
            is EducationIntent.LoadArticles -> loadArticles(isRetry = false)
            is EducationIntent.Retry -> loadArticles(isRetry = true)
            is EducationIntent.ArticleClicked -> onArticleClicked(intent.articleId)
        }
    }

    private fun loadArticles(isRetry: Boolean) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = it.articles.isEmpty(),
                    isRefreshing = isRetry && it.articles.isNotEmpty(),
                    error = null
                )
            }

            getArticlesUseCase()
                .onSuccess { articles ->
                    _state.update {
                        it.copy(articles = articles, isLoading = false, isRefreshing = false, error = null)
                    }
                }
                .onFailure { throwable ->
                    val message = throwable.message ?: "Noma'lum xatolik yuz berdi"
                    _state.update {
                        it.copy(isLoading = false, isRefreshing = false, error = message)
                    }
                    if (it_articlesNotEmpty()) {
                        _effect.send(EducationEffect.ShowError(message))
                    }
                }
        }
    }

    // Ma'lum bir ID bo'yicha maqolani state'dan topib beruvchi funksiya
    fun getArticleById(articleId: String): StateFlow<Article?> =
        state
            .map { it.articles.find { article -> article.id == articleId } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = state.value.articles.find { it.id == articleId },
            )

    private fun it_articlesNotEmpty(): Boolean = _state.value.articles.isNotEmpty()

    private fun onArticleClicked(articleId: String) {
        val article = _state.value.articles.find { it.id == articleId }

        viewModelScope.launch {
            if (article?.isLocked == true) {
                _effect.send(EducationEffect.ShowError("Bu maqola hozircha qulflangan"))
            } else {
                _effect.send(EducationEffect.NavigateToArticleDetails(articleId))
            }
        }
    }
}