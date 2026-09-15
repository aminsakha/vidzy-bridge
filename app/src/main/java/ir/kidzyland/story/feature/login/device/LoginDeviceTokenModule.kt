package ir.kidzyland.story.feature.login.device

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LoginDeviceTokenModule {
    @Binds
    @Singleton
    abstract fun bindLoginDeviceTokenProvider(
        implementation: FirebaseLoginDeviceTokenProvider
    ): LoginDeviceTokenProvider
}
