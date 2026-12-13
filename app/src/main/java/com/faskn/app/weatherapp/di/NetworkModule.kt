package com.faskn.app.weatherapp.di

import android.os.Environment
import com.facebook.stetho.okhttp3.StethoInterceptor
import com.faskn.app.weatherapp.core.Constants
import com.faskn.app.weatherapp.domain.DefaultRequestInterceptor
import com.faskn.app.weatherapp.domain.GeoCodingAPI
import com.faskn.app.weatherapp.domain.WeatherAppAPI
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object NetworkModule {

    @Provides
    @Singleton
    fun provideCache(): Cache =
        Cache(Environment.getDownloadCacheDirectory(), 10 * 1024 * 1024)

    @Provides
    @Singleton
    fun provideOkHttpClientBuilder(): OkHttpClient.Builder =
        OkHttpClient.Builder()
            .addNetworkInterceptor(StethoInterceptor())
            .addInterceptor(DefaultRequestInterceptor())
            .readTimeout(1, TimeUnit.MINUTES)
            .writeTimeout(1, TimeUnit.MINUTES)

    @Provides
    @Singleton
    fun provideOkHttpClient(
        okHttpClientBuilder: OkHttpClient.Builder,
        cache: Cache,
    ): OkHttpClient = okHttpClientBuilder.cache(cache).build()

    @Provides
    @Singleton
    @Named("weatherRetrofit")
    fun provideRetrofit(
        moshi: Moshi,
        okHttpClient: OkHttpClient,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(Constants.NetworkService.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
        .build()

    @Provides
    @Singleton
    fun provideService(
        @Named("weatherRetrofit")
        retrofit: Retrofit
    ): WeatherAppAPI = retrofit.create(WeatherAppAPI::class.java)

    @Provides
    @Singleton
    @Named("geoRetrofit")
    fun provideGeoRetrofit(
        moshi: Moshi,
        okHttpClient: OkHttpClient,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(Constants.NetworkService.GEO_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
        .build()

    @Provides
    @Singleton
    fun provideGeoCodingService(
        @Named("geoRetrofit")
        geoRetrofit: Retrofit
    ): GeoCodingAPI = geoRetrofit.create(GeoCodingAPI::class.java)
}