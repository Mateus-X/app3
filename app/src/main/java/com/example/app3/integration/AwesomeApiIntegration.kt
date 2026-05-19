package com.example.app3.integration

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class CurrencyResponse(val bid: String)

interface AwesomeApiIntegration {
    @GET("last/{coins}")
    suspend fun getQuotes(@Path("coins") coins: String): Map<String, CurrencyResponse>
}

object RetrofitClient {
    val api: AwesomeApiIntegration by lazy {
        Retrofit.Builder()
            .baseUrl("https://economia.awesomeapi.com.br/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AwesomeApiIntegration::class.java)
    }
}