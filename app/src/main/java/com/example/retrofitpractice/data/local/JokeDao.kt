package com.example.retrofitpractice.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import retrofit2.http.DELETE

@Dao
interface JokeDao {


    @Insert( onConflict = OnConflictStrategy.REPLACE)
    fun insert(j: List<JokeEntity>)


    @Query("SELECT * FROM joke_table")
    fun getJokes(): List<JokeEntity>

    @Query("DELETE FROM joke_table")
    suspend fun deleteTable()


}