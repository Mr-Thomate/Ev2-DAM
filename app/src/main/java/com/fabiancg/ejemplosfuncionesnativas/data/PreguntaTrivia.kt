package com.fabiancg.ejemplosfuncionesnativas.data

data class PreguntaTrivia(
    val id: Long,
    val categoria: String,
    val pregunta: String,
    val opciones: List<String>,
    val indiceCorrecto: Int
)
