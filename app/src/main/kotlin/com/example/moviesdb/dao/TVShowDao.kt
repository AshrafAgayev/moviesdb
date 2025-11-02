package com.example.moviesdb.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.moviesdb.models.TVShow
import io.reactivex.Completable
import io.reactivex.Flowable

@Dao
interface TVShowDao {
    @Query("SELECT * FROM tvShows")
    fun getWatchList(): Flowable<List<TVShow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun addToWatchList(tvShow: TVShow): Completable

    @Delete
    fun removeFromWatchlist(tvShow: TVShow): Completable

    @Query("SELECT * FROM tvShows WHERE id = :tvShowId")
    fun getTVShowFromWatchlist(tvShowId: String): Flowable<TVShow>
}
