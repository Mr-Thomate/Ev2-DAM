package com.fabiancg.ejemplosfuncionesnativas.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

data class Registro(val nombre: String, val codigo: String, val clave: String)
data class Login(val codigo: String, val clave: String)
data class Sesion(val token: String)
data class Edicion(val nombre: String, val codigo: String)
data class UsuarioRemoto(val nombre: String, val codigo: String, val tipoUsuario: String)

interface UsuarioApiService {
    @POST("api/usuarios")
    suspend fun registrar(@Body datos: Registro): Response<UsuarioRemoto>

    @POST("api/usuarios/login")
    suspend fun login(@Body datos: Login): Sesion

    @PUT("api/usuarios/yo")
    suspend fun editar(@Header("X-TOKEN") token: String, @Body datos: Edicion): Response<UsuarioRemoto>

    @GET("api/usuarios/yo")
    suspend fun yo(@Header("X-TOKEN") token: String): UsuarioRemoto
}

object UsuarioNube {
    private val api: UsuarioApiService by lazy {
        Retrofit.Builder()
            .baseUrl(RetrofitClient.API_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UsuarioApiService::class.java)
    }

    // Token de la sesión en la nube; se obtiene al registrar o recuperar la cuenta
    private var token: String? = null

    // No hace esperar a la pantalla. Si ya existe (409) o no hay internet, no pasa nada
    fun registrarEnSegundoPlano(nombre: String, codigo: String, clave: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                api.registrar(Registro(nombre, codigo, clave))
                token = api.login(Login(codigo, clave)).token
            } catch (e: Exception) {
                // Se reintenta en el próximo inicio de sesión
            }
        }
    }

    // Si no hay sesión en la nube todavía, el cambio no se envía
    fun editarEnSegundoPlano(nombre: String, codigo: String) {
        val sesion = token ?: return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                api.editar(sesion, Edicion(nombre, codigo))
            } catch (e: Exception) {
                // Sin internet: queda solo en el teléfono
            }
        }
    }

    // Para entrar desde un teléfono donde el usuario aún no existe
    suspend fun recuperar(codigo: String, clave: String): UsuarioRemoto? {
        return try {
            token = api.login(Login(codigo, clave)).token
            api.yo(token!!)
        } catch (e: Exception) {
            null
        }
    }
}
