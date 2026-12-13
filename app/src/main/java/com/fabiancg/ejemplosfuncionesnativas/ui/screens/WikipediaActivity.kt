package com.fabiancg.ejemplosfuncionesnativas.ui.screens

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fabiancg.ejemplosfuncionesnativas.ui.theme.EjemplosFuncionesNativasTheme
import com.fabiancg.ejemplosfuncionesnativas.viewmodel.WikipediaViewModel

class WikipediaActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Misma preferencia de modo oscuro que usa MainActivity
        val preferencia = getSharedPreferences("ajuste_esfocar", Context.MODE_PRIVATE)
        setContent {
            val modoOscuro = preferencia.getBoolean("modo_oscuro", isSystemInDarkTheme())
            EjemplosFuncionesNativasTheme(darkTheme = modoOscuro) {
                WikipediaScreen(onVolver = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WikipediaScreen(
    onVolver: () -> Unit,
    wikipediaViewModel: WikipediaViewModel = viewModel()
) {
    val contexto = LocalContext.current
    val estado by wikipediaViewModel.uiState.collectAsStateWithLifecycle()
    var consulta by rememberSaveable { mutableStateOf("") }
    var historial by remember { mutableStateOf(cargarHistorial(contexto)) }

    fun ejecutarBusqueda(texto: String) {
        val termino = texto.trim()
        if (termino.isEmpty()) return
        consulta = termino
        historial = guardarEnHistorial(contexto, termino)
        wikipediaViewModel.buscar(termino)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Consultar en Wikipedia") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Volver") } }
            )
        }
    ) { espacio ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(espacio)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = consulta,
                onValueChange = { consulta = it },
                label = { Text("Palabra clave") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { ejecutarBusqueda(consulta) },
                enabled = consulta.isNotBlank() && !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Buscar definición")
            }

            if (historial.isNotEmpty()) {
                Text("Últimas búsquedas:", style = MaterialTheme.typography.labelLarge)
                historial.forEach { termino ->
                    AssistChip(
                        onClick = { ejecutarBusqueda(termino) },
                        label = { Text(termino) }
                    )
                }
            }

            if (estado.cargando) {
                CircularProgressIndicator()
            }

            estado.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            estado.resultado?.let { articulo ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(articulo.title ?: "", style = MaterialTheme.typography.titleLarge)
                        articulo.description?.let {
                            Text(it, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(articulo.extract ?: "Sin descripción disponible.")
                        Text("Fuente: Wikipedia", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

private fun cargarHistorial(contexto: Context): List<String> {
    val preferencia = contexto.getSharedPreferences("wiki_prefs", Context.MODE_PRIVATE)
    val texto = preferencia.getString("ultimas_busquedas", "") ?: ""
    return if (texto.isBlank()) emptyList() else texto.split("||")
}

private fun guardarEnHistorial(contexto: Context, nuevo: String): List<String> {
    // El nuevo va primero, sin repetidos, y se guardan solo 3
    val anteriores = cargarHistorial(contexto).filter { !it.equals(nuevo, ignoreCase = true) }
    val lista = (listOf(nuevo) + anteriores).take(3)
    contexto.getSharedPreferences("wiki_prefs", Context.MODE_PRIVATE)
        .edit()
        .putString("ultimas_busquedas", lista.joinToString("||"))
        .apply()
    return lista
}
