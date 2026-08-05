package com.qdpay.app.network

import com.qdpay.app.auth.TokenStore
import com.qdpay.app.auth.data.RefreshTokenRequest
import com.qdpay.app.di.Plain
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles an expired ACCESS token transparently: refreshes it and retries the original request.
 * Single-flight via [mutex] so concurrent 401s trigger only one refresh call, not one each.
 * Uses a [plainAuthApi] pointed at a client with no authenticator attached, to avoid recursion.
 */
@Singleton
class AuthAuthenticator @Inject constructor(
    private val tokenStore: TokenStore,
    @Plain private val plainAuthApi: AuthApi
) : Authenticator {

    private val mutex = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseChainLength(response) >= 3) return null // already retried once, give up

        val refreshToken = tokenStore.refreshToken ?: return null
        val failedAccessToken = response.request.header("Authorization")?.removePrefix("Bearer ")

        return runBlocking {
            mutex.withLock {
                // Another concurrent request may have already refreshed while we waited for the lock.
                val currentAccessToken = tokenStore.accessToken
                if (currentAccessToken != null && currentAccessToken != failedAccessToken) {
                    return@withLock response.request.newBuilder()
                        .header("Authorization", "Bearer $currentAccessToken")
                        .build()
                }

                try {
                    val tokens = plainAuthApi.refreshToken(RefreshTokenRequest(refreshToken)).unwrap()
                    tokenStore.saveTokens(tokens.accessToken, tokens.refreshToken)
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${tokens.accessToken}")
                        .build()
                } catch (e: Exception) {
                    tokenStore.clear()
                    null
                }
            }
        }
    }

    private fun responseChainLength(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
