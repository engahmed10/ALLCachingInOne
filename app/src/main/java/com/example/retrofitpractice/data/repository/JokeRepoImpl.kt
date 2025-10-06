package com.example.retrofitpractice.data.repository

import com.example.retrofitpractice.data.local.JokeDao
import com.example.retrofitpractice.data.local.JokeEntity
import com.example.retrofitpractice.data.remote.ApiService
import com.example.retrofitpractice.data.response.JokeResponseDtoItem
import retrofit2.Call
import javax.inject.Inject

class JokeRepoImpl @Inject constructor(
    val apiService: ApiService,
    val jokeDao: JokeDao
) : JokeRepository {
    override suspend fun getUsers(): Call<List<JokeResponseDtoItem>> =
        apiService.getUsers()


    override fun insertLocalJokes(jokes: List<JokeEntity>) {
        jokeDao.insert(jokes)
    }

    override fun getLocalJokes(): List<JokeEntity> =
        jokeDao.getJokes()

    override suspend fun deleteTable() {
        jokeDao.deleteTable()
    }
}