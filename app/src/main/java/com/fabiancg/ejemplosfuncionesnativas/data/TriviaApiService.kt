package com.fabiancg.ejemplosfuncionesnativas.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface TriviaApiService{
    @GET("api/trivias")
    suspend fun obtenerTrivias(): List<PreguntaTrivia>

    @POST("api/resultados")
    suspend fun enviarResultado(@Body resultado: ResultadoTrivia): retrofit2.Response<Unit>
}

object RetrofitClient {
    // Para probar en tu PC con el emulador, usa "http://10.0.2.2:8080/"
    const val API_URL = "https://triviaesfocar.onrender.com/"
    val triviaApiService: TriviaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TriviaApiService::class.java)
    }
}