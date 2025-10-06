package com.example.retrofitpractice.presentation.diskcaching

import android.util.LruCache
import com.example.retrofitpractice.data.response.JokeResponseDtoItem

object DiskJokeCacheing {
    private var cacheSize = (Runtime.getRuntime().maxMemory() / 1024 / 8).toInt()

    private val lruCacheing = object : LruCache<String, List<JokeResponseDtoItem>>(cacheSize){
        override fun sizeOf(key: String?, value: List<JokeResponseDtoItem>?): Int {
            return value.toString().toByteArray().size /1024 //converto to kilo byte
        }
    }

    fun get(key:String): List<JokeResponseDtoItem>?{
       return  lruCacheing.get(key)
    }
    fun put(key: String, value: List<JokeResponseDtoItem>){
        lruCacheing.put(key, value)
    }

    fun reset(){
        lruCacheing.evictAll()
    }

}