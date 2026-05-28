package com.example.tripsense.viewmodel

import android.app.Application
import android.content.Context
import android.location.LocationManager
import androidx.lifecycle.*
import com.example.tripsense.model.FirestoreRepository
import com.example.tripsense.model.Location
import com.example.tripsense.model.LocationHelper
import com.example.tripsense.model.Outage
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FirestoreRepository()
    private val locationHelper = LocationHelper(application)

    private val _allLocations = MutableLiveData<List<Location>>()
    private val _filteredLocations = MutableLiveData<List<Location>>()
    val locations: LiveData<List<Location>> = _filteredLocations

    private val _upcomingOutages = MutableLiveData<List<Outage>>()
    val upcomingOutages: LiveData<List<Outage>> = _upcomingOutages

    private val _pastOutages = MutableLiveData<List<Outage>>()
    val pastOutages: LiveData<List<Outage>> = _pastOutages

    private val _currentCity = MutableLiveData<String?>()
    val currentCity: LiveData<String?> = _currentCity

    private val _locationStatus = MutableLiveData<LocationStatus>(LocationStatus.Idle)
    val locationStatus: LiveData<LocationStatus> = _locationStatus

    private val _locationAlert = MutableLiveData<Outage?>()
    val locationAlert: LiveData<Outage?> = _locationAlert

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun fetchLocations() {
        viewModelScope.launch {
            _isLoading.value = true
            val list = repository.getLocations()
            _allLocations.value = list
            _filteredLocations.value = list
            _isLoading.value = false
        }
    }

    fun filterLocations(query: String) {
        val all = _allLocations.value ?: return
        if (query.isEmpty()) {
            _filteredLocations.value = all
        } else {
            _filteredLocations.value = all.filter { it.name.contains(query, ignoreCase = true) }
        }
    }

    fun fetchOutages(locationId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val list = repository.getOutagesByLocation(locationId)
            categorizeOutages(list)
            _isLoading.value = false
        }
    }

    fun detectLocationAndCheckAlerts() {
        val context = getApplication<Application>().applicationContext
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        if (!isGpsEnabled) {
            _locationStatus.value = LocationStatus.Error("Please enable location services.")
            return
        }

        viewModelScope.launch {
            _locationStatus.value = LocationStatus.Loading
            val loc = locationHelper.getCurrentLocation()
            if (loc != null) {
                val cityName = locationHelper.getCityName(loc.latitude, loc.longitude)
                if (cityName != null) {
                    _currentCity.value = cityName
                    _locationStatus.value = LocationStatus.Success(cityName)
                    checkAlertsForCity(cityName)
                } else {
                    val coords = String.format(Locale.getDefault(), "Lat %.2f, Long %.2f", loc.latitude, loc.longitude)
                    _currentCity.value = coords
                    _locationStatus.value = LocationStatus.Success(coords)
                    // We can't check alerts by city name if we only have coords, 
                    // in a real app we might use distance calculation.
                }
            } else {
                _locationStatus.value = LocationStatus.Error("Location unavailable.")
            }
        }
    }

    private suspend fun checkAlertsForCity(cityName: String) {
        val allLocations = repository.getLocations()
        val matchingLocation = allLocations.find { it.name.contains(cityName, ignoreCase = true) }
        
        if (matchingLocation != null) {
            val outages = repository.getOutagesByLocation(matchingLocation.id)
            val now = Date()
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            
            val alert = outages.filter {
                try {
                    val outageDate = sdf.parse("${it.date} ${it.startTime}")
                    outageDate?.after(now) == true
                } catch (e: Exception) { false }
            }.minByOrNull { it.date }
            
            _locationAlert.value = alert
        } else {
            _locationAlert.value = null
        }
    }

    private fun categorizeOutages(list: List<Outage>) {
        val upcoming = mutableListOf<Outage>()
        val past = mutableListOf<Outage>()
        
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val now = Date()

        list.forEach { outage ->
            try {
                val dateTimeStr = "${outage.date} ${outage.startTime}"
                val outageDate = sdf.parse(dateTimeStr)
                if (outageDate != null && outageDate.after(now)) {
                    upcoming.add(outage)
                } else {
                    past.add(outage)
                }
            } catch (e: Exception) {
                past.add(outage)
            }
        }
        
        _upcomingOutages.value = upcoming.sortedBy { it.date }
        _pastOutages.value = past.sortedByDescending { it.date }
    }

    fun onPermissionDenied() {
        _locationStatus.value = LocationStatus.Error("Location permission required to show nearby alerts.")
    }

    fun clearError() {
        _error.value = null
    }
    
    fun clearAlert() {
        _locationAlert.value = null
    }

    sealed class LocationStatus {
        object Idle : LocationStatus()
        object Loading : LocationStatus()
        data class Success(val location: String) : LocationStatus()
        data class Error(val message: String) : LocationStatus()
    }
}