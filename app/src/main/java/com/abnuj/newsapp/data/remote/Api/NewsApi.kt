package com.abnuj.newsapp.data.remote.Api

import com.abnuj.newsapp.core.AppConstants
import com.abnuj.newsapp.data.remote.model.NewsDto
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
    companion object {
        const val BASE_URL = "https://newsapi.org/v2/"
    }

    @GET("everything")
    suspend fun getEverything(
        @Query("q") query: String,
        @Query("from") fromDate: String,
        @Query("sortBy") sortyBy: String,
        @Query("apiKey") apiKey: String = AppConstants.NEWS_API_KEY
    ): NewsDto

}