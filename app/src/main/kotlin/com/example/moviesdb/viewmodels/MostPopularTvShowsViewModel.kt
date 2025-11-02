package com.example.moviesdb.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.moviesdb.repositories.MostPopularTVShowsRepository
import com.example.moviesdb.responses.TVShowResponse

class MostPopularTvShowsViewModel : ViewModel() {
    private val repository = MostPopularTVShowsRepository()

    fun getMostPopularTvShows(page: Int): LiveData<TVShowResponse?> =
        repository.getMostPopularTvShows(page)
}
