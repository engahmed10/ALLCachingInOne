package com.example.retrofitpractice.data.remote

import com.example.retrofitpractice.data.response.JokeResponseDtoItem
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("jokes/ten")
    fun getUsers(): Call<List<JokeResponseDtoItem>>
}