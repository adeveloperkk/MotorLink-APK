package com.elevatebharat.motorlink

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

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

    suspend fun checkHostReachability(urlString: String = "http://motorcontroller.local/", timeout: Int = 2500): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = timeout
                connection.readTimeout = timeout
                connection.requestMethod = "GET"
                connection.connect()
                val responseCode = connection.responseCode
                connection.disconnect()
                responseCode in 200..399
            } catch (e: Exception) {
                false
            }
        }
    }

    suspend fun getFullStatus(): NetworkStatus {
        if (!isWifiConnected()) return NetworkStatus.WIFI_DISCONNECTED
        return if (checkHostReachability()) NetworkStatus.AVAILABLE else NetworkStatus.HOST_UNREACHABLE
    }
}
