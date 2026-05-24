package com.afquintana.splitview.domain.repository

interface CrashReporter {
    fun configure()
    fun recordNonFatal(throwable: Throwable)
}
