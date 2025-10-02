package com.weathermvvm.app.data.model

import com.google.gson.annotations.SerializedName

//main class
data class WeatherResponse(
    @SerializedName("name") val cityName: String,
    @SerializedName("main") val main: Main,
    @SerializedName("weather") val weather: List<Weather>,
    @SerializedName("wind") val wind: Wind,
    @SerializedName("sys") val sys: Sys
)

//temperatur
data class Main(
    @SerializedName("temp") val temp: Double,
    @SerializedName("feels_like") val feelsLike: Double,
    @SerializedName("humidity") val humidity: Int,
    @SerializedName("pressure") val pressure: Int
)

//cuaca dan icon
data class Weather(
    @SerializedName("description") val description: String,
    @SerializedName("icon") val icon: String
)

// angin
data class Wind(
    @SerializedName("speed") val speed: Double
)

// negara, sunrise, sunset
data class Sys(
    @SerializedName("country") val country: String,
    @SerializedName("sunrise") val sunrise: Long,
    @SerializedName("sunset") val sunset: Long
)