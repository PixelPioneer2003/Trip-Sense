package com.example.tripsense.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripsense.model.FirestoreRepository
import com.example.tripsense.model.Location
import com.example.tripsense.model.MockDataHelper
import com.example.tripsense.model.Outage
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {
    private val repository = FirestoreRepository()
    private val mockDataHelper = MockDataHelper(repository)

    private val _locations = MutableLiveData<List<Location>>()
    val locations: LiveData<List<Location>> = _locations

    private val _outages = MutableLiveData<List<Outage>>()
    val outages: LiveData<List<Outage>> = _outages

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _operationSuccess = MutableLiveData<String?>()
    val operationSuccess: LiveData<String?> = _operationSuccess

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun initializeData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                mockDataHelper.insertMockDataIfEmpty()
                fetchOutages()
                fetchLocations()
            } catch (e: Exception) {
                _error.value = "Initialization failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchLocations() {
        viewModelScope.launch {
            _isLoading.value = true
            _locations.value = repository.getLocations()
            _isLoading.value = false
        }
    }

    fun fetchOutages() {
        viewModelScope.launch {
            _isLoading.value = true
            _outages.value = repository.getOutages()
            _isLoading.value = false
        }
    }

    fun addLocation(name: String) {
        if (name.isBlank()) {
            _error.value = "Location name cannot be empty"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.addLocation(Location(name = name))
                _operationSuccess.value = "Location added successfully"
                fetchLocations()
            } catch (e: Exception) {
                _error.value = "Failed to add location: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addOutage(outage: Outage) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.addOutage(outage)
                _operationSuccess.value = "Outage added successfully"
                fetchOutages()
            } catch (e: Exception) {
                _error.value = "Failed to add outage: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessages() {
        _operationSuccess.value = null
        _error.value = null
    }
}