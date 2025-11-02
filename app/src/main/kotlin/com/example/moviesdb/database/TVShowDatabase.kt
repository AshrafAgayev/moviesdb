package com.example.moviesdb.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.moviesdb.dao.TVShowDao
import com.example.moviesdb.models.TVShow

@Database(entities = [TVShow::class], version = 1, exportSchema = false)
abstract class TVShowDatabase : RoomDatabase() {

    abstract fun tvShowDao(): TVShowDao

    companion object {
        @Volatile
        private var instance: TVShowDatabase? = null

        fun getInstance(context: Context): TVShowDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TVShowDatabase::class.java,
                    "tv_shows_db"
                ).build().also { instance = it }
            }
    }
}
