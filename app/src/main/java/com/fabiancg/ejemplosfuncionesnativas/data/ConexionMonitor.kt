package com.fabiancg.ejemplosfuncionesnativas.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Le pregunta a Android si hay internet y avisa cuando cambia
class ConexionMonitor(context: Context) {
    private val manager = context.getSystemService(ConnectivityManager::class.java)

    private val _enLinea = MutableStateFlow(hayInternetAhora())
    val enLinea: StateFlow<Boolean> = _enLinea.asStateFlow()

    private val aviso = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _enLinea.value = true
        }

        override fun onLost(network: Network) {
            _enLinea.value = false
        }
    }

    init {
        manager.registerDefaultNetworkCallback(aviso)
    }

    private fun hayInternetAhora(): Boolean {
        val capacidades = manager.getNetworkCapabilities(manager.activeNetwork)
        return capacidades?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }

    fun detener() {
        manager.unregisterNetworkCallback(aviso)
    }
}
