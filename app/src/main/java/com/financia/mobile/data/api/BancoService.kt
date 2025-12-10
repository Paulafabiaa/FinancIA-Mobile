package com.financia.mobile.data.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.google.gson.Gson
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

// ========== DATA CLASSES ==========
data class ExchangeRateResponse(
    val rates: Map<String, Double>? = null
)

// ========== RETROFIT SERVICE ==========
interface BancoService {
    @GET("latest?base=CLP&symbols=USD,EUR")
    suspend fun getExchangeRates(): Response<ExchangeRateResponse>
}

// ========== RETROFIT CLIENT ==========
object RetrofitClient {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    fun createBancoService(): BancoService {
        return Retrofit.Builder()
            .baseUrl("https://api.exchangerate-api.com/v4/")
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create(Gson()))
            .build()
            .create(BancoService::class.java)
    }
}
