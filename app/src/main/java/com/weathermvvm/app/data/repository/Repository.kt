package com.weathermvvm.app.data.repository

import com.weathermvvm.app.data.model.WeatherResponse
import com.weathermvvm.app.data.network.RetrofitInstance

class Repository {
    suspend fun getWeatherByCoordinates(
        lat: Double,
        lon: Double,
        apiKey: String
    ): WeatherResponse {
        return RetrofitInstance.api.getWeatherByCoordinates(lat, lon, apiKey)
    }
}