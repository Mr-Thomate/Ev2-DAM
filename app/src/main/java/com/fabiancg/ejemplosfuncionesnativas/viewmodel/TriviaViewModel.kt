package com.fabiancg.ejemplosfuncionesnativas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fabiancg.ejemplosfuncionesnativas.data.PreguntaTrivia
import com.fabiancg.ejemplosfuncionesnativas.data.ResultadoTrivia
import com.fabiancg.ejemplosfuncionesnativas.data.TriviaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TriviaUiState(
    val cargando: Boolean = true,
    val preguntas: List<PreguntaTrivia> = emptyList(),
    val indiceActual: Int = 0,
    val puntaje: Int = 0,
    val respuestaSeleccionada: Int? = null,
    val triviaTerminada: Boolean = false,
    val error: String? = null
)

class TriviaViewModel(application: Application) : AndroidViewModel(application) {
    private val repositorio = TriviaRepository(application)
    private val _uiState = MutableStateFlow(TriviaUiState())
    val uiState: StateFlow<TriviaUiState> = _uiState.asStateFlow()

    init {
        cargarPreguntas()
    }

    fun cargarPreguntas(){
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                // Primero lo guardado en el teléfono; si no hay nada, se descarga
                val preguntas = repositorio.leerPreguntas().ifEmpty { repositorio.descargarPreguntas() }
                _uiState.update {
                    it.copy(
                        preguntas = preguntas,
                        cargando = false,
                        indiceActual = 0,
                        puntaje = 0,
                        respuestaSeleccionada = null,
                        triviaTerminada = false
                    )
                }
            }catch (e: Exception){
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = "Conéctate a internet una vez para descargar las preguntas."
                    )
                }

            }
        }
    }

    fun seleccionarRespuesta(indiceOpcion: Int) {
        val estadoActual = _uiState.value
        if(estadoActual.respuestaSeleccionada != null) return
        val preguntaActual = estadoActual.preguntas.getOrNull(estadoActual.indiceActual) ?: return
        val esCorrecta = indiceOpcion == preguntaActual.indiceCorrecto
        val puntajeActualizado = if (esCorrecta) estadoActual.puntaje + 1 else estadoActual.puntaje
        _uiState.update {
            it.copy(
                respuestaSeleccionada = indiceOpcion,
                puntaje = puntajeActualizado
            )
        }
    }

    fun siguientePregunta(codigoEstudiante: String){
        val estadoActual = _uiState.value
        if (estadoActual.triviaTerminada) return
        val siguienteIndice = estadoActual.indiceActual + 1

        if(siguienteIndice < estadoActual.preguntas.size){
            _uiState.update {
                it.copy(
                    indiceActual = siguienteIndice,
                    respuestaSeleccionada = null
                )
            }
        }else{
            repositorio.agregarResultado(
                ResultadoTrivia(
                    codigoEstudiante = codigoEstudiante,
                    puntaje = estadoActual.puntaje,
                    totalPreguntas = estadoActual.preguntas.size
                )
            )
            viewModelScope.launch { repositorio.sincronizar() }
            _uiState.update {
                it.copy(
                    triviaTerminada = true
                )
            }
        }
    }

    fun reiniciarTrivia(){
        _uiState.update {
            it.copy(
                indiceActual = 0,
                puntaje = 0,
                respuestaSeleccionada = null,
                triviaTerminada = false
            )
        }
    }
}