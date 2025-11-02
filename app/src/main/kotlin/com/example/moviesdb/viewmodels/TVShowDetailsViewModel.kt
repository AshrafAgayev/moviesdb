package com.example.moviesdb.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.moviesdb.database.TVShowDatabase
import com.example.moviesdb.models.TVShow
import com.example.moviesdb.repositories.TVShowDetailsRepository
import com.example.moviesdb.responses.TVShowDetailsResponse
import io.reactivex.Completable
import io.reactivex.Flowable

class TVShowDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TVShowDetailsRepository()
    private val database = TVShowDatabase.getInstance(application)

    fun getTVShowDetails(tvShowId: String): LiveData<TVShowDetailsResponse?> =
        repository.getTvShowDetails(tvShowId)

    fun addToWatchlist(tvShow: TVShow): Completable =
        database.tvShowDao().addToWatchList(tvShow)

    fun getTVShowFromWatchlist(tvShowId: String): Flowable<TVShow> =
        database.tvShowDao().getTVShowFromWatchlist(tvShowId)

    fun removeFromWatchlist(tvShow: TVShow): Completable =
        database.tvShowDao().removeFromWatchlist(tvShow)
}
