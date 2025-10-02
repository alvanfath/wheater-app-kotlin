package com.weathermvvm.app.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.weathermvvm.app.viewmodel.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel = viewModel(),
    apiKey: String = "YOUR_API_KEY"
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    // State untuk tracking apakah izin lokasi sudah diberikan
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Launcher untuk request izin lokasi (native, tanpa Accompanist)
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
        // Jika izin diberikan, auto-fetch cuaca
        if (isGranted) {
            viewModel.fetchWeatherByCurrentLocation(apiKey)
        }
    }

    // Inisialisasi ViewModel dengan context untuk LocationHelper
    LaunchedEffect(Unit) {
        viewModel.initLocationHelper(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weather App") },
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshWeather(apiKey) },
                        enabled = !uiState.isLoading && hasLocationPermission
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Cek dan tampilkan UI berdasarkan status izin
            if (!hasLocationPermission) {
                LocationPermissionRequest(
                    onRequestPermission = {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                )
            } else {
                // Izin sudah ada, tampilkan konten cuaca
                WeatherContent(uiState, viewModel, apiKey)
            }
        }
    }
}

@Composable
fun LocationPermissionRequest(
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Izin Lokasi Diperlukan",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Aplikasi memerlukan izin lokasi untuk menampilkan cuaca di lokasi Anda saat ini. " +
                    "Izinkan akses untuk melanjutkan.",
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRequestPermission
        ) {
            Text("Berikan Izin Lokasi")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Anda bisa mengubah izin di Pengaturan > Aplikasi > Weather App > Izin",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun WeatherContent(
    uiState: com.weathermvvm.app.viewmodel.WeatherUiState,
    viewModel: WeatherViewModel,
    apiKey: String
) {
    // Auto-fetch cuaca saat pertama kali (hanya jika belum ada data)
    LaunchedEffect(Unit) {
        if (uiState.weather == null && uiState.error == null && uiState.locationError == null) {
            viewModel.fetchWeatherByCurrentLocation(apiKey)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Mengambil lokasi dan cuaca...",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }

            uiState.locationError != null -> {
                Text(
                    text = uiState.locationError!!,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.refreshWeather(apiKey) }
                ) {
                    Text("Coba Lagi")
                }
            }

            uiState.error != null -> {
                Text(
                    text = uiState.error!!,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.refreshWeather(apiKey) }
                ) {
                    Text("Coba Lagi")
                }
            }

            uiState.weather != null -> {
                WeatherInfoCard(uiState.weather!!)
            }

            else -> {
                Button(
                    onClick = { viewModel.fetchWeatherByCurrentLocation(apiKey) }
                ) {
                    Text("Dapatkan Cuaca Lokasi Saat Ini")
                }
            }
        }
    }
}

@Composable
fun WeatherInfoCard(weather: com.weathermvvm.app.data.model.WeatherResponse) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Nama kota dan negara
            Text(
                text = "${weather.cityName}, ${weather.sys.country}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Icon cuaca
            val iconUrl = "https://openweathermap.org/img/wn/${weather.weather[0].icon}@4x.png"
            Image(
                painter = rememberAsyncImagePainter(iconUrl),
                contentDescription = "Icon Cuaca",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Temperatur utama
            Text(
                text = "${String.format("%.1f", weather.main.temp)}°C",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )

            // Deskripsi cuaca
            Text(
                text = weather.weather[0].description.replaceFirstChar { it.uppercaseChar() },
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Detail cuaca
            WeatherDetailRow("Terasa seperti", "${String.format("%.1f", weather.main.feelsLike)}°C")
            WeatherDetailRow("Kelembaban", "${weather.main.humidity}%")
            WeatherDetailRow("Tekanan Udara", "${weather.main.pressure} hPa")
            WeatherDetailRow("Kecepatan Angin", "${String.format("%.1f", weather.wind.speed)} m/s")
        }
    }
}

@Composable
fun WeatherDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontWeight = FontWeight.Medium)
        Text(text = value, fontWeight = FontWeight.Bold)
    }
}
