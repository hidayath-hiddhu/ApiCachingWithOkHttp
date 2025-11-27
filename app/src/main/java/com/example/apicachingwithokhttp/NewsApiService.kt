package com.example.apicachingwithokhttp

import retrofit2.http.GET

interface NewsApiService {
    @GET("newsapi.org/v2/top-headlines?country=us&apiKey=4ce6140fc8824d7b8b24da6f8e375f8c") // endPoint
    suspend fun getTopHeadlines(): NewsResponse
}