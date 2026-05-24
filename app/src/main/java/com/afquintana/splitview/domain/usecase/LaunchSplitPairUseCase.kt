package com.afquintana.splitview.domain.usecase

import com.afquintana.splitview.domain.model.OperationResult
import com.afquintana.splitview.domain.model.SplitConfiguration
import com.afquintana.splitview.domain.model.SplitLaunchError
import com.afquintana.splitview.domain.repository.AnalyticsRepository
import com.afquintana.splitview.domain.repository.SplitScreenRepository
import javax.inject.Inject

class LaunchSplitPairUseCase @Inject constructor(
    private val splitScreenRepository: SplitScreenRepository,
    private val analyticsRepository: AnalyticsRepository,
) {
    suspend operator fun invoke(configuration: SplitConfiguration): OperationResult<Unit, SplitLaunchError> {
        val primaryApp = configuration.primaryApp
            ?: return OperationResult.Failure(SplitLaunchError.MissingPrimaryApp)
        val secondaryApp = configuration.secondaryApp
            ?: return OperationResult.Failure(SplitLaunchError.MissingSecondaryApp)

        val result = splitScreenRepository.launchPair(primaryApp, secondaryApp)
        if (result is OperationResult.Success) {
            analyticsRepository.trackSplitLaunch(
                primaryPackage = primaryApp.packageName,
                secondaryPackage = secondaryApp.packageName,
                ratio = configuration.ratio,
            )
        }
        return result
    }
}
