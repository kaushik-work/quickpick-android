package com.quickpick.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quickpick.app.data.ETAResult
import com.quickpick.app.data.PLATFORMS
import com.quickpick.app.data.repository.ETARepository
import com.quickpick.app.data.repository.LocationRepository
import com.quickpick.app.location.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LauncherUiState(
    val location: LatLng? = null,
    val locationDisplayName: String = "Detecting location...",
    val locationError: String? = null,
    val etas: Map<String, ETAResult> = emptyMap(),
    val isLoadingETAs: Boolean = false,
)

@HiltViewModel
class LauncherViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val etaRepository: ETARepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    fun onPermissionDenied() {
        _uiState.update {
            it.copy(
                locationDisplayName = "Location permission required",
                locationError = "QuickPick needs your location to show delivery times.",
            )
        }
    }

    fun loadLocationAndETAs() {
        viewModelScope.launch {
            val loc = locationRepository.getCurrentLocation()
            if (loc != null) {
                _uiState.update { it.copy(location = loc, locationDisplayName = "Current Location") }
                loadETAs(loc)
            } else {
                _uiState.update {
                    it.copy(
                        locationDisplayName = "Location unavailable",
                        locationError = "Enable location permission to see delivery times",
                    )
                }
            }
        }
    }

    private fun loadETAs(loc: LatLng) {
        _uiState.update { it.copy(isLoadingETAs = true, etas = emptyMap()) }

        PLATFORMS.forEach { platform ->
            etaRepository.fetchETA(platform, loc.lat, loc.lng) { result ->
                // _uiState.update is thread-safe — safe to call from multiple concurrent callbacks
                _uiState.update { state ->
                    val updated = state.etas + (result.platformId to result)
                    val allDone = PLATFORMS.all { p -> updated.containsKey(p.id) }
                    state.copy(etas = updated, isLoadingETAs = !allDone)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        etaRepository.destroy()
    }
}
