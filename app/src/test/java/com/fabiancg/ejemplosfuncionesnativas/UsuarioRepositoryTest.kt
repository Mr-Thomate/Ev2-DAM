package com.fabiancg.ejemplosfuncionesnativas

import com.fabiancg.ejemplosfuncionesnativas.data.Usuario
import com.fabiancg.ejemplosfuncionesnativas.data.UsuarioDao
import com.fabiancg.ejemplosfuncionesnativas.data.UsuarioRepository
import com.fabiancg.ejemplosfuncionesnativas.util.SeguridadClave
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UsuarioRepositoryTest {

    companion object {
        private const val CLAVE = "ClaveSegura1"

        private val CLAVE_PROTEGIDA: String = SeguridadClave.proteger(CLAVE)
    }

    private lateinit var dao: UsuarioDaoFalso
    private lateinit var repositorio: UsuarioRepository

    @Before
    fun preparar() {
        dao = UsuarioDaoFalso()
        repositorio = UsuarioRepository(dao)
    }

    private fun prueba(bloque: suspend () -> Unit) = runBlocking { bloque() }

    private suspend fun assertRechaza(textoEsperado: String, accion: suspend () -> Unit) {
        val mensaje = mensajeDeError(accion)
        assertTrue(
            "El mensaje \"$mensaje\" debería contener \"$textoEsperado\"",
            mensaje.contains(textoEsperado)
        )
    }

    private suspend fun mensajeDeError(accion: suspend () -> Unit): String {
        try {
            accion()
        } catch (e: IllegalArgumentException) {
            return e.message.orEmpty()
        }
        throw AssertionError("Se esperaba una IllegalArgumentException y no ocurrió")
    }

    private suspend fun usuarioExistente(
        nombre: String = "Ana Pérez",
        codigo: String = "EST-001"
    ): Usuario {
        val id = dao.insertar(Usuario(nombre = nombre, codigo = codigo, claveProtegida = CLAVE_PROTEGIDA))
        return dao.buscarPorId(id)!!
    }

    @Test
    fun registrarRechazaNombresMuyCortosOMuyLargos() = prueba {
        assertRechaza("nombre") { repositorio.registrar("A", "EST-001", CLAVE, CLAVE) }
        assertRechaza("nombre") { repositorio.registrar("   ", "EST-001", CLAVE, CLAVE) }
        assertRechaza("nombre") { repositorio.registrar("A".repeat(61), "EST-001", CLAVE, CLAVE) }
    }

    @Test
    fun registrarRechazaCodigosInvalidos() = prueba {
        assertRechaza("código") { repositorio.registrar("Ana Pérez", "AB", CLAVE, CLAVE) }          // muy corto
        assertRechaza("código") { repositorio.registrar("Ana Pérez", "AB CD", CLAVE, CLAVE) }       // con espacio
        assertRechaza("código") { repositorio.registrar("Ana Pérez", "AB#12", CLAVE, CLAVE) }       // símbolo
        assertRechaza("código") { repositorio.registrar("Ana Pérez", "A".repeat(31), CLAVE, CLAVE) } // muy largo
    }

    @Test
    fun registrarRechazaContrasenasCortasOEnBlanco() = prueba {
        assertRechaza("contraseña") { repositorio.registrar("Ana Pérez", "EST-001", "1234567", "1234567") }
        assertRechaza("contraseña") { repositorio.registrar("Ana Pérez", "EST-001", "        ", "        ") }
        assertRechaza("contraseña") { repositorio.registrar("Ana Pérez", "EST-001", "a".repeat(129), "a".repeat(129)) }
    }

    @Test
    fun registrarRechazaCuandoLasContrasenasNoCoinciden() = prueba {
        assertRechaza("no coinciden") { repositorio.registrar("Ana Pérez", "EST-001", CLAVE, "ClaveDistinta1") }
    }

    @Test
    fun registrarRechazaUnCodigoYaRegistradoSinImportarMayusculas() = prueba {
        usuarioExistente(codigo = "EST-001")

        assertRechaza("ya está registrado") { repositorio.registrar("Otra Persona", "est-001", CLAVE, CLAVE) }
    }

    @Test
    fun siElRegistroFallaNoSeGuardaNada() = prueba {
        mensajeDeError { repositorio.registrar("A", "EST-001", CLAVE, CLAVE) }

        assertNull(dao.buscarPorCodigo("EST-001"))
    }


    @Test
    fun iniciarSesionRechazaUnaContrasenaIncorrecta() = prueba {
        usuarioExistente()

        assertRechaza("Código o contraseña incorrectos") { repositorio.iniciarSesion("EST-001", "ClaveEquivocada1") }
    }

    @Test
    fun iniciarSesionExigeCodigoYContrasena() = prueba {
        assertRechaza("Completa el código y la contraseña") { repositorio.iniciarSesion("", CLAVE) }
        assertRechaza("Completa el código y la contraseña") { repositorio.iniciarSesion("EST-001", "") }
        assertRechaza("Completa el código y la contraseña") { repositorio.iniciarSesion("   ", "   ") }
    }

    @Test
    fun iniciarSesionRechazaContrasenasDeMasDe128Caracteres() = prueba {
        usuarioExistente()

        assertRechaza("Código o contraseña incorrectos") { repositorio.iniciarSesion("EST-001", "a".repeat(129)) }
    }

    @Test
    fun unUsuarioSinContrasenaGuardadaNoPuedeIniciarSesion() = prueba {
        dao.insertar(Usuario(nombre = "Perfil de prueba", codigo = "DEMO-001"))

        assertRechaza("Código o contraseña incorrectos") { repositorio.iniciarSesion("DEMO-001", CLAVE) }
    }


    @Test
    fun editarPerfilRechazaDatosInvalidos() = prueba {
        val existente = usuarioExistente()

        assertRechaza("nombre") { repositorio.editarPerfil(existente.id, "A", "EST-001") }
        assertRechaza("código") { repositorio.editarPerfil(existente.id, "Ana Pérez", "AB") }
    }

    @Test
    fun editarPerfilDeUnUsuarioInexistenteFalla() = prueba {
        assertRechaza("No se encontró el usuario") { repositorio.editarPerfil(999L, "Ana Pérez", "EST-001") }
    }

    @Test
    fun editarPerfilActualizaNombreYCodigoYNoDevuelveElHash() = prueba {
        val existente = usuarioExistente()

        val editado = repositorio.editarPerfil(existente.id, "  Ana María Pérez ", "est-777")

        assertEquals("Ana María Pérez", editado.nombre)
        assertEquals("EST-777", editado.codigo)
        assertNull(editado.claveProtegida)
        assertNotNull(dao.buscarPorId(existente.id)?.claveProtegida)
    }
}

private class UsuarioDaoFalso : UsuarioDao {

    private val almacen = linkedMapOf<Long, Usuario>()
    private var siguienteId = 1L

    override fun observarTodos(): Flow<List<Usuario>> =
        flowOf(almacen.values.sortedBy { it.nombre })

    override suspend fun buscarPorId(id: Long): Usuario? = almacen[id]

    override suspend fun insertar(usuario: Usuario): Long {
        val id = siguienteId++
        almacen[id] = usuario.copy(id = id)
        return id
    }

    override suspend fun buscarPorCodigo(codigo: String): Usuario? =
        almacen.values.firstOrNull { it.codigo == codigo }

    override suspend fun actualizarNombre(id: Long, nombre: String): Int {
        val actual = almacen[id] ?: return 0
        almacen[id] = actual.copy(nombre = nombre)
        return 1
    }

    override suspend fun actualizarPerfil(id: Long, nombre: String, codigo: String): Int {
        val actual = almacen[id] ?: return 0
        almacen[id] = actual.copy(nombre = nombre, codigo = codigo)
        return 1
    }
}