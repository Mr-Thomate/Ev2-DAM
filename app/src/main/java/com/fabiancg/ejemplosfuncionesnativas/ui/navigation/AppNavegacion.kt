package com.fabiancg.ejemplosfuncionesnativas.ui.navigation

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fabiancg.ejemplosfuncionesnativas.data.AppDatabase
import com.fabiancg.ejemplosfuncionesnativas.data.DocumentoRepository
import com.fabiancg.ejemplosfuncionesnativas.data.UsuarioRepository
import com.fabiancg.ejemplosfuncionesnativas.ui.screens.DocumentosScreen
import com.fabiancg.ejemplosfuncionesnativas.ui.screens.LoginScreen
import com.fabiancg.ejemplosfuncionesnativas.ui.screens.PerfilScreen
import com.fabiancg.ejemplosfuncionesnativas.viewmodel.DocumentosViewModel
import com.fabiancg.ejemplosfuncionesnativas.viewmodel.SesionViewModel
import com.fabiancg.ejemplosfuncionesnativas.ui.screens.TriviaScreen
import com.fabiancg.ejemplosfuncionesnativas.ui.screens.WikipediaActivity

@Composable
fun AppNavegacion(repositorio: DocumentoRepository, modoOscuro: Boolean, onCambiarModoOscuro: (Boolean) -> Unit) {
    val contexto = LocalContext.current.applicationContext
    // Para abrir otra Activity se usa el contexto de la pantalla, no el de la aplicación
    val actividad = LocalContext.current

    val usuarios = remember(contexto) {
        UsuarioRepository(
            AppDatabase.obtener(contexto).usuarioDao()
        )
    }

    val sesion: SesionViewModel = viewModel(
        factory = SesionViewModel.Factory(usuarios)
    )

    val estado by sesion.estado.collectAsStateWithLifecycle()
    val usuario = estado.usuario

    if (usuario == null) {
        var esRegistro by rememberSaveable {
            mutableStateOf(false)
        }

        BackHandler(
            enabled = esRegistro || estado.ocupado
        ) {
            if (!estado.ocupado) {
                esRegistro = false
                sesion.limpiarMensajes()
            }
        }

        LoginScreen(
            onIniciarSesion = sesion::iniciarSesion,
            cargando = estado.ocupado,
            mensajeError = estado.error,
            esRegistro = esRegistro,
            onRegistrar = sesion::registrar,
            onCambiarModo = {
                esRegistro = !esRegistro
                sesion.limpiarMensajes()
            },
            onLimpiarError = sesion::limpiarMensajes
        )
    } else {
        // Las pantallas privadas requieren una sesión válida.
        key(usuario.id) {
            val navController = rememberNavController()

            val salir: () -> Unit = {
                navController.popBackStack(
                    "inicio",
                    inclusive = true
                )
                sesion.cerrarSesion()
            }

            // Vuelve a la pantalla de inicio sin cerrar la sesión.
            // El botón de retroceso del teléfono hace lo mismo por defecto con el NavHost.
            val volver: () -> Unit = {
                navController.popBackStack("inicio", inclusive = false)
            }

            NavHost(
                navController = navController,
                startDestination = "inicio"
            ) {
                composable("inicio") {
                    PerfilScreen(
                        usuario = usuario,
                        cargando = estado.ocupado,
                        error = estado.error,
                        mensaje = estado.mensaje,
                        modoOscuro = modoOscuro,
                        onCambiarModoOscuro = onCambiarModoOscuro,
                        onGuardar = sesion::editarPerfil,
                        onDocumentos = {
                            navController.navigate("documentos") {
                                launchSingleTop = true
                            }
                        },
                        onTrivia = {
                            navController.navigate("trivia") {
                                launchSingleTop = true
                            }
                        },
                        onWikipedia = {
                            actividad.startActivity(Intent(actividad, WikipediaActivity::class.java))
                        },
                        onCerrarSesion = salir,
                        onLimpiarMensajes = sesion::limpiarMensajes
                    )
                }

                composable("documentos") {
                    val documentos: DocumentosViewModel = viewModel(
                        key = "documentos_${usuario.id}",
                        factory = DocumentosViewModel.Factory(
                            repositorio,
                            usuario.id
                        )
                    )

                    DocumentosScreen(
                        viewModel = documentos,
                        onVolver = volver
                    )
                }
                composable("trivia") {
                    TriviaScreen(
                        codigoEstudiante = usuario.codigo,
                        onVolver = volver
                    )
                }
            }
        }
    }
}