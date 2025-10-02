package com.weathermvvm.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathermvvm.app.data.model.WeatherResponse
import com.weathermvvm.app.data.repository.Repository
import com.weathermvvm.app.util.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// State untuk mengelola UI state
data class WeatherUiState(
    val isLoading: Boolean = false,
    val weather: WeatherResponse? = null,
    val error: String? = null,
    val locationError: String? = null
)

// ViewModel untuk mengelola logika bisnis cuaca
class WeatherViewModel : ViewModel() {

    private val repository = Repository()
    private lateinit var locationHelper: LocationHelper

    // MutableStateFlow untuk state management
    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState

    // Inisialisasi location helper
    fun initLocationHelper(context: Context) {
        locationHelper = LocationHelper(context)
    }

    // Fungsi untuk mendapatkan cuaca berdasarkan lokasi saat ini
    fun fetchWeatherByCurrentLocation(apiKey: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null, locationError = null)

            try {
                // Dapatkan lokasi saat ini
                val location = locationHelper.getCurrentLocation()

                if (location != null) {
                    // Dapatkan cuaca berdasarkan koordinat
                    val weatherResponse = repository.getWeatherByCoordinates(
                        lat = location.latitude,
                        lon = location.longitude,
                        apiKey = apiKey
                    )
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        weather = weatherResponse,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        locationError = "Lokasi tidak ditemukan. Pastikan GPS aktif.",
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Gagal mengambil data cuaca: ${e.message}",
                    locationError = null
                )
            }
        }
    }

    // Fungsi untuk refresh data
    fun refreshWeather(apiKey: String) {
        fetchWeatherByCurrentLocation(apiKey)
    }
}