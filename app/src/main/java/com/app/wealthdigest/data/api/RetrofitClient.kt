package com.app.wealthdigest.data.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Generous timeouts so the first (cold) request at app launch — DNS + TLS handshake on a fresh
    // connection — has time to complete instead of timing out and silently falling back to mock news.
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val eventRegistry: EventRegistryService by lazy {
        Retrofit.Builder()
            .baseUrl("https://eventregistry.org/")
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EventRegistryService::class.java)
    }
}
