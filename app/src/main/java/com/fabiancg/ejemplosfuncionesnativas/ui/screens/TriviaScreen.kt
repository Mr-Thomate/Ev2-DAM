package com.fabiancg.ejemplosfuncionesnativas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fabiancg.ejemplosfuncionesnativas.viewmodel.TriviaViewModel

@Composable
fun TriviaScreen(
    codigoEstudiante: String,
    triviaViewModel: TriviaViewModel = viewModel(),
    onVolver: () -> Unit = {}
){
    val estado by triviaViewModel.uiState.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ){
        when{
            estado.cargando -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ){
                    Column(horizontalAlignment = Alignment.CenterHorizontally){
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Cargando preguntas ESFOCAR...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

        estado.error != null -> {
            Box(
                modifier = Modifier.fillMaxSize()
                .padding(24.dp),
                contentAlignment = Alignment.Center
            ){
                Column(horizontalAlignment = Alignment.CenterHorizontally){
                    Text(
                        "ups! Algo ha fallado.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = estado.error?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = triviaViewModel::cargarPreguntas){
                        Text("Reintentar")
                    }
                }
            }
        }
        estado.triviaTerminada -> {
            Box(
                modifier = Modifier.fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ){
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(4.dp)

                ){
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ){
                        Text(
                            text = "!Ensayo Completado!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Puntaje Final:",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${estado.puntaje}/${estado.preguntas.size}",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {triviaViewModel.reiniciarTrivia()},
                            modifier = Modifier.fillMaxWidth()
                        ){
                            Text("Volver a practicar")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onVolver,
                            modifier = Modifier.fillMaxWidth()
                        ){
                            Text("Volver al inicio")
                        }
                    }


                }
            }
        }
            estado.preguntas.isNotEmpty() -> {
                val preguntaActual = estado.preguntas[estado.indiceActual]
                val yaRespondio = estado.respuestaSeleccionada != null
                val progreso = (estado.indiceActual + 1).toFloat() / estado.preguntas.size.toFloat()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pregunta ${estado.indiceActual + 1}/${estado.preguntas.size}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Puntaje: ${estado.puntaje}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progreso },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = preguntaActual.categoria.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = preguntaActual.pregunta,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Botones de las 4 alternativas (adentro del Column)
                    preguntaActual.opciones.forEachIndexed { indice, textoOpcion ->
                        val colorFondo = when {
                            !yaRespondio -> MaterialTheme.colorScheme.primary
                            indice == preguntaActual.indiceCorrecto -> Color(0xFF2E7D32)
                            indice == estado.respuestaSeleccionada -> Color(0xFFC62828)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }

                        val colorTexto = when {
                            !yaRespondio -> MaterialTheme.colorScheme.onPrimary
                            indice == preguntaActual.indiceCorrecto || indice == estado.respuestaSeleccionada -> Color.White
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Button(
                            onClick = { triviaViewModel.seleccionarRespuesta(indice) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorFondo,
                                contentColor = colorTexto
                            )
                        ) {
                            Text(
                                text = textoOpcion,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                textAlign = TextAlign.Start,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    // Botón para avanzar una vez que respondió
                    if (yaRespondio) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { triviaViewModel.siguientePregunta(codigoEstudiante) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            val textoBoton = if (estado.indiceActual + 1 < estado.preguntas.size) {
                                "Siguiente pregunta"
                            } else {
                                "Ver resultado final"
                            }
                            Text(
                                text = textoBoton,
                                modifier = Modifier.padding(vertical = 6.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}