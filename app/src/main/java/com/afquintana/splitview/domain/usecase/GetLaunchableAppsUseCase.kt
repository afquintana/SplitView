package com.afquintana.splitview.domain.usecase

import com.afquintana.splitview.domain.repository.AppCatalogRepository
import javax.inject.Inject

class GetLaunchableAppsUseCase @Inject constructor(
    private val repository: AppCatalogRepository,
) {
    operator fun invoke() = repository.observeLaunchableApps()
}
