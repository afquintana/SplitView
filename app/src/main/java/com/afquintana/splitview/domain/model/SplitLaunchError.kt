package com.afquintana.splitview.domain.model

sealed interface SplitLaunchError {
    data object MissingPrimaryApp : SplitLaunchError
    data object MissingSecondaryApp : SplitLaunchError
    data class AppUnavailable(val packageName: String) : SplitLaunchError
    data class SystemError(val cause: Throwable) : SplitLaunchError
}
