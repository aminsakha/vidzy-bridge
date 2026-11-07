package ir.kidzyland.data.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.api.middleware.HeaderInterceptor
import ir.kidzyland.data.podspace.PodSpaceApiService
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.data.util.TokenRefresher
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PodSpaceNetworkModule {

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level =
                if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
        }

    @Provides
    @Singleton
    @Named("podspace")
    fun providePodSpaceOkHttpClient(
        headerInterceptor: HeaderInterceptor,
        tokenRefresher: TokenRefresher,
        loggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(headerInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator { _, response ->
                if (response.priorResponse != null) null
                else tokenRefresher.refreshToken()?.let { token ->
                    response.request.newBuilder()
                        .header(BuildConfig.AUTH_KEY, "${BuildConfig.AUTH_VALUE} $token")
                        .build()
                }
            }
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    @Named("podspace")
    fun providePodSpaceRetrofit(@Named("podspace") okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(RuntimeConfig.env.podSpaceBaseUrl)
            .client(okHttpClient)
            .build()

    @Provides
    @Singleton
    fun providePodSpaceApiServices(@Named("podspace") retrofit: Retrofit): PodSpaceApiService =
        retrofit.create(PodSpaceApiService::class.java)
}
