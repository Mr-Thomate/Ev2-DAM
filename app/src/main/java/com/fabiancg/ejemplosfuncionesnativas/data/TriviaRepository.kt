package com.fabiancg.ejemplosfuncionesnativas.data

import android.content.Context
import com.google.gson.Gson
import java.util.UUID

data class ResultadoTrivia(
    val idLocal: String = UUID.randomUUID().toString(),
    val codigoEstudiante: String,
    val puntaje: Int,
    val totalPreguntas: Int,
    val fecha: Long = System.currentTimeMillis()
)

// Guarda en el teléfono (como JSON) las preguntas y los resultados sin enviar
class TriviaRepository(context: Context) {
    private val preferencia = context.getSharedPreferences("trivia_offline", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun leerPreguntas(): List<PreguntaTrivia> {
        val json = preferencia.getString("preguntas", null) ?: return emptyList()
        return gson.fromJson(json, Array<PreguntaTrivia>::class.java).toList()
    }

    private fun leerPendientes(): List<ResultadoTrivia> {
        val json = preferencia.getString("pendientes", null) ?: return emptyList()
        return gson.fromJson(json, Array<ResultadoTrivia>::class.java).toList()
    }

    private fun guardarPendientes(lista: List<ResultadoTrivia>) {
        preferencia.edit().putString("pendientes", gson.toJson(lista)).apply()
    }

    fun agregarResultado(resultado: ResultadoTrivia) {
        guardarPendientes(leerPendientes() + resultado)
    }

    suspend fun descargarPreguntas(): List<PreguntaTrivia> {
        val preguntas = RetrofitClient.triviaApiService.obtenerTrivias()
        if (preguntas.isNotEmpty()) {
            preferencia.edit().putString("preguntas", gson.toJson(preguntas)).apply()
        }
        return preguntas
    }

    // Sube lo pendiente y refresca las preguntas. Si falla, se reintenta después
    suspend fun sincronizar() {
        try {
            for (resultado in leerPendientes()) {
                val respuesta = RetrofitClient.triviaApiService.enviarResultado(resultado)
                if (!respuesta.isSuccessful) break
                guardarPendientes(leerPendientes().filter { it.idLocal != resultado.idLocal })
            }
        } catch (e: Exception) {
            // Quedan guardados en el teléfono
        }
        try {
            descargarPreguntas()
        } catch (e: Exception) {
            // Se siguen usando las preguntas guardadas
        }
    }
}
