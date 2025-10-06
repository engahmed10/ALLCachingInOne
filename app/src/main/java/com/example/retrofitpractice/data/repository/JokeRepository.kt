package com.example.retrofitpractice.data.repository

import com.example.retrofitpractice.data.local.JokeEntity
import com.example.retrofitpractice.data.response.JokeResponseDtoItem
import retrofit2.Call

interface JokeRepository {
    suspend fun getUsers(): Call<List<JokeResponseDtoItem>>
    fun insertLocalJokes(jokes: List<JokeEntity>)
    fun getLocalJokes(): List<JokeEntity>

    suspend fun deleteTable()
}