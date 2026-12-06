package com.bookloop.app.data

import android.content.Context
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

private const val BOOKLOOP_API_BASE = "https://booklooop.onrender.com/api/v1/"

class AuthInterceptor(private val sessions: SessionStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { sessions.accessToken() }
        val request = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
        }.build()
        return chain.proceed(request)
    }
}

object ApiClient {
    fun create(context: Context): BookLoopApi {
        val sessions = SessionStore(context.applicationContext)
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessions))
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BOOKLOOP_API_BASE)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BookLoopApi::class.java)
    }
}
