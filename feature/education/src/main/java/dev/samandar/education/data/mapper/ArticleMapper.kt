package dev.samandar.education.data.mapper

import dev.samandar.education.domain.model.Article
import dev.samandar.network.educationnetwork.dto.ArticleDto


fun ArticleDto.toDomain(): Article {
    return Article(
        id = id,
        title = title,
        description = description,
        content = content,
        categories = categories,
        readTimeMin = readTimeMin,
        viewCount = viewCount,
        isLocked = isLocked
    )
}