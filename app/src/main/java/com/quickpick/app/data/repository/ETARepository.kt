package com.quickpick.app.data.repository

import com.quickpick.app.data.ETAResult
import com.quickpick.app.data.Platform
import com.quickpick.app.eta.ETAFetcher
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for platform delivery ETAs.
 * Abstracts the WebView-based scraping from the ViewModel.
 * Future: swap ETAFetcher for a real API without touching ViewModel.
 */
@Singleton
class ETARepository @Inject constructor(
    private val etaFetcher: ETAFetcher,
) {
    fun fetchETA(
        platform: Platform,
        lat: Double,
        lng: Double,
        onResult: (ETAResult) -> Unit,
    ) {
        etaFetcher.fetch(platform, lat, lng, onResult)
    }

    fun destroy() = etaFetcher.destroy()
}
