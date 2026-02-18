package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.repositories.AuthRepository
import ir.kidzyland.domain.repositories.IAuthRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthBindingModule {

    @Binds
    abstract fun bindAuthRepository(authRepository: AuthRepository): IAuthRepository
}
