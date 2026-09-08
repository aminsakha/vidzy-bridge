package ir.kidzyland.data.di

import android.content.Context
import com.google.gson.Gson
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.BaseApiService
import ir.kidzyland.data.api.ChallengeApiService
import ir.kidzyland.data.api.DownloadApiService
import ir.kidzyland.data.api.FavoriteApiService
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.api.RefreshTokenApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.api.middleware.HeaderInterceptor
import ir.kidzyland.data.api.middleware.TokenAuthenticator
import ir.kidzyland.data.models.response.adapter.NetworkResponseAdapterFactory
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.data.util.ApiMonitorInterceptor
import ir.kidzyland.data.util.CheckConnectivityUtil
import ir.kidzyland.data.util.TokenRefresher
import ir.kidzyland.domain.usecases.auth.GetTokenUseCase
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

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
    @Singleton
    fun provideCheckConnectivityUtil(@ApplicationContext context: Context): CheckConnectivityUtil {
        return CheckConnectivityUtil.initialize(context)
    }

    @Provides
    @Singleton
    fun provideHeaderInterceptor(getTokenUseCase: Lazy<GetTokenUseCase>): HeaderInterceptor {
        // Defer the repository graph: its Retrofit clients depend on this interceptor.
        return HeaderInterceptor(getTokenUseCase)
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
        apiMonitorInterceptor: ApiMonitorInterceptor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(headerInterceptor)
            .addInterceptor(apiMonitorInterceptor)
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
        apiMonitorInterceptor: ApiMonitorInterceptor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(headerInterceptor)
            .addInterceptor(apiMonitorInterceptor)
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
    fun provideRefreshTokenApiService(@AuthRetrofit retrofit: Retrofit): RefreshTokenApiService {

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
    fun providePostApiService(@CommonRetrofit retrofit: Retrofit): FavoriteApiService {
        return retrofit.create(FavoriteApiService::class.java)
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
