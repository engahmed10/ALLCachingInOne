package com.example.retrofitpractice.data.remote.networkCacheing

import android.content.Context
import okhttp3.Cache
import java.io.File

object HttpClientCachers {

    fun getCache(context: Context): Cache {
        val cacheSize = 10 * 1024 * 1024L // 10 MB
        return Cache(File(context.cacheDir, "http_cache"), cacheSize)
    }

}