package com.abnuj.newsapp.data.remote.model


data class NewsDto(
    val status: String?,
    val totalResults: Long?,
    val articles: List<ArticleDto>?,
)

data class ArticleDto(
    val source: SourceDto?,
    val author: String?,
    val title: String?,
    val description: String?,
    val url: String?,
    val urlToImage: String?,
    val publishedAt: String?,
    val content: String?,
)

data class SourceDto(
    val id: String?,
    val name: String?,
)

