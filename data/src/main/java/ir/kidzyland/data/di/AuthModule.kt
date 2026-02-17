package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.repositories.AuthRepository
import ir.kidzyland.data.source.remote.AuthRemoteDataSource
import ir.kidzyland.domain.repositories.IAuthRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthBindingModule {

    @Binds
    abstract fun bindAuthRepository(authRepository: AuthRepository): IAuthRepository
}
