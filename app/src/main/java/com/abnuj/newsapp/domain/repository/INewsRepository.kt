package com.abnuj.newsapp.domain.repository

import com.abnuj.newsapp.data.local.entity.Article
import kotlinx.coroutines.flow.Flow

interface INewsRepository {
    fun getAllNews(): Flow<List<Article>>
}