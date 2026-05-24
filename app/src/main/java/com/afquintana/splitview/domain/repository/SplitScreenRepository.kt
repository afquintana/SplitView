package com.afquintana.splitview.domain.repository

import com.afquintana.splitview.domain.model.LaunchableApp
import com.afquintana.splitview.domain.model.OperationResult
import com.afquintana.splitview.domain.model.SplitLaunchError

interface SplitScreenRepository {
    suspend fun launchPair(
        primaryApp: LaunchableApp,
        secondaryApp: LaunchableApp,
    ): OperationResult<Unit, SplitLaunchError>
}
