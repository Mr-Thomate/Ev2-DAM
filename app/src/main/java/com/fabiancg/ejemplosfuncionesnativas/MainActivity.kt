package com.fabiancg.ejemplosfuncionesnativas

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fabiancg.ejemplosfuncionesnativas.data.DocumentoRepository
import com.fabiancg.ejemplosfuncionesnativas.ui.components.AvisoConexionBarra
import com.fabiancg.ejemplosfuncionesnativas.ui.navigation.AppNavegacion
import com.fabiancg.ejemplosfuncionesnativas.ui.screens.SplashScreen
import com.fabiancg.ejemplosfuncionesnativas.ui.theme.EjemplosFuncionesNativasTheme
import com.fabiancg.ejemplosfuncionesnativas.viewmodel.ConexionViewModel

class MainActivity : ComponentActivity() {

    // "by lazy": el repositorio se crea la primera vez que se usa y se reutiliza después.
    private val repositorio by lazy { DocumentoRepository.crear(applicationContext) }

    // Vigila la conexión y sincroniza los datos cuando vuelve internet
    private val conexionViewModel: ConexionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferencia = getSharedPreferences("ajuste_esfocar", Context.MODE_PRIVATE)
        setContent {
            val temaSistema = isSystemInDarkTheme()
            var modoOscuro by remember { mutableStateOf(preferencia.getBoolean("modo_oscuro", temaSistema)) }
            val aviso by conexionViewModel.aviso.collectAsStateWithLifecycle()
            // La bienvenida se muestra una sola vez; rememberSaveable evita repetirla al rotar la pantalla.
            var mostrarSplash by rememberSaveable { mutableStateOf(true) }

            EjemplosFuncionesNativasTheme(darkTheme = modoOscuro) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AppNavegacion(
                        repositorio = repositorio,
                        modoOscuro = modoOscuro,
                        onCambiarModoOscuro = { nuevoValor ->
                            modoOscuro = nuevoValor
                            preferencia.edit().putBoolean("modo_oscuro", nuevoValor).apply()
                        }
                    )
                    AnimatedVisibility(
                        visible = aviso != null,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        aviso?.let { AvisoConexionBarra(it) }
                    }

                    // Va encima de la app: mientras se anima, la app ya se está preparando debajo.
                    if (mostrarSplash) {
                        SplashScreen(onTerminar = { mostrarSplash = false })
                    }
                }
            }
        }
    }
}