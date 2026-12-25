package pg.dev.onestop.core.network

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import pg.dev.onestop.BuildConfig
import pg.dev.onestop.core.storage.SessionManager
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object ApiClient {

    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    fun create(sessionManager: SessionManager): OneStopApi {
        val contentType = "application/json".toMediaType()
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        // Dedicated unauthenticated client used solely for token refresh calls
        val refreshClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        val refreshApi = Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(refreshClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(OneStopApi::class.java)

        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val path = original.url.encodedPath
            val isPublicAuth = path.endsWith("/v1/auth/login") ||
                path.endsWith("/v1/auth/register-family") ||
                path.endsWith("/v1/auth/register-invited") ||
                path.endsWith("/v1/auth/refresh")

            val token = sessionManager.currentSession()?.accessToken
            val req = if (!isPublicAuth && !token.isNullOrBlank()) {
                original.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                original
            }
            chain.proceed(req)
        }

        val tokenAuthenticator = TokenRefreshAuthenticator(sessionManager, refreshApi)

        val okHttp = OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .authenticator(tokenAuthenticator)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttp)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(OneStopApi::class.java)
    }

    fun extractErrorMessage(throwable: Throwable): String {
        return when (throwable) {
            is HttpException -> {
                val rawBody = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
                val parsed = rawBody?.let {
                    runCatching { json.decodeFromString<ApiErrorEnvelope>(it) }.getOrNull()
                }
                parsed?.error?.message ?: "Server error (${throwable.code()})"
            }
            is IOException -> "Network error. Check your internet connection."
            else -> throwable.message ?: "Something went wrong"
        }
    }
}

private class TokenRefreshAuthenticator(
    private val sessionManager: SessionManager,
    private val refreshApi: OneStopApi
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Avoid infinite retry loops
        if (responseCount(response) >= 2) return null

        val path = response.request.url.encodedPath
        if (path.endsWith("/v1/auth/login") || path.endsWith("/v1/auth/refresh")) {
            return null
        }

        synchronized(lock) {
            val current = sessionManager.currentSession() ?: return null
            val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")

            // Another concurrent request already refreshed the token
            if (failedToken != null && current.accessToken != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer ${current.accessToken}")
                    .build()
            }

            val refreshed = runBlocking {
                runCatching {
                    val res = refreshApi.refresh(RefreshRequest(current.refreshToken))
                    if (res.isSuccessful) {
                        val body = res.body()
                        if (body != null) {
                            sessionManager.saveAuthResponse(body)
                            body.accessToken
                        } else null
                    } else {
                        sessionManager.clearSession()
                        null
                    }
                }.getOrNull()
            }

            return if (refreshed != null) {
                response.request.newBuilder()
                    .header("Authorization", "Bearer $refreshed")
                    .build()
            } else {
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
