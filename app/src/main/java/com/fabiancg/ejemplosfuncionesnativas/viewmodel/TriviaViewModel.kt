package com.fabiancg.ejemplosfuncionesnativas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fabiancg.ejemplosfuncionesnativas.data.PreguntaTrivia
import com.fabiancg.ejemplosfuncionesnativas.data.RetrofitClient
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

class TriviaViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TriviaUiState())
    val uiState: StateFlow<TriviaUiState> = _uiState.asStateFlow()

    init {
        cargarPreguntas()
    }

    fun cargarPreguntas(){
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val preguntas = RetrofitClient.triviaApiService.obtenerTrivias()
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
                        error = "No se pudo conectar con el servidor: ${e.localizedMessage ?: "Error de red"}"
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

    fun siguientePregunta(){
        val estadoActual = _uiState.value
        val siguienteIndice = estadoActual.indiceActual + 1

        if(siguienteIndice < estadoActual.preguntas.size){
            _uiState.update {
                it.copy(
                    indiceActual = siguienteIndice,
                    respuestaSeleccionada = null
                )
            }
        }else{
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