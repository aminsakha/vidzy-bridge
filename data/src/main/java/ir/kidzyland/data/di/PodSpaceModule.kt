package ir.kidzyland.data.di

import android.content.SharedPreferences
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.components.SingletonComponent
import io.tus.android.client.TusPreferencesURLStore
import io.tus.java.client.TusClient
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.api.middleware.HeaderInterceptor
import ir.kidzyland.data.api.middleware.TokenAuthenticator
import ir.kidzyland.data.podspace.PodSpaceApiService
import ir.kidzyland.data.podspace.PodSpaceDataSource
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.data.util.TokenRefresher
import ir.kidzyland.domain.repositories.IPodSpaceRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import podspace.PodSpaceRepository
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.net.URL
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PodSpaceBindingModule {
    @Binds
    abstract fun bindPodSpaceRepository(podSpaceRepository: PodSpaceRepository): IPodSpaceRepository
}

@Module
@InstallIn(ActivityComponent::class)
class PodSpaceModule {

    @Provides
    fun providePodSpaceDataSource(
        podSpaceApiService: PodSpaceApiService,
        tusClient: TusClient,
        tokenRefresher: TokenRefresher
    ) = PodSpaceDataSource(podSpaceApiService, tusClient, tokenRefresher)


}

@Module
@InstallIn(SingletonComponent::class)
object PodSpaceNetworkModule {

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

    @Provides
    @Singleton
    @Named("podspace")
    fun providePodSpaceOkHttpClient(
        headerInterceptor: HeaderInterceptor,
        tokenAuthenticator: TokenAuthenticator,
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(headerInterceptor)
        .addInterceptor(loggingInterceptor)
        .authenticator(tokenAuthenticator)
        .build()

    @Provides
    @Singleton
    @Named("podspace")
    fun providePodSpaceRetrofit(
        @Named("podspace") okHttpClient: OkHttpClient
    ): Retrofit = Retrofit.Builder()
        .addConverterFactory(MoshiConverterFactory.create())
        .baseUrl(RuntimeConfig.env.podSpaceBaseUrl)
        .client(okHttpClient)
        .build()

    @Provides
    @Singleton
    fun provideTusPreferencesURLStore(
        sharedPreferences: SharedPreferences
    ): TusPreferencesURLStore {
        return TusPreferencesURLStore(sharedPreferences)
    }

    @Provides
    @Singleton
    fun provideTusClient(tusPreferencesURLStore: TusPreferencesURLStore): TusClient =
        TusClient().apply {
            uploadCreationURL =
                URL(RuntimeConfig.env.podSpaceBaseUrl + "api/files/resumable_upload")
            enableResuming(tusPreferencesURLStore)
            connectTimeout = 10000
        }

    @Provides
    @Singleton
    fun providePodSpaceApiServices(@Named("podspace") retrofit: Retrofit) =
        retrofit.create(PodSpaceApiService::class.java)
}
