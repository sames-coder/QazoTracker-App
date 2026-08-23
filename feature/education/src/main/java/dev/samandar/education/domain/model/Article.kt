package dev.samandar.education.domain.model


data class Article(
    val id: String,
    val title: String,
    val description: String,
    val content: String,
    val categories: List<String>,
    val readTimeMin: Int,
    val viewCount: String,
    val isLocked: Boolean
)