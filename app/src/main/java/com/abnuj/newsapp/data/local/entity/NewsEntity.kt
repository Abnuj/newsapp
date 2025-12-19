package com.abnuj.newsapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "news_table")
data class NewsEntity(
    @PrimaryKey(autoGenerate = true)
    val _id: Int = 0,
    val status: String = "",
    val totalResults: Long = 0L,
    val articles: List<Article>,
)

data class Article(
    val author: String = "",
    val source: Source = Source(),
    val title: String = "",
    val description: String = "",
    val url: String = "",
    val urlToImage: String = "",
    val publishedAt: String = "",
    val content: String = "",
)

data class Source(
    val id: String = "",
    val name: String = "",
)