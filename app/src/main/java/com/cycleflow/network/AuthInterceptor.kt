package com.cycleflow.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = runBlockingCatching { tokenManager.getTokenSync() }

        val request = if (!token.isNullOrEmpty()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")
                .build()
        } else {
            original.newBuilder()
                .header("Accept", "application/json")
                .build()
        }

        return chain.proceed(request)
    }

    private fun runBlockingCatching(block: suspend () -> String?): String? {
        return try {
            kotlinx.coroutines.runBlocking { block() }
        } catch (_: Exception) { null }
    }
}
