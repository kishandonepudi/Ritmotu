package com.ritmotu.app.remote

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface RemoteModule {
    @Binds fun gateway(impl: AndroidTvGateway): TvGateway

    @Binds fun store(impl: PrefsSavedTvStore): SavedTvStore
}
