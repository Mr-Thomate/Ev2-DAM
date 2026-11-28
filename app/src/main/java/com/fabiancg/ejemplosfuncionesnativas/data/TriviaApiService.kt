package com.fabiancg.ejemplosfuncionesnativas.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface TriviaApiService{
    @GET("api/trivias")
    suspend fun obtenerTrivias(): List<PreguntaTrivia>
}

object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:8080/"
    val triviaApiService: TriviaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TriviaApiService::class.java)
    }
}