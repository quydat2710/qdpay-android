package com.qdpay.app.di

import com.qdpay.app.BuildConfig
import com.qdpay.app.auth.TokenStore
import com.qdpay.app.network.AuthApi
import com.qdpay.app.network.AuthAuthenticator
import com.qdpay.app.network.KycApi
import com.qdpay.app.network.NotificationApi
import com.qdpay.app.network.UserApi
import com.qdpay.app.network.WalletApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.Retrofit
import javax.inject.Qualifier
import javax.inject.Singleton

/** Marks the OkHttpClient/Retrofit/AuthApi that has no authenticator attached — used only by
 *  [AuthAuthenticator] itself for the refresh call, to avoid recursive auth challenges. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class Plain

/** Marks the "real" OkHttpClient/Retrofit that every repository-facing API interface is built from. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class Authenticated

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Endpoints that must never get an auto-attached (possibly stale/absent) access token.
    private val PUBLIC_PATHS = listOf(
        "api/v1/auth/register-otp",
        "api/v1/auth/verify-otp",
        "api/v1/auth/login",
        "api/v1/auth/refresh-token"
    )

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(tokenStore: TokenStore): Interceptor = Interceptor { chain ->
        val request = chain.request()
        val path = request.url.encodedPath.removePrefix("/")
        val isPublicEndpoint = PUBLIC_PATHS.any { path.endsWith(it) }
        val hasExplicitAuthHeader = request.header("Authorization") != null

        val finalRequest = if (!isPublicEndpoint && !hasExplicitAuthHeader) {
            tokenStore.accessToken?.let { token ->
                request.newBuilder().header("Authorization", "Bearer $token").build()
            } ?: request
        } else {
            request
        }
        chain.proceed(finalRequest)
    }

    private fun loggingInterceptor() = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
    }

    // Retrofit only runs the kotlinx.serialization converter on 2xx responses - a suspend fun
    // returning ApiResponse<T> directly (not Response<ApiResponse<T>>) throws HttpException for
    // any other status, bypassing ApiResponse/ApiError/unwrap() entirely. The backend's
    // GlobalExceptionHandler always sends the same envelope regardless of status (400/401/409/...),
    // so rewriting the code here lets every existing call site's unwrap()/unwrapUnit() keep working
    // uniformly. Registered before the logging interceptor below, which makes this one the outer
    // of the two - the logging interceptor sits closer to the network and logs the real status
    // first, then hands the response back out to this one to rewrite.
    private fun errorNormalizingInterceptor() = Interceptor { chain ->
        val response = chain.proceed(chain.request())
        if (response.isSuccessful) response else response.newBuilder().code(200).message("OK").build()
    }

    @Plain
    @Provides
    @Singleton
    fun providePlainOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(errorNormalizingInterceptor())
        .addInterceptor(loggingInterceptor())
        .build()

    @Plain
    @Provides
    @Singleton
    fun providePlainRetrofit(@Plain client: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Plain
    @Provides
    @Singleton
    fun providePlainAuthApi(@Plain retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    // AuthAuthenticator itself is constructor-injected (@Inject on the class) - no @Provides needed here.

    @Authenticated
    @Provides
    @Singleton
    fun provideAuthenticatedOkHttpClient(
        authInterceptor: Interceptor,
        authAuthenticator: AuthAuthenticator
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .authenticator(authAuthenticator)
        .addInterceptor(errorNormalizingInterceptor())
        .addInterceptor(loggingInterceptor())
        .build()

    @Authenticated
    @Provides
    @Singleton
    fun provideAuthenticatedRetrofit(@Authenticated client: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideAuthApi(@Authenticated retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideUserApi(@Authenticated retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.java)

    @Provides
    @Singleton
    fun provideKycApi(@Authenticated retrofit: Retrofit): KycApi = retrofit.create(KycApi::class.java)

    @Provides
    @Singleton
    fun provideWalletApi(@Authenticated retrofit: Retrofit): WalletApi = retrofit.create(WalletApi::class.java)

    @Provides
    @Singleton
    fun provideNotificationApi(@Authenticated retrofit: Retrofit): NotificationApi = retrofit.create(NotificationApi::class.java)
}
