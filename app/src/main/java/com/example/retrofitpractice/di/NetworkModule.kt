package com.example.retrofitpractice.di

import android.content.Context
import androidx.room.Room
import com.example.retrofitpractice.data.local.AppDataBase
import com.example.retrofitpractice.data.local.JokeDao
import com.example.retrofitpractice.data.remote.ApiService
import com.example.retrofitpractice.data.remote.RetrofitHelper
import com.example.retrofitpractice.data.repository.JokeRepoImpl
import com.example.retrofitpractice.data.repository.JokeRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {


    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }

    @Provides
    @Singleton
    fun provideRetrofit(context: Context): Retrofit {
        return RetrofitHelper.retrofitInstance(context)
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService =
        retrofit.create(ApiService::class.java)

    @Provides
    @Singleton
    fun provideUserRepo(apiService: ApiService, dao: JokeDao): JokeRepository =
        JokeRepoImpl(apiService,dao)


    @Provides
    @Singleton
    fun provideRoomDb(@ApplicationContext context: Context): AppDataBase {
        return Room.databaseBuilder(
            context,
            AppDataBase::class.java,
            "appdatabase",
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun providesDao(appDataBase: AppDataBase): JokeDao =
        appDataBase.jokeDao()

}