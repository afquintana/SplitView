package com.afquintana.splitview.data.analytics

import android.content.Context
import android.os.Bundle
import com.afquintana.splitview.domain.repository.AnalyticsRepository
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.FirebaseApp
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class FirebaseAnalyticsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AnalyticsRepository {

    override fun trackSplitLaunch(primaryPackage: String, secondaryPackage: String, ratio: Float) {
        if (!isFirebaseConfigured()) return

        val params = Bundle().apply {
            putString("primary_package", primaryPackage)
            putString("secondary_package", secondaryPackage)
            putDouble("split_ratio", ratio.toDouble())
        }
        FirebaseAnalytics.getInstance(context).logEvent("split_launch_requested", params)
    }

    private fun isFirebaseConfigured(): Boolean = FirebaseApp.getApps(context).isNotEmpty()
    }
