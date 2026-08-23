package dev.samandar.network.educationnetwork

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class ApiKeyInterceptor @Inject constructor(): Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val newRequest = originalRequest.newBuilder()
            .addHeader("X-Access-Key",API_KEY)
            .addHeader("Content-Type", "application/json")
            .build()

        return chain.proceed(newRequest)
    }

    private companion object {
        const val API_KEY = "\$2a\$10\$LcHLz6S9UjO7Znet7vY2zOy1uqAGBV85NyIxDBnrHF0z/nBNIvfuG"
    }

}