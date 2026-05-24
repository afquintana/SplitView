package com.afquintana.splitview.domain.repository

import com.afquintana.splitview.domain.model.LaunchableApp
import kotlinx.coroutines.flow.Flow

interface AppCatalogRepository {
    fun observeLaunchableApps(): Flow<List<LaunchableApp>>
}
