package com.example.moviesdb.network

import com.example.moviesdb.responses.TVShowDetailsResponse
import com.example.moviesdb.responses.TVShowResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("most-popular")
    fun getMostPopularTvShows(@Query("page") page: Int): Call<TVShowResponse>

    @GET("show-details")
    fun getTVShowDetails(@Query("q") tvShowId: String): Call<TVShowDetailsResponse>

    @GET("search")
    fun searchTVShow(@Query("q") query: String, @Query("page") page: Int): Call<TVShowResponse>
}
