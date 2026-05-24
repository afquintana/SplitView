package com.afquintana.splitview.presentation.split

import com.afquintana.splitview.domain.model.LaunchableApp

sealed interface SplitViewEvent {
    data object RefreshApps : SplitViewEvent
    data object LaunchSplitView : SplitViewEvent
    data object ClearMessage : SplitViewEvent
    data class SelectApp(val pane: SplitPane, val app: LaunchableApp) : SplitViewEvent
    data class UpdateSplitRatio(val ratio: Float) : SplitViewEvent
}
