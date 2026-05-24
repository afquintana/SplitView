package com.afquintana.splitview.domain.repository

interface AnalyticsRepository {
    fun trackSplitLaunch(primaryPackage: String, secondaryPackage: String, ratio: Float)
}
