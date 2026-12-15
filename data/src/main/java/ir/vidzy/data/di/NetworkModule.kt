package ir.vidzy.data.di

import android.os.Build
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.BuildConfig
import ir.vidzy.data.api.*
import ir.vidzy.data.api.middleware.HeaderInterceptor
import ir.vidzy.data.api.middleware.TokenAuthenticator
import ir.vidzy.data.datasource.local.EnvironmentLocalDataSource
import ir.vidzy.data.model.response.adapter.NetworkResponseAdapterFactory
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.*
import ir.vidzy.domain.util.INetworkWarningMonitor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

// Define custom qualifiers
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class CommonOkHttp

@Qualifier @Retention(AnnotationRetention.BINARY) annotation class AuthOkHttp

@Qualifier @Retention(AnnotationRetention.BINARY) annotation class CommonRetrofit

@Qualifier @Retention(AnnotationRetention.BINARY) annotation class AuthRetrofit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }

    @Provides
    fun provideNetworkWarningMonitor(monitor: NetworkWarningMonitor): INetworkWarningMonitor = monitor

    @Provides
    @Singleton
    fun provideHeaderInterceptor(
        vidzyPreferences: VidzyPreferences,
        environmentLocalDataSource: EnvironmentLocalDataSource,
    ): HeaderInterceptor {
        return HeaderInterceptor(
            vidzyPreferences = vidzyPreferences,
            apiBaseUrlProvider = environmentLocalDataSource::getApiBaseUrl,
            appVersion = BuildConfig.VERSION_NAME.substringAfter('_'),
            deviceName = "${Build.MANUFACTURER} ${Build.MODEL}".trim().ifBlank { Build.MODEL },
        )
    }

    @Provides
    @Singleton
    fun provideTokenRefresher(
        refreshTokenApiService: RefreshTokenApiService,
        vidzyPreferences: VidzyPreferences,
    ): TokenRefresher {
        return TokenRefresher(refreshTokenApiService, vidzyPreferences)
    }

    @Provides
    @Singleton
    fun provideTokenAuthenticator(refresher: TokenRefresher): TokenAuthenticator {
        return TokenAuthenticator(refresher)
    }

    @Provides
    @Singleton
    @CommonOkHttp
    fun provideOkHttpClient(
        headerInterceptor: HeaderInterceptor,
        tokenAuthenticator: TokenAuthenticator,
        apiMonitorInterceptor: ApiMonitorInterceptor,
        networkWarningMonitor: NetworkWarningMonitor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .eventListenerFactory(SlowRequestListener.factory(networkWarningMonitor))
            .addInterceptor(headerInterceptor)
            .addInterceptor(apiMonitorInterceptor)
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .authenticator(tokenAuthenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @AuthOkHttp
    fun provideAuthOkHttpClient(
        headerInterceptor: HeaderInterceptor,
        apiMonitorInterceptor: ApiMonitorInterceptor,
        networkWarningMonitor: NetworkWarningMonitor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .eventListenerFactory(SlowRequestListener.factory(networkWarningMonitor))
            .addInterceptor(headerInterceptor)
            .addInterceptor(apiMonitorInterceptor)
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @CommonRetrofit
    fun provideRetrofit(
        @CommonOkHttp okHttpClient: OkHttpClient,
        environmentLocalDataSource: EnvironmentLocalDataSource,
    ): Retrofit {
        return Retrofit.Builder()
            .addCallAdapterFactory(NetworkResponseAdapterFactory())
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(environmentLocalDataSource.getApiBaseUrl())
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    @AuthRetrofit
    fun provideAuthRetrofit(
        @AuthOkHttp okHttpClient: OkHttpClient,
        environmentLocalDataSource: EnvironmentLocalDataSource,
    ): Retrofit {
        return Retrofit.Builder()
            .addCallAdapterFactory(NetworkResponseAdapterFactory())
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(environmentLocalDataSource.getApiBaseUrl())
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(@AuthRetrofit retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideRefreshTokenApiService(
        environmentLocalDataSource: EnvironmentLocalDataSource,
        headerInterceptor: HeaderInterceptor,
    ): RefreshTokenApiService {
        // because of circular dependency, have to create another retrofit instance for refreshing
        // token
        val okHttpClient =
            OkHttpClient.Builder()
                .addInterceptor(headerInterceptor)
                .addInterceptor(
                    HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)
                )
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()

        val retrofit =
            Retrofit.Builder()
                .addConverterFactory(GsonConverterFactory.create())
                .baseUrl(environmentLocalDataSource.getApiBaseUrl())
                .client(okHttpClient)
                .build()

        return retrofit.create(RefreshTokenApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSerialApiService(@CommonRetrofit retrofit: Retrofit): SerialApiService {
        return retrofit.create(SerialApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideVideoApiService(@CommonRetrofit retrofit: Retrofit): VideoApiService {
        return retrofit.create(VideoApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideBaseApiService(@CommonRetrofit retrofit: Retrofit): GeneralApiService {
        return retrofit.create(GeneralApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideProfileApiService(@CommonRetrofit retrofit: Retrofit): ProfileApiService {
        return retrofit.create(ProfileApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideRemoteConfigApiService(@CommonRetrofit retrofit: Retrofit): RemoteConfigApiService {
        return retrofit.create(RemoteConfigApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSubscriptionApiService(@CommonRetrofit retrofit: Retrofit): SubscriptionApiService {
        return retrofit.create(SubscriptionApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCharacterApiService(@CommonRetrofit retrofit: Retrofit): CharacterApiService {
        return retrofit.create(CharacterApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSearchApiService(@CommonRetrofit retrofit: Retrofit): SearchApiService {
        return retrofit.create(SearchApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideChallengeApiService(@CommonRetrofit retrofit: Retrofit): ChallengeApiService =
        retrofit.create(ChallengeApiService::class.java)
}
