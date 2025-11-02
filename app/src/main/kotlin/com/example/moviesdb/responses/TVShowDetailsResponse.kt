package com.example.moviesdb.responses

import com.example.moviesdb.models.TVShowDetails
import com.google.gson.annotations.SerializedName

data class TVShowDetailsResponse(
    @SerializedName("tvShow")
    val tvShow: TVShowDetails? = null
)
