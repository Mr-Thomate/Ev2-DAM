package com.fabiancg.ejemplosfuncionesnativas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fabiancg.ejemplosfuncionesnativas.data.ConexionMonitor
import com.fabiancg.ejemplosfuncionesnativas.data.TriviaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AvisoConexion(val enLinea: Boolean, val mensaje: String)

class ConexionViewModel(application: Application) : AndroidViewModel(application) {
    private val monitor = ConexionMonitor(application)
    private val repositorio = TriviaRepository(application)

    private var cierreAutomatico: Job? = null

    private val _aviso = MutableStateFlow<AvisoConexion?>(null)
    val aviso: StateFlow<AvisoConexion?> = _aviso.asStateFlow()

    init {
        viewModelScope.launch {
            monitor.enLinea.collect { enLinea ->
                if (enLinea) {
                    mostrarAviso(true, "Modo con conexión: sincronizando tus datos")
                    // Sube los resultados pendientes y descarga las preguntas actualizadas
                    repositorio.sincronizar()
                } else {
                    mostrarAviso(false, "Modo sin conexión: tus datos se guardan en el teléfono")
                }
            }
        }
    }

    // El aviso se muestra unos segundos y se cierra solo
    private fun mostrarAviso(enLinea: Boolean, mensaje: String) {
        _aviso.value = AvisoConexion(enLinea, mensaje)
        cierreAutomatico?.cancel()
        cierreAutomatico = viewModelScope.launch {
            delay(4000)
            _aviso.value = null
        }
    }

    override fun onCleared() {
        monitor.detener()
    }
}
