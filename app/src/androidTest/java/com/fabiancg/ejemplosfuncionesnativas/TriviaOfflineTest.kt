package com.fabiancg.ejemplosfuncionesnativas

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fabiancg.ejemplosfuncionesnativas.data.PreguntaTrivia
import com.fabiancg.ejemplosfuncionesnativas.data.ResultadoTrivia
import com.fabiancg.ejemplosfuncionesnativas.data.TriviaRepository
import com.google.gson.Gson
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
class TriviaOfflineTest {

    private val gson = Gson()
    private lateinit var contexto: Context
    private lateinit var repositorio: TriviaRepository

    private fun preferencias() = contexto.getSharedPreferences("trivia_offline", Context.MODE_PRIVATE)

    private fun resultado(puntaje: Int) = ResultadoTrivia(
        codigoEstudiante = "T-001",
        puntaje = puntaje,
        totalPreguntas = 5
    )

    @Before
    fun prepararDesdeCero() {
        contexto = ApplicationProvider.getApplicationContext()
        preferencias().edit().clear().commit()
        repositorio = TriviaRepository(contexto)
    }

    @After
    fun dejarLimpio() {
        preferencias().edit().clear().commit()
    }

    @Test
    fun sinPreguntasGuardadasLaListaEstaVacia() {
        assertTrue(repositorio.leerPreguntas().isEmpty())
    }

    @Test
    fun laPreguntasGuardadasSeLeenSinInternet() {
        val guardadas = listOf(
            PreguntaTrivia(1L, "Ética", "Pregunta 1", listOf("A", "B", "C"), 0),
            PreguntaTrivia(2L, "Primeros auxilios", "Pregunta 2", listOf("A", "B", "C"), 2)
        )
        preferencias().edit().putString("preguntas", gson.toJson(guardadas)).commit()

        assertEquals(guardadas, repositorio.leerPreguntas())
    }

    @Test
    fun unResultadoQuedaGuardadoEnElTelefonoComoPendiente() {
        val r = resultado(puntaje = 4)

        repositorio.agregarResultado(r)

        val json = preferencias().getString("pendientes", null)
        assertNotNull(json)
        val pendientes = gson.fromJson(json, Array<ResultadoTrivia>::class.java).toList()
        assertEquals(listOf(r), pendientes)
    }

    @Test
    fun losResultadosPendientesSeAcumulanEnOrden() {
        val primero = resultado(puntaje = 2)
        val segundo = resultado(puntaje = 5)

        repositorio.agregarResultado(primero)
        repositorio.agregarResultado(segundo)

        val json = preferencias().getString("pendientes", null)
        val pendientes = gson.fromJson(json, Array<ResultadoTrivia>::class.java).toList()
        assertEquals(listOf(primero, segundo), pendientes)
    }
}
