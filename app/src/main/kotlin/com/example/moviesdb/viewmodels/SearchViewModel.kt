package com.example.moviesdb.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.moviesdb.repositories.SearchTVShowRepository
import com.example.moviesdb.responses.TVShowResponse

class SearchViewModel : ViewModel() {
    private val repository = SearchTVShowRepository()

    fun searchTVShow(query: String, page: Int): LiveData<TVShowResponse?> =
        repository.searchTVShow(query, page)
}
