package com.fabiancg.ejemplosfuncionesnativas

import com.fabiancg.ejemplosfuncionesnativas.util.SeguridadClave
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeguridadClaveTest {

    companion object {
        private const val CLAVE = "ClaveSegura123"
        private val guardada: String = SeguridadClave.proteger(CLAVE)
    }

    @Test
    fun claveCorrectaSeVerifica() {
        assertTrue(SeguridadClave.verificar(CLAVE, guardada))
    }

    @Test
    fun claveIncorrectaSeRechaza() {
        assertFalse(SeguridadClave.verificar("OtraClave456", guardada))
    }

    @Test
    fun claveEnMayusculasOMinusculasDistintasSeRechaza() {
        assertFalse(SeguridadClave.verificar(CLAVE.uppercase(), guardada))
    }

    @Test
    fun laMismaClaveGeneraHashesDistintosPorLaSalAleatoria() {
        val otra = SeguridadClave.proteger(CLAVE)

        assertNotEquals(guardada, otra)
        assertTrue(SeguridadClave.verificar(CLAVE, otra))
    }

    @Test
    fun elTextoGuardadoNoContieneLaClaveEnClaro() {
        assertFalse(guardada.contains(CLAVE))
    }

    @Test
    fun elFormatoGuardadoTieneCuatroPartesConAlgoritmoEIteraciones() {
        val partes = guardada.split(":")

        assertEquals(4, partes.size)
        assertEquals("pbkdf2-sha256", partes[0])
        assertEquals("600000", partes[1])
    }

    @Test
    fun siSeAlteraElHashGuardadoLaVerificacionFalla() {
        val partes = guardada.split(":")
        val hash = partes[3]
        val primero = if (hash[0] == 'A') 'B' else 'A'
        val hashAlterado = "$primero${hash.substring(1)}"
        val alterada = listOf(partes[0], partes[1], partes[2], hashAlterado).joinToString(":")

        assertFalse(SeguridadClave.verificar(CLAVE, alterada))
    }

    @Test
    fun formatosInvalidosSeRechazanSinFallar() {
        val invalidos = listOf(
            "",
            "texto-cualquiera",
            "pbkdf2-sha256:600000:soloTresPartes",
            "md5:600000:AAAA:BBBB",
            "pbkdf2-sha256:1000:AAAA:BBBB",
            "pbkdf2-sha256:600000:@@@:@@@",
            "pbkdf2-sha256:600000:AAAA:AAAA"
        )
        invalidos.forEach { texto ->
            assertFalse("Debió rechazar: \"$texto\"", SeguridadClave.verificar(CLAVE, texto))
        }
    }
}