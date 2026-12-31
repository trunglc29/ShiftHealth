package com.shifthealth.app.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

object NetworkUtils {

    /**
     * Returns true when BOTH Wi-Fi and Cellular (4G/5G) transports are inactive / turned off
     * (e.g., Wi-Fi and mobile data disabled, or Airplane Mode enabled).
     * Uses only the normal ACCESS_NETWORK_STATE permission with zero battery overhead.
     */
    fun isCompletelyOffline(context: Context): Boolean {
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val activeNetwork = cm.activeNetwork ?: return true
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return true
        val hasWifi = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        val hasCellular = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        return !hasWifi && !hasCellular
    }
}
