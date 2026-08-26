package com.elevatebharat.motorlink

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket

class NetworkMonitor(private val context: Context) {

    enum class NetworkStatus {
        WIFI_DISCONNECTED,
        HOST_UNREACHABLE,
        AVAILABLE
    }

    fun isWifiConnected(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    suspend fun checkHostReachability(host: String = "motorcontroller.local", port: Int = 80, timeout: Int = 2000): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host, port), timeout)
                    true
                }
            } catch (e: IOException) {
                false
            }
        }
    }

    suspend fun getFullStatus(): NetworkStatus {
        if (!isWifiConnected()) return NetworkStatus.WIFI_DISCONNECTED
        return if (checkHostReachability()) NetworkStatus.AVAILABLE else NetworkStatus.HOST_UNREACHABLE
    }
}
