package com.quickpick.app.data.repository

import com.quickpick.app.location.LatLng
import com.quickpick.app.location.LocationHelper
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for device location.
 * ViewModel depends on this, not directly on LocationHelper.
 */
@Singleton
class LocationRepository @Inject constructor(
    private val locationHelper: LocationHelper,
) {
    suspend fun getCurrentLocation(): LatLng? = locationHelper.getCurrentLocation()
}
