package com.afquintana.splitview.presentation.split

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.afquintana.splitview.R
import com.afquintana.splitview.domain.model.LaunchableApp
import com.afquintana.splitview.domain.model.OperationResult
import com.afquintana.splitview.domain.model.SplitConfiguration
import com.afquintana.splitview.domain.model.SplitLaunchError
import com.afquintana.splitview.domain.usecase.GetLaunchableAppsUseCase
import com.afquintana.splitview.domain.usecase.LaunchSplitPairUseCase
import com.afquintana.splitview.domain.usecase.NormalizeSplitRatioUseCase
import com.afquintana.splitview.presentation.common.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplitViewViewModel @Inject constructor(
    private val getLaunchableAppsUseCase: GetLaunchableAppsUseCase,
    private val launchSplitPairUseCase: LaunchSplitPairUseCase,
    private val normalizeSplitRatioUseCase: NormalizeSplitRatioUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplitViewUiState())
    val uiState: StateFlow<SplitViewUiState> = _uiState.asStateFlow()

    private var loadAppsJob: Job? = null

    init {
        loadApps()
    }

    fun onEvent(event: SplitViewEvent) {
        when (event) {
            SplitViewEvent.RefreshApps -> loadApps()
            SplitViewEvent.LaunchSplitView -> launchSplitView()
            SplitViewEvent.ClearMessage -> clearMessage()
            is SplitViewEvent.SelectApp -> selectApp(event.pane, event.app)
            is SplitViewEvent.UpdateSplitRatio -> updateSplitRatio(event.ratio)
        }
    }

    private fun loadApps() {
        loadAppsJob?.cancel()
        loadAppsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getLaunchableAppsUseCase()
                .catch {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = UiText(R.string.error_loading_apps),
                        )
                    }
                }
                .collect { apps ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            apps = apps,
                            error = null,
                        )
                    }
                }
        }
    }

    private fun selectApp(pane: SplitPane, app: LaunchableApp) {
        _uiState.update {
            when (pane) {
                SplitPane.Primary -> it.copy(selectedPrimaryApp = app, launchMessage = null)
                SplitPane.Secondary -> it.copy(selectedSecondaryApp = app, launchMessage = null)
            }
        }
    }

    private fun updateSplitRatio(ratio: Float) {
        _uiState.update { it.copy(splitRatio = normalizeSplitRatioUseCase(ratio)) }
    }

    private fun launchSplitView() {
        viewModelScope.launch {
            val state = _uiState.value
            val result = launchSplitPairUseCase(
                SplitConfiguration(
                    primaryApp = state.selectedPrimaryApp,
                    secondaryApp = state.selectedSecondaryApp,
                    ratio = state.splitRatio,
                ),
            )
            _uiState.update {
                it.copy(launchMessage = result.toUiText())
            }
        }
    }

    private fun clearMessage() {
        _uiState.update { it.copy(launchMessage = null) }
    }

    private fun OperationResult<Unit, SplitLaunchError>.toUiText(): UiText = when (this) {
        is OperationResult.Success -> UiText(R.string.launch_started)
        is OperationResult.Failure -> when (error) {
            SplitLaunchError.MissingPrimaryApp -> UiText(R.string.error_missing_primary)
            SplitLaunchError.MissingSecondaryApp -> UiText(R.string.error_missing_secondary)
            is SplitLaunchError.AppUnavailable -> UiText(R.string.error_app_unavailable)
            is SplitLaunchError.SystemError -> UiText(R.string.error_launch_failed)
        }
    }
}
