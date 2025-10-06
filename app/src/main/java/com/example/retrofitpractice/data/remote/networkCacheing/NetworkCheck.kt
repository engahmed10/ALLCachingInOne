package com.example.retrofitpractice.data.remote.networkCacheing

import android.content.Context
import android.net.ConnectivityManager


 fun isNetWorkAvailable(applicationContext: Context?): Boolean {
    val connectivityManager =
        applicationContext?.getSystemService(Context.CONNECTIVITY_SERVICE)
                as ConnectivityManager
    val activeNetworkInfo = connectivityManager.activeNetworkInfo
    return activeNetworkInfo != null && activeNetworkInfo.isConnected
}