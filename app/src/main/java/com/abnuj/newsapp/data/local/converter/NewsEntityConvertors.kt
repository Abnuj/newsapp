package com.abnuj.newsapp.data.local.converter

import androidx.room.TypeConverter
import com.abnuj.newsapp.data.local.entity.Article
import com.google.gson.Gson

class NewsEntityConvertors {

    @TypeConverter
    fun fromArticles(article: Article): String{
        return Gson().toJson(article)
    }

    @TypeConverter
    fun toArticle(articleJson:String):Article{
        return Gson().fromJson(articleJson,Article::class.java)
    }

}