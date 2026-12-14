package com.fabiancg.ejemplosfuncionesnativas.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.google.gson.Gson
import androidx.lifecycle.viewModelScope
import com.fabiancg.ejemplosfuncionesnativas.data.WikipediaClient
import com.fabiancg.ejemplosfuncionesnativas.data.WikipediaResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class WikipediaUiState(
    val cargando: Boolean = false,
    val resultado: WikipediaResponse? = null,
    val error: String? = null
)

class WikipediaViewModel(application: Application) : AndroidViewModel(application) {
    // Artículos ya consultados, para verlos sin conexión
    private val guardados = application.getSharedPreferences("wiki_cache", Context.MODE_PRIVATE)
    private val _uiState = MutableStateFlow(WikipediaUiState())
    val uiState: StateFlow<WikipediaUiState> = _uiState.asStateFlow()

    private var busqueda: Job? = null

    fun buscar(termino: String) {
        // Si había una búsqueda en curso, se cancela para que no pise a la nueva
        busqueda?.cancel()
        busqueda = viewModelScope.launch {
            _uiState.value = WikipediaUiState(cargando = true)
            try {
                val respuesta = WikipediaClient.servicio.obtenerDefinicion(termino.replace(" ", "_"))
                guardados.edit().putString(termino.lowercase(), Gson().toJson(respuesta)).apply()
                _uiState.value = WikipediaUiState(resultado = respuesta)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                val mensaje = if (e.code() == 404) {
                    "No se encontró un artículo para \"$termino\"."
                } else {
                    "Error del servidor (${e.code()})."
                }
                _uiState.value = WikipediaUiState(error = mensaje)
            } catch (e: Exception) {
                val json = guardados.getString(termino.lowercase(), null)
                _uiState.value = if (json != null) {
                    WikipediaUiState(resultado = Gson().fromJson(json, WikipediaResponse::class.java))
                } else {
                    WikipediaUiState(error = "Sin conexión y este término no está guardado.")
                }
            }
        }
    }
}
