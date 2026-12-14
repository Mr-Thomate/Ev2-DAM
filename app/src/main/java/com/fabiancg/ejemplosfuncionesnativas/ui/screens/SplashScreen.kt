package com.fabiancg.ejemplosfuncionesnativas.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onTerminar: () -> Unit) {
    val escalaPunto = remember { Animatable(0f) }
    val onda1 = remember { Animatable(0f) }
    val onda2 = remember { Animatable(0f) }
    val titulo = remember { Animatable(0f) }
    val subtitulo = remember { Animatable(0f) }
    val salida = remember { Animatable(1f) }

    val alTerminar by rememberUpdatedState(onTerminar)

    LaunchedEffect(Unit) {
        coroutineScope {
            launch {
                escalaPunto.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            launch {
                delay(450)
                onda1.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
            }
            launch {
                delay(650)
                onda2.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
            }
            launch {
                delay(500)
                titulo.animateTo(1f, tween(durationMillis = 600))
            }
            launch {
                delay(850)
                subtitulo.animateTo(1f, tween(durationMillis = 600))
            }
        }
        delay(400) // pequeña pausa para que se alcance a leer
        salida.animateTo(0f, tween(durationMillis = 300))
        alTerminar()
    }

    val colorFondo = MaterialTheme.colorScheme.background
    val colorPunto = MaterialTheme.colorScheme.primary
    val colorOnda = MaterialTheme.colorScheme.tertiary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {}
            .graphicsLayer { alpha = salida.value }
            .background(colorFondo),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(200.dp)) {
            val radioBase = 28.dp.toPx()
            dibujarOnda(onda1.value, colorOnda, radioBase)
            dibujarOnda(onda2.value, colorOnda, radioBase)
            drawCircle(
                color = colorPunto,
                radius = radioBase * escalaPunto.value
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Punto Verde",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = colorPunto,
            modifier = Modifier.graphicsLayer {
                alpha = titulo.value
                translationY = (1f - titulo.value) * 24.dp.toPx()
            }
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Estudio y autoevaluación para estudiantes en formación",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = 48.dp)
                .graphicsLayer {
                    alpha = subtitulo.value
                    translationY = (1f - subtitulo.value) * 16.dp.toPx()
                }
        )
    }
}

private fun DrawScope.dibujarOnda(progreso: Float, color: Color, radioBase: Float) {
    if (progreso <= 0f || progreso >= 1f) return
    drawCircle(
        color = color,
        radius = radioBase * (1f + 2.2f * progreso),
        alpha = 0.55f * (1f - progreso),
        style = Stroke(width = 3.dp.toPx())
    )
}