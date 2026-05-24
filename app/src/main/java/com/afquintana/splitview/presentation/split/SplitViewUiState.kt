package com.afquintana.splitview.presentation.split

import com.afquintana.splitview.domain.model.LaunchableApp
import com.afquintana.splitview.presentation.common.UiText

data class SplitViewUiState(
    val isLoading: Boolean = true,
    val apps: List<LaunchableApp> = emptyList(),
    val selectedPrimaryApp: LaunchableApp? = null,
    val selectedSecondaryApp: LaunchableApp? = null,
    val splitRatio: Float = 0.5f,
    val error: UiText? = null,
    val launchMessage: UiText? = null,
) {
    val canLaunch: Boolean = selectedPrimaryApp != null && selectedSecondaryApp != null
}
