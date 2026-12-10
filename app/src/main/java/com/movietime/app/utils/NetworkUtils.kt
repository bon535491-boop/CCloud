package com.movietime.app.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * Small connectivity helpers used to decide whether a load failure is
 * really an offline / network problem, so the app can show the designed
 * offline page instead of a blank screen or a raw technical error.
 */
object NetworkUtils {

    /** True when the device has an active network with internet capability. */
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            return false
        }
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    /**
     * True when a load-failure message looks like a network problem.
     * Repositories wrap the root cause in their own message
     * ("Error fetching movies: Unable to resolve host ..."), so the
     * check works on the message text instead of the exception type.
     */
    fun isNetworkFailure(message: String?): Boolean {
        if (message.isNullOrBlank()) return false
        val text = message.lowercase()
        return NETWORK_FAILURE_HINTS.any { text.contains(it) }
    }

    private val NETWORK_FAILURE_HINTS = listOf(
        "unable to resolve host",
        "failed to connect",
        "connection refused",
        "connection reset",
        "connection abort",
        "network is unreachable",
        "no address associated",
        "unknownhostexception",
        "ioexception",
        "socketexception",
        "sockettimeoutexception",
        "timeout",
        "timed out",
        "econnrefused",
        "ehostunreach",
        "enetunreach",
        "broken pipe",
        "ssl",
        "certificate"
    )
}
