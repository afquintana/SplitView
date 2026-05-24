package com.afquintana.splitview.domain.model

data class SplitConfiguration(
    val primaryApp: LaunchableApp?,
    val secondaryApp: LaunchableApp?,
    val ratio: Float,
)
