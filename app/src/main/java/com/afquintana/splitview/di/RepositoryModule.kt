package com.afquintana.splitview.di

import com.afquintana.splitview.data.analytics.FirebaseAnalyticsRepository
import com.afquintana.splitview.data.app.AndroidAppCatalogRepository
import com.afquintana.splitview.data.crash.FirebaseCrashReporter
import com.afquintana.splitview.data.split.AndroidSplitScreenRepository
import com.afquintana.splitview.domain.repository.AnalyticsRepository
import com.afquintana.splitview.domain.repository.AppCatalogRepository
import com.afquintana.splitview.domain.repository.CrashReporter
import com.afquintana.splitview.domain.repository.SplitScreenRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAppCatalogRepository(
        repository: AndroidAppCatalogRepository,
    ): AppCatalogRepository

    @Binds
    @Singleton
    abstract fun bindSplitScreenRepository(
        repository: AndroidSplitScreenRepository,
    ): SplitScreenRepository

    @Binds
    @Singleton
    abstract fun bindAnalyticsRepository(
        repository: FirebaseAnalyticsRepository,
    ): AnalyticsRepository

    @Binds
    @Singleton
    abstract fun bindCrashReporter(
        reporter: FirebaseCrashReporter,
    ): CrashReporter
}
