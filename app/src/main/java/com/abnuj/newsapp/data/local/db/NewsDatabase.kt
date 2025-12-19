package com.abnuj.newsapp.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.abnuj.newsapp.data.local.converter.NewsEntityConvertors
import com.abnuj.newsapp.data.local.entity.NewsEntity

@Database(entities = [NewsEntity::class], version = 1, exportSchema = false)
@TypeConverters(NewsEntityConvertors::class)
abstract class NewsDatabase() : RoomDatabase() {

    abstract fun getNewsDao(): NewsDao
}
