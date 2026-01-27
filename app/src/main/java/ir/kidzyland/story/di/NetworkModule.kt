package ir.kidzyland.story.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.BannerApiService
import ir.kidzyland.data.api.BaseApiService
import ir.kidzyland.data.api.ChallengeApiService
import ir.kidzyland.data.api.CrashApiService
import ir.kidzyland.data.api.DownloadApiService
import ir.kidzyland.data.api.FavoriteApiService
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.api.RefreshTokenApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.api.TagTreeApiService
import ir.kidzyland.data.api.UpdateApiService
import ir.kidzyland.data.api.middleware.HeaderInterceptor
import ir.kidzyland.data.api.middleware.TokenAuthenticator
import ir.kidzyland.data.models.response.adapter.NetworkResponseAdapterFactory
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.data.util.TokenRefresher
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.moshi.MoshiConverterFactory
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
    fun provideHeaderInterceptor(storyPreferences: StoryPreferences): HeaderInterceptor {
        return HeaderInterceptor(storyPreferences)
    }

    @Provides
    @Singleton
    fun provideTokenRefresher(
        refreshTokenApiService: RefreshTokenApiService,
        storyPreferences: StoryPreferences,
    ): TokenRefresher {
        return TokenRefresher(refreshTokenApiService, storyPreferences)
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
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(headerInterceptor)
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .authenticator(tokenAuthenticator)
            .connectTimeout(15, TimeUnit.SECONDS)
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
            .connectTimeout(15, TimeUnit.SECONDS)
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
            .baseUrl(RuntimeConfig.env.apiBaseUrl)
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
            .baseUrl(RuntimeConfig.env.apiBaseUrl)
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
    fun provideRefreshTokenApiService(): RefreshTokenApiService {
        // because of circular dependency, have to create another retrofit instance for refreshing token
        val okHttpClient = OkHttpClient.Builder()        .readTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .build()

        val retrofit = Retrofit.Builder()
            .addConverterFactory(MoshiConverterFactory.create())
            .baseUrl(RuntimeConfig.env.apiBaseUrl)
            .client(okHttpClient)
            .build()

        return retrofit.create(RefreshTokenApiService::class.java)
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
    fun provideStoryApiService(@CommonRetrofit retrofit: Retrofit): StoryApiService {
        return retrofit.create(StoryApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUpdateApiService(@CommonRetrofit retrofit: Retrofit): UpdateApiService {
        return retrofit.create(UpdateApiService::class.java)
    }


    @Provides
    @Singleton
    fun provideCrashApiService(@CommonRetrofit retrofit: Retrofit): CrashApiService {
        return retrofit.create(CrashApiService::class.java)
    }

    @Provides
    @Singleton
    fun providePostApiService(@CommonRetrofit retrofit: Retrofit): FavoriteApiService {
        return retrofit.create(FavoriteApiService::class.java)
    }


    @Provides
    @Singleton
    fun provideTagTreeApiService(@CommonRetrofit retrofit: Retrofit): TagTreeApiService {
        return retrofit.create(TagTreeApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideBannerApiService(@CommonRetrofit retrofit: Retrofit): BannerApiService {
        return retrofit.create(BannerApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideDownloadApiService(@CommonRetrofit retrofit: Retrofit): DownloadApiService {
        return retrofit.create(DownloadApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideChallengeApiService(@CommonRetrofit retrofit: Retrofit): ChallengeApiService =
        retrofit.create(ChallengeApiService::class.java)

}
