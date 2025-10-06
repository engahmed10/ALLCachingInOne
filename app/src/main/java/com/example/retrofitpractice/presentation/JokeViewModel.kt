package com.example.retrofitpractice.presentation

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.retrofitpractice.data.local.JokeEntity
import com.example.retrofitpractice.data.repository.JokeRepository
import com.example.retrofitpractice.data.response.JokeResponseDtoItem
import com.example.retrofitpractice.presentation.diskcaching.DiskJokeCacheing
import com.example.retrofitpractice.presentation.publicstoragecaching.SaveJsonToPhone
import com.example.retrofitpractice.presentation.util.LruJokeCacheingKey
import com.example.retrofitpractice.presentation.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

@HiltViewModel
class JokeViewModel @Inject constructor(
    val repository: JokeRepository,
    val context: Context
) : ViewModel() {
    val _liveData = MutableLiveData<Result<List<JokeResponseDtoItem>>?>()
    val liveData: LiveData<Result<List<JokeResponseDtoItem>>?> = _liveData

    val fileLiveData = MutableLiveData<Boolean>()


    fun getData() {

        viewModelScope.launch(IO) {
            val lruCaching = DiskJokeCacheing.get(LruJokeCacheingKey)
            if (lruCaching?.isEmpty()?.not() == true) {
                _liveData.postValue(Result.Success(lruCaching))
                withContext(Main) {
                    Toast.makeText(
                        context, "Got Data From Memory Disk",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {

                val daoResult = repository.getLocalJokes()
                if (daoResult.isEmpty().not()) {

                    val dto = daoResult.map {
                        JokeResponseDtoItem(it.type, it.setup, it.punchline)
                    }

                    DiskJokeCacheing.put(LruJokeCacheingKey, dto)
                    _liveData.postValue(Result.Success(dto))
                    withContext(Main) {
                        Toast.makeText(
                            context, "Got Data From Room DataBase",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    repository.getUsers().enqueue(object : Callback<List<JokeResponseDtoItem>> {
                        override fun onResponse(
                            call: Call<List<JokeResponseDtoItem>?>,
                            response: Response<List<JokeResponseDtoItem>?>
                        ) {
                            response.body()?.let {
                                _liveData.postValue(
                                    Result.Success(
                                        it
                                    )
                                )
                                viewModelScope.launch(Main) {
                                    Toast.makeText(
                                        context, "Got Data From Api Call",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                DiskJokeCacheing.put(LruJokeCacheingKey, it)
                                val entityList = it.map {
                                    JokeEntity(
                                        type = it.type,
                                        setup = it.setup,
                                        punchline = it.punchline
                                    )
                                }
                                viewModelScope.launch(IO) {
                                    repository.insertLocalJokes(entityList)
                                }
                                SaveJsonToPhone.saveToPublicStorageMyFile(it, context)
                            } ?: fileLiveData.postValue(true)

                        }

                        override fun onFailure(
                            call: Call<List<JokeResponseDtoItem>?>,
                            t: Throwable
                        ) {
                            Log.d("MY_DATA", t.message.toString())
                        }
                    }
                    )
                }

            }
        }
    }

    fun submitJsonData(data: List<JokeResponseDtoItem>) {
        _liveData.postValue(Result.Success(data))
        Toast.makeText(context,"Got Data from phone public Storage", Toast.LENGTH_SHORT).show()
    }

    fun resetLiveData() {
        _liveData.postValue(null)  // reset state
    }

    fun resetDb() {
        viewModelScope.launch(IO) {
            repository.deleteTable()
        }
        Toast.makeText(context, "RoomDb reseted", Toast.LENGTH_SHORT).show()
    }

}