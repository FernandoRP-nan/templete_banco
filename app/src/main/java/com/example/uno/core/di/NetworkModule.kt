package com.example.uno.core.di

import com.example.uno.BuildConfig
import com.example.uno.core.network.fake.FakeBankBackendInterceptor
import com.example.uno.core.security.AuthInterceptor
import com.example.uno.core.security.CorrelationIdInterceptor
import com.example.uno.core.security.TokenAuthenticator
import com.example.uno.feature.auth.data.remote.AuthApi
import com.example.uno.feature.dashboard.data.remote.DashboardApi
import com.example.uno.feature.movements.data.remote.MovementApi
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton
import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.BASIC
        }
    }

    @Provides
    @Singleton
    @Named("refreshClient")
    fun provideRefreshClient(
        loggingInterceptor: HttpLoggingInterceptor,
        correlationIdInterceptor: CorrelationIdInterceptor,
        fakeBankBackendInterceptor: FakeBankBackendInterceptor,
    ): OkHttpClient = baseClientBuilder(
        loggingInterceptor = loggingInterceptor,
        correlationIdInterceptor = correlationIdInterceptor,
        fakeBankBackendInterceptor = fakeBankBackendInterceptor,
    ).build()

    @Provides
    @Singleton
    fun provideAuthorizedClient(
        loggingInterceptor: HttpLoggingInterceptor,
        correlationIdInterceptor: CorrelationIdInterceptor,
        fakeBankBackendInterceptor: FakeBankBackendInterceptor,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient = baseClientBuilder(
        loggingInterceptor = loggingInterceptor,
        correlationIdInterceptor = correlationIdInterceptor,
        fakeBankBackendInterceptor = fakeBankBackendInterceptor,
    )
        // OkHttp es el motor HTTP real; aqui le conectamos seguridad y headers globales.
        .addInterceptor(authInterceptor)
        // Authenticator entra cuando el servidor responde 401 para intentar refresh del token.
        .authenticator(tokenAuthenticator)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            // Retrofit usa el cliente OkHttp y convierte interfaces Kotlin en APIs tipadas.
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    @Named("refreshRetrofit")
    fun provideRefreshRetrofit(
        @Named("refreshClient") okHttpClient: OkHttpClient,
        gson: Gson,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    @Named("refreshApi")
    fun provideRefreshAuthApi(@Named("refreshRetrofit") retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideDashboardApi(retrofit: Retrofit): DashboardApi =
        retrofit.create(DashboardApi::class.java)

    @Provides
    @Singleton
    fun provideMovementApi(retrofit: Retrofit): MovementApi =
        retrofit.create(MovementApi::class.java)

    private fun baseClientBuilder(
        loggingInterceptor: HttpLoggingInterceptor,
        correlationIdInterceptor: CorrelationIdInterceptor,
        fakeBankBackendInterceptor: FakeBankBackendInterceptor,
    ): OkHttpClient.Builder = OkHttpClient.Builder()
        .apply {
            // Si en produccion defines el pin real del certificado, OkHttp lo validara aqui.
            if (BuildConfig.CERT_PIN.isNotBlank()) {
                certificatePinner(
                    CertificatePinner.Builder()
                        .add(BuildConfig.API_HOST, BuildConfig.CERT_PIN)
                        .build(),
                )
            }
        }
        // Correlation ID ayuda a rastrear una peticion desde la app hasta el backend.
        .addInterceptor(correlationIdInterceptor)
        .addInterceptor(loggingInterceptor)
        .apply {
            if (BuildConfig.USE_FAKE_BACKEND) {
                addInterceptor(fakeBankBackendInterceptor)
            }
        }
}
