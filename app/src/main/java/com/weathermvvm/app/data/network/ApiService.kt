package com.weathermvvm.app.data.network

import com.weathermvvm.app.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query
interface WeatherApiService {

    // Endpoint untuk mendapatkan cuaca berdasarkan koordinat
    @GET("weather")
    suspend fun getWeatherByCoordinates(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric", // metric untuk Celsius
        @Query("lang") lang: String = "id" // bahasa Indonesia
    ): WeatherResponse
}