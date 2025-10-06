package com.example.retrofitpractice.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "joke_table")
data class JokeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo("type") val type:String,
    @ColumnInfo("setup")  val setup: String,
    @ColumnInfo("punchline")  val punchline: String
)
