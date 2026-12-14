package com.fabiancg.ejemplosfuncionesnativas.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fabiancg.ejemplosfuncionesnativas.viewmodel.AvisoConexion

// Barra pequeña al pie de la pantalla; no bloquea lo que hace el usuario
@Composable
fun AvisoConexionBarra(aviso: AvisoConexion) {
    val colores = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(16.dp),
        shape = MaterialTheme.shapes.medium,
        shadowElevation = 6.dp,
        color = if (aviso.enLinea) colores.primaryContainer else colores.errorContainer,
        contentColor = if (aviso.enLinea) colores.onPrimaryContainer else colores.onErrorContainer
    ) {
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(aviso.mensaje, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
