package com.quickpick.app.location

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class LatLng(val lat: Double, val lng: Double)

@Singleton
class LocationHelper @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val client = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): LatLng? {
        return try {
            val token = CancellationTokenSource()
            val loc = client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, token.token).await()
            if (loc != null) LatLng(loc.latitude, loc.longitude) else null
        } catch (e: Exception) {
            null
        }
    }
}
