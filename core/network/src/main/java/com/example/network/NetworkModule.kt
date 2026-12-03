package com.example.network

import com.example.security.CertificatePinProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.CertificatePinner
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
    fun provideCertificatePinner(
        certificatePinProvider: CertificatePinProvider
    ): CertificatePinner {
        return CertificatePinner.Builder()
            .add(
                certificatePinProvider.getHostname(),
                certificatePinProvider.getSha256Pin()
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideOkhttpClient(
        certificatePinner: CertificatePinner
    ): OkHttpClient {
        val httpLoggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .certificatePinner(certificatePinner)
            .addInterceptor(httpLoggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        certificatePinProvider: CertificatePinProvider,
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://${certificatePinProvider.getHostname()}/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideTelemetryApiServices(
        retrofit: Retrofit
    ): TelemetryApiService {
        return retrofit.create(TelemetryApiService::class.java)
    }
}
