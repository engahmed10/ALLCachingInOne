package com.example.retrofitpractice.data.local

import androidx.room.Database
import androidx.room.RoomDatabase


@Database(entities = [JokeEntity::class], version = 1)
abstract class AppDataBase : RoomDatabase() {
    abstract fun jokeDao(): JokeDao
}