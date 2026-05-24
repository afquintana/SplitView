package com.afquintana.splitview.data.split

import android.content.Context
import android.content.Intent
import com.afquintana.splitview.domain.model.LaunchableApp
import com.afquintana.splitview.domain.model.OperationResult
import com.afquintana.splitview.domain.model.SplitLaunchError
import com.afquintana.splitview.domain.repository.CrashReporter
import com.afquintana.splitview.domain.repository.SplitScreenRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject

class AndroidSplitScreenRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val crashReporter: CrashReporter,
) : SplitScreenRepository {

    override suspend fun launchPair(
        primaryApp: LaunchableApp,
        secondaryApp: LaunchableApp,
    ): OperationResult<Unit, SplitLaunchError> = try {
        val primaryIntent = context.packageManager.getLaunchIntentForPackage(primaryApp.packageName)
            ?: return OperationResult.Failure(SplitLaunchError.AppUnavailable(primaryApp.packageName))
        val secondaryIntent = context.packageManager.getLaunchIntentForPackage(secondaryApp.packageName)
            ?: return OperationResult.Failure(SplitLaunchError.AppUnavailable(secondaryApp.packageName))

        context.startActivity(primaryIntent.asPrimaryLaunchIntent())
        delay(LaunchDelayMillis)
        context.startActivity(secondaryIntent.asAdjacentLaunchIntent())
        OperationResult.Success(Unit)
    } catch (throwable: Throwable) {
        crashReporter.recordNonFatal(throwable)
        OperationResult.Failure(SplitLaunchError.SystemError(throwable))
    }

    private fun Intent.asPrimaryLaunchIntent(): Intent = apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    private fun Intent.asAdjacentLaunchIntent(): Intent = apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
        addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
    }

    private companion object {
        const val LaunchDelayMillis = 400L
    }
}
