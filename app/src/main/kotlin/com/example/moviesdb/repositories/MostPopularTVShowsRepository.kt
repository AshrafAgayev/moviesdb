package com.example.moviesdb.repositories

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.moviesdb.network.ApiClient
import com.example.moviesdb.network.ApiService
import com.example.moviesdb.responses.TVShowResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MostPopularTVShowsRepository {

    private val apiService: ApiService by lazy {
        ApiClient.retrofit.create(ApiService::class.java)
    }

    fun getMostPopularTvShows(page: Int): LiveData<TVShowResponse?> {
        val data = MutableLiveData<TVShowResponse?>()
        apiService.getMostPopularTvShows(page).enqueue(object : Callback<TVShowResponse> {
            override fun onResponse(
                call: Call<TVShowResponse>,
                response: Response<TVShowResponse>
            ) {
                data.value = response.body()
            }

            override fun onFailure(call: Call<TVShowResponse>, t: Throwable) {
                data.value = null
            }
        })
        return data
    }
}
