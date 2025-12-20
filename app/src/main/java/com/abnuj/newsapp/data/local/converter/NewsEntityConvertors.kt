package com.abnuj.newsapp.data.local.converter

import androidx.room.TypeConverter
import com.abnuj.newsapp.data.local.entity.Article
import com.abnuj.newsapp.data.local.entity.Source
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class NewsEntityConvertors {

    @TypeConverter
    fun fromArticlesList(articles: List<Article>): String {
        return Gson().toJson(articles)
    }

    @TypeConverter
    fun toArticlesList(articlesJson: String): List<Article> {
        val listType = object : TypeToken<List<Article>>() {}.type
        return Gson().fromJson(articlesJson, listType)
    }

    @TypeConverter
    fun fromSource(source: Source): String {
        return Gson().toJson(source)
    }

    @TypeConverter
    fun toSource(sourceJson: String): Source {
        return Gson().fromJson(sourceJson, Source::class.java)
    }
}