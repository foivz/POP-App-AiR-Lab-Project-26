package hr.foi.popapp.ws.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object HTTPLogger {
    fun getLogger(): OkHttpClient {
        val interceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
            // BODY prints headers too, and ours carry the user's JWT.
            redactHeader("Authorization")
        }

        return OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .build()
    }
}
