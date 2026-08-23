package dev.samandar.network.educationnetwork.dto

import com.google.gson.annotations.SerializedName

data class JsonBinResponseDto(
    @SerializedName("record") val record: InnerRecordDto
)

data class InnerRecordDto(
    @SerializedName("record") val record: ArticleRecordDto
)

data class ArticleRecordDto(
    @SerializedName("articles") val articles: List<ArticleDto>
)

data class ArticleDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("content") val content: String,
    @SerializedName("categories") val categories: List<String>,
    @SerializedName("readTimeMin") val readTimeMin: Int,
    @SerializedName("viewCount") val viewCount: String,
    @SerializedName("isLocked") val isLocked: Boolean = false
)