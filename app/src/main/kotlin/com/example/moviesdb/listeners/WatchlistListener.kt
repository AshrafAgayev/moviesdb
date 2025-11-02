package com.example.moviesdb.listeners

import com.example.moviesdb.models.TVShow

interface WatchlistListener {
    fun onTVShowClicked(tvShow: TVShow)
    fun removeTVShowFromWatchlist(tvShow: TVShow, position: Int)
}
