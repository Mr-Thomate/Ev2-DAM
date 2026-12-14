package com.fabiancg.ejemplosfuncionesnativas

import com.fabiancg.ejemplosfuncionesnativas.util.formatearFecha
import com.fabiancg.ejemplosfuncionesnativas.util.formatearTamano
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatoLimitesTest {
    @Test
    fun elLimiteEntreBytesYKilobytesEs1024() {
        assertEquals("1023 B", formatearTamano(1023))
        assertEquals("1,0 KB", formatearTamano(1024))
    }

    @Test
    fun elLimiteEntreKilobytesYMegabytesEsUnMegabyte() {
        assertEquals("1023,9 KB", formatearTamano(1024L * 1024L - 1))
        assertEquals("1,0 MB", formatearTamano(1024L * 1024L))
    }

    @Test
    fun elMaximoPermitidoPorDocumentoSeMuestraEnMegabytes() {
        assertEquals("300,0 MB", formatearTamano(300L * 1024 * 1024))
    }

    @Test
    fun laFechaSeMuestraComoDiaMesAnioHoraMinutos() {
        val texto = formatearFecha(0L)

        assertTrue("Formato inesperado: $texto", Regex("""\d{2}/\d{2}/\d{4} \d{2}:\d{2}""").matches(texto))
    }
}
