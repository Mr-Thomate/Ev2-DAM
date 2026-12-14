package com.fabiancg.ejemplosfuncionesnativas

import com.fabiancg.ejemplosfuncionesnativas.data.PreguntaTrivia
import com.fabiancg.ejemplosfuncionesnativas.data.ResultadoTrivia
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class TriviaModelosTest {

    private val gson = Gson()

    private fun resultado(puntaje: Int = 3) = ResultadoTrivia(
        codigoEstudiante = "EST-001",
        puntaje = puntaje,
        totalPreguntas = 5
    )

    @Test
    fun cadaResultadoNuevoTieneUnIdLocalUnico() {
        val a = resultado()
        val b = resultado()

        assertNotEquals(a.idLocal, b.idLocal)
        UUID.fromString(a.idLocal)
    }

    @Test
    fun laFechaDelResultadoEsLaDelMomentoEnQueSeCrea() {
        val antes = System.currentTimeMillis()
        val r = resultado()
        val despues = System.currentTimeMillis()

        assertTrue(r.fecha in antes..despues)
    }

    @Test
    fun unResultadoSobreviveAlViajeAJson() {
        val original = resultado(puntaje = 4)

        val json = gson.toJson(original)
        val leido = gson.fromJson(json, ResultadoTrivia::class.java)

        assertEquals(original, leido)
    }

    @Test
    fun laListaDePendientesSeLeeComoArregloIgualQueEnElRepositorio() {
        val pendientes = listOf(resultado(puntaje = 2), resultado(puntaje = 5))

        val json = gson.toJson(pendientes)
        val leidos = gson.fromJson(json, Array<ResultadoTrivia>::class.java).toList()

        assertEquals(pendientes, leidos)
    }

    @Test
    fun elJsonDelResultadoLlevaLosCamposQueSeEnvianALaApi() {
        val json = gson.toJson(resultado())

        listOf("idLocal", "codigoEstudiante", "puntaje", "totalPreguntas", "fecha").forEach { campo ->
            assertTrue("Falta el campo $campo en $json", json.contains("\"$campo\""))
        }
    }

    @Test
    fun unaPreguntaConservaSusOpcionesYLaRespuestaCorrecta() {
        val pregunta = PreguntaTrivia(
            id = 1L,
            categoria = "Ética y Deontología",
            pregunta = "¿Cuál es una conducta correcta?",
            opciones = listOf("Opción A", "Opción B", "Opción C", "Opción D"),
            indiceCorrecto = 2
        )

        val leida = gson.fromJson(gson.toJson(pregunta), PreguntaTrivia::class.java)

        assertEquals(pregunta, leida)
        assertEquals("Opción C", leida.opciones[leida.indiceCorrecto])
    }
}