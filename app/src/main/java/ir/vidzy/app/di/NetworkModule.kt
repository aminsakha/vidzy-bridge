package ir.vidzy.app.di


import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.app.BuildConfig
import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.api.BaseApiService
import ir.vidzy.data.api.CharacterApiService
import ir.vidzy.data.api.CommentApiService
import ir.vidzy.data.api.CrashApiService
import ir.vidzy.data.api.IpAddressApiService
import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.api.RateApiService
import ir.vidzy.data.api.RefreshTokenApiService
import ir.vidzy.data.api.SerialApiService
import ir.vidzy.data.api.SettingApiService
import ir.vidzy.data.api.SubscriptionApiService
import ir.vidzy.data.api.UpdateApiService
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.api.WalletApiService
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
import javax.inject.Qualifier
import javax.inject.Singleton

// Define custom qualifiers
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CommonOkHttp

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthOkHttp

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CommonRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthRetrofit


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
    @CommonOkHttp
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
    @AuthOkHttp
    fun provideAuthOkHttpClient(
        headerInterceptor: HeaderInterceptor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(headerInterceptor)
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @CommonRetrofit
    fun provideRetrofit(@CommonOkHttp okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .addCallAdapterFactory(NetworkResponseAdapterFactory())
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    @AuthRetrofit
    fun provideAuthRetrofit(@AuthOkHttp okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .addCallAdapterFactory(NetworkResponseAdapterFactory())
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    fun provideIpAddressApiService(): IpAddressApiService {
        val gson = GsonBuilder().setLenient().create()
        val retrofit = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create(gson))
            .baseUrl("https://google.com/")
            .build()
        return retrofit.create(IpAddressApiService::class.java)
    }


    @Provides
    @Singleton
    fun provideAuthApiService(@AuthRetrofit retrofit: Retrofit): AuthApiService {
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
    fun provideBaseApiService(@CommonRetrofit retrofit: Retrofit): BaseApiService {
        return retrofit.create(BaseApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideProfileApiService(@CommonRetrofit retrofit: Retrofit): ProfileApiService {
        return retrofit.create(ProfileApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUpdateApiService(@CommonRetrofit retrofit: Retrofit): UpdateApiService {
        return retrofit.create(UpdateApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSubscriptionApiService(@CommonRetrofit retrofit: Retrofit): SubscriptionApiService {
        return retrofit.create(SubscriptionApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideWalletApiService(@CommonRetrofit retrofit: Retrofit): WalletApiService {
        return retrofit.create(WalletApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCrashApiService(@CommonRetrofit retrofit: Retrofit): CrashApiService {
        return retrofit.create(CrashApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCharacterApiService(@CommonRetrofit retrofit: Retrofit): CharacterApiService {
        return retrofit.create(CharacterApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCommentApiService(@CommonRetrofit retrofit: Retrofit): CommentApiService {
        return retrofit.create(CommentApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideRateApiService(@CommonRetrofit retrofit: Retrofit): RateApiService {
        return retrofit.create(RateApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSettingApiService(@CommonRetrofit retrofit: Retrofit): SettingApiService {
        return retrofit.create(SettingApiService::class.java)
    }

}