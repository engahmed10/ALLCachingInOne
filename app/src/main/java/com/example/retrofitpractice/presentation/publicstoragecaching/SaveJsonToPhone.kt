package com.example.retrofitpractice.presentation.publicstoragecaching

import android.content.Context
import android.os.Environment
import android.widget.Toast
import androidx.core.net.toUri
import com.example.retrofitpractice.data.response.JokeResponseDtoItem
import com.google.gson.Gson
import java.io.File
import java.lang.Exception

object SaveJsonToPhone {
    fun saveToPublicStorageMyFile(listOfDto: List<JokeResponseDtoItem>, context: Context) {
        try {
            val gson = Gson()
            val jsonArray = gson.toJson(listOfDto)
            val fileName = "joke.json"
            val publicDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
            )
            val publicFile = File(publicDir, fileName)
            if (publicFile.exists().not())
                publicDir.mkdirs()
            publicFile.toUri().let { it ->
                context.contentResolver.openOutputStream(it)?.use {outputStream ->
                    outputStream.write(jsonArray.toByteArray())
                    Toast.makeText(context, "Saved to My file", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}