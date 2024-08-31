package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.IpAddressApiService
import ir.vidzy.data.repository.IpAddressRepository
import ir.vidzy.data.source.remote.IpAddressDataSource
import ir.vidzy.domain.repository.IIpAddressRepository
import ir.vidzy.domain.usecase.IpAddressRepositoryUseCase
import javax.inject.Named


@Module
@InstallIn(ViewModelComponent::class)
abstract class BindingIpAddressModule {

    @Binds
    abstract fun bindIpAddressRepository(ipAddressRepository: IpAddressRepository): IIpAddressRepository
}

@Module
@InstallIn(ActivityComponent::class)
class IpAddressModule {

    @Provides
    fun provideIpAddressRepositoryUseCase(ipAddressRepository: IpAddressRepository) =
        IpAddressRepositoryUseCase(ipAddressRepository)

    @Provides
    fun provideIpAddressDataSource(
        @Named("Ip") ipAddressApiService: IpAddressApiService
    ) = IpAddressDataSource(ipAddressApiService)
}