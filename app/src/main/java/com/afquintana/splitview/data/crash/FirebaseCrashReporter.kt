package com.afquintana.splitview.data.crash

import android.content.Context
import com.afquintana.splitview.BuildConfig
import com.afquintana.splitview.domain.repository.CrashReporter
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class FirebaseCrashReporter @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CrashReporter {

    override fun configure() {
        crashlyticsOrNull()?.setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG)
    }

    override fun recordNonFatal(throwable: Throwable) {
        crashlyticsOrNull()?.recordException(throwable)
    }

    private fun crashlyticsOrNull(): FirebaseCrashlytics? {
        return if (FirebaseApp.getApps(context).isNotEmpty()) {
            FirebaseCrashlytics.getInstance()
        } else {
            null
        }
    }
}
