package ir.vidzy.app.di


import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.app.BuildConfig
import ir.vidzy.data.api.*
import ir.vidzy.data.api.middleware.HeaderInterceptor
import ir.vidzy.data.api.middleware.TokenAuthenticator
import ir.vidzy.data.model.response.adapter.NetworkResponseAdapterFactory
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.TokenRefresher
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideTokenInterceptor(vidzyPreferences: VidzyPreferences): HeaderInterceptor {
        return HeaderInterceptor(vidzyPreferences)
    }

    @Provides
    @Singleton
    fun provideTokenRefresher(
        refreshTokenApiService: RefreshTokenApiService,
        vidzyPreferences: VidzyPreferences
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
    fun provideOkHttpClient(
        headerInterceptor: HeaderInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(headerInterceptor)
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .authenticator(tokenAuthenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .addCallAdapterFactory(NetworkResponseAdapterFactory())
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .build()
    }


    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideRefreshTokenApiService(): RefreshTokenApiService {
        // because of circular dependency, have to create another retrofit instance for refreshing token
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .build()

        return retrofit.create(RefreshTokenApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideDownloadApiService(): DownloadApiService {
        // because of circular dependency, have to create another retrofit instance for refreshing token
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .build()

        val retrofit = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .build()

        return retrofit.create(DownloadApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSerialApiService(retrofit: Retrofit): SerialApiService {
        return retrofit.create(SerialApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideVideoApiService(retrofit: Retrofit): VideoApiService {
        return retrofit.create(VideoApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideBaseApiService(retrofit: Retrofit): BaseApiService {
        return retrofit.create(BaseApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideProfileApiService(retrofit: Retrofit): ProfileApiService {
        return retrofit.create(ProfileApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUpdateApiService(retrofit: Retrofit): UpdateApiService {
        return retrofit.create(UpdateApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSubscriptionApiService(retrofit: Retrofit): SubscriptionApiService {
        return retrofit.create(SubscriptionApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideWalletApiService(retrofit: Retrofit): WalletApiService {
        return retrofit.create(WalletApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCrashApiService(retrofit: Retrofit): CrashApiService {
        return retrofit.create(CrashApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCharacterApiService(retrofit: Retrofit): CharacterApiService {
        return retrofit.create(CharacterApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideRateApiService(retrofit: Retrofit): RateApiService {
        return retrofit.create(RateApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSettingApiService(retrofit: Retrofit): SettingApiService {
        return retrofit.create(SettingApiService::class.java)
    }

}