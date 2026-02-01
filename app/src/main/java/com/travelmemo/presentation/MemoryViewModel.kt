package com.travelmemo.presentation

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.travelmemo.data.remote.WeatherApi
import com.travelmemo.domain.model.Memory
import com.travelmemo.domain.repository.MemoryRepository
import com.travelmemo.util.LocationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemoryViewModel @Inject constructor(
    private val repository: MemoryRepository,
    private val locationManager: LocationManager,
    private val weatherApi: WeatherApi
) : ViewModel() {

    private val _memories = MutableStateFlow<List<Memory>>(emptyList())
    val memories = _memories.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    init {
        loadMemories()
    }

    private fun loadMemories() {
        viewModelScope.launch {
            _memories.value = repository.getAllMemories()
        }
    }

    fun captureMemory(
        photoUri: Uri,
        description: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 1. Get Location
                val location = locationManager.getCurrentLocation()
                if (location == null) {
                    onError("Could not get location. Ensure GPS is enabled and permissions granted.")
                    _isLoading.value = false
                    return@launch
                }

                val lat = location.latitude
                val lon = location.longitude

                // 2. Get Location Name
                val locationName = locationManager.getLocationName(lat, lon)

                // 3. Get Weather
                // Replace with your actual API Key or retrieve from BuildConfig
                val apiKey = "YOUR_API_KEY_HERE" // Ideally inject this or use BuildConfig
                var weather: String? = null
                var temperature: Double? = null

                try {
                     // Note: This call might fail if API key is invalid. 
                     // For demo purposes we catch the specific API error if possible or generic exception.
                     // In a real app we'd handle this more gracefully.
                     // Skipping actual call if key is placeholder to avoid crash, or handling the error.
                     if (apiKey != "YOUR_API_KEY_HERE") {
                         val weatherDto = weatherApi.getCurrentWeather(lat, lon, apiKey)
                         weather = weatherDto.weather.firstOrNull()?.main
                         temperature = weatherDto.main.temp
                     } else {
                         Log.w("MemoryViewModel", "Skipping Weather API call: Missing API Key")
                     }
                } catch (e: Exception) {
                    Log.e("MemoryViewModel", "Weather fetch failed", e)
                    // Continue without weather data
                }

                // 4. Save to DB
                val memory = Memory(
                    photoPath = photoUri.toString(),
                    latitude = lat,
                    longitude = lon,
                    locationName = locationName,
                    weather = weather,
                    temperature = temperature,
                    description = description
                )

                repository.saveMemory(memory)
                loadMemories()
                onSuccess()

            } catch (e: Exception) {
                onError("Error saving memory: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun deleteMemory(memory: Memory) {
        viewModelScope.launch {
            repository.deleteMemory(memory)
            loadMemories()
        }
    }
}
