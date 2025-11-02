package com.example.moviesdb.listeners

import com.example.moviesdb.models.TVShow

fun interface TVShowsListener {
    fun onTVShowClicked(tvShow: TVShow)
}
