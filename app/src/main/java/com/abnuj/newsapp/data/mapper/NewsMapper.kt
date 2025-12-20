package com.abnuj.newsapp.data.mapper

import com.abnuj.newsapp.data.local.entity.Article
import com.abnuj.newsapp.data.local.entity.NewsEntity
import com.abnuj.newsapp.data.local.entity.Source
import com.abnuj.newsapp.data.remote.model.ArticleDto
import com.abnuj.newsapp.data.remote.model.NewsDto

fun NewsDto.toNewsEntity(): NewsEntity {
    val articles = this.articles?.map { it.toArticle() } ?: emptyList()
    return NewsEntity(
        status = this.status ?: "",
        totalResults = this.totalResults ?: 0L,
        articles = articles
    )
}

fun ArticleDto.toArticle(): Article {
    val source: Source = this.source?.let { Source(it.id ?: "", it.name ?: "") } ?: Source("","")
    return Article(
        source,
        author ?: "",
        title ?: "",
        description ?: "",
        url ?: "",
        urlToImage ?: "",
        publishedAt ?: "",
        content ?: ""
    )
}