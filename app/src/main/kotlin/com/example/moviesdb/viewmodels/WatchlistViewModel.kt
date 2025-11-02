package com.example.moviesdb.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.moviesdb.database.TVShowDatabase
import com.example.moviesdb.models.TVShow
import io.reactivex.Completable
import io.reactivex.Flowable

class WatchlistViewModel(application: Application) : AndroidViewModel(application) {

    private val database = TVShowDatabase.getInstance(application)

    fun loadWatchlist(): Flowable<List<TVShow>> =
        database.tvShowDao().getWatchList()

    fun removeTVShowFromWatchlist(tvShow: TVShow): Completable =
        database.tvShowDao().removeFromWatchlist(tvShow)
}
