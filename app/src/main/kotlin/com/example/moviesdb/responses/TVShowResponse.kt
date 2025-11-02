package com.example.moviesdb.responses

import com.example.moviesdb.models.TVShow
import com.google.gson.annotations.SerializedName

data class TVShowResponse(
    @SerializedName("total")
    val total: Int = 0,
    @SerializedName("page")
    val page: Int = 0,
    @SerializedName("pages")
    val pages: Int = 0,
    @SerializedName("tv_shows")
    val tvShows: List<TVShow>? = null
)
