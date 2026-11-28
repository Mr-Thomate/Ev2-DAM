package com.fabiancg.ejemplosfuncionesnativas.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface TriviaApiService{
    @GET("api/trivias")
    suspend fun obtenerTrivias(): List<PreguntaTrivia>
}

object RetrofitClient {
    private const val BASE_URL = "https://triviaesfocar.onrender.com"
    val triviaApiService: TriviaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TriviaApiService::class.java)
    }
}