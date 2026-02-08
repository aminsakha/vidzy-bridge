package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.SearchApiService
import ir.vidzy.data.datasource.remote.SearchVideoRemoteDataSource

@Module
@InstallIn(ActivityComponent::class)
class SearchModule {

    @Provides
    fun provideSearchVideoDataSource(
        searchApiService: SearchApiService,
    ) = SearchVideoRemoteDataSource(searchApiService)

}

