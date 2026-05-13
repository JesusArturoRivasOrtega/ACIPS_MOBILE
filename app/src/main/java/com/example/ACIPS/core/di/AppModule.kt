package com.example.acips.core.di

import android.content.Context
import androidx.room.Room
import com.example.acips.BuildConfig
import com.example.acips.data.local.AppDatabase
import com.example.acips.data.local.dao.DocumentDao
import com.example.acips.data.local.dao.TramiteDao
import com.example.acips.data.remote.AcipsApiService
import com.example.acips.data.remote.AcipsRepository
import com.example.acips.data.remote.AuthInterceptor
import com.example.acips.service.EligibilityEngine
import com.example.acips.service.RagService
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "acips_db")
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides fun provideDocumentDao(db: AppDatabase): DocumentDao = db.documentDao()
    @Provides fun provideTramiteDao(db: AppDatabase): TramiteDao   = db.tramiteDao()

    @Provides
    @Singleton
    fun provideEligibilityEngine(@ApplicationContext context: Context): EligibilityEngine =
        EligibilityEngine(context).also { it.initialize() }

    @Provides
    @Singleton
    fun provideRagService(@ApplicationContext context: Context): RagService =
        RagService(context).also { it.initialize(BuildConfig.GEMINI_API_KEY) }

    // ── Networking ────────────────────────────────────────────────────────────

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor())
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG)
                        HttpLoggingInterceptor.Level.BASIC
                    else
                        HttpLoggingInterceptor.Level.NONE
                }
            )
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .writeTimeout(180, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(Gson()))
            .build()

    @Provides
    @Singleton
    fun provideAcipsApiService(retrofit: Retrofit): AcipsApiService =
        retrofit.create(AcipsApiService::class.java)
}
