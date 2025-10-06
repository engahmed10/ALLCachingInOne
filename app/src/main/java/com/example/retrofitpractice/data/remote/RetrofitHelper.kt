package com.example.retrofitpractice.data.remote

import android.content.Context
import android.widget.Toast
import com.example.retrofitpractice.data.remote.networkCacheing.HttpClientCachers
import com.example.retrofitpractice.data.remote.networkCacheing.isNetWorkAvailable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitHelper {

    fun retrofitInstance(context: Context): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://official-joke-api.appspot.com/")
            .client(getOkHttpClient(context))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    fun clientInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().also {
            it.level = HttpLoggingInterceptor.Level.BODY
        }
    }

    fun getOkHttpClient(context: Context): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(5000, TimeUnit.MILLISECONDS)
            .readTimeout(1000, TimeUnit.SECONDS)
            .writeTimeout(100, TimeUnit.SECONDS)
            .cache(HttpClientCachers.getCache(context))
            .addInterceptor { chain ->
                val request = chain.request()
                val newRequest =
                    if (!isNetWorkAvailable(context)) {
                      CoroutineScope(Main).launch {
                          Toast.makeText(
                              context, "Got Data From Network Cacheing",
                              Toast.LENGTH_SHORT
                          ).show()
                      }
                        request.newBuilder()
                            .header(
                                "Cache-Control", "public," +
                                        " only-if-cached, max-stale=86400"
                            )
                            .removeHeader("Pragma")
                            .build()
                    } else {
                        request
                    }

                val response = chain.proceed(newRequest)

                if (isNetWorkAvailable(context)) {
                    response.newBuilder()
                        .removeHeader("Pragma")
                        .removeHeader("Cache-Control")
                        .removeHeader("Expires")
                        .removeHeader("Vary")
                        .header("cache-Control", "public, max-age=3000")
                        .build()
                } else {
                    response
                }
            }
            .addInterceptor(clientInterceptor())
            .build()
    }

}
