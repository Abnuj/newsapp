package com.abnuj.newsapp.data.local.db

import androidx.room.Dao
import androidx.room.Query
import com.abnuj.newsapp.data.local.entity.NewsEntity
import kotlinx.coroutines.flow.Flow



@Dao
interface NewsDao {

    @Query("SELECT * FROM news_table")
    fun getAllNews(): Flow<List<NewsEntity>>

}