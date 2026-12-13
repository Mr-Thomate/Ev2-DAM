package com.fabiancg.ejemplosfuncionesnativas.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

// Solo declaramos los campos del JSON que vamos a mostrar
data class WikipediaResponse(
    val title: String? = null,
    val description: String? = null,
    val extract: String? = null
)

interface WikipediaApiService {
    // Wikimedia pide un User-Agent que identifique la app y tenga un contacto
    @Headers("User-Agent: PuntoVerdeESFOCAR/1.0 (https://github.com/Mr-Thomate/Ev2-DAM)")
    @GET("page/summary/{termino}")
    suspend fun obtenerDefinicion(@Path("termino") termino: String): WikipediaResponse
}

object WikipediaClient {
    private const val BASE_URL = "https://es.wikipedia.org/api/rest_v1/"

    val servicio: WikipediaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WikipediaApiService::class.java)
    }
}
