package com.something.mcpapplicationtest.util

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.UnknownHostException

object NetworkDiagnostics {

    private const val TAG = "NetworkDiagnostics"

    suspend fun checkDnsResolution(hostname: String): DnsResult = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Attempting DNS lookup for: $hostname")
            val addresses = InetAddress.getAllByName(hostname)
            val ipAddresses = addresses.map { it.hostAddress ?: "unknown" }
            Log.d(TAG, "DNS resolution successful for $hostname: $ipAddresses")
            DnsResult.Success(hostname, ipAddresses)
        } catch (e: UnknownHostException) {
            Log.e(TAG, "DNS resolution failed for $hostname: ${e.message}")
            DnsResult.Failure(hostname, "Unable to resolve host: ${e.message}")
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during DNS lookup: ${e.message}")
            DnsResult.Failure(hostname, "Error: ${e.message}")
        }
    }

    suspend fun checkCommonDns(): Map<String, DnsResult> = withContext(Dispatchers.IO) {
        mapOf(
            "Google DNS Test" to checkDnsResolution("google.com"),
            "Cloudflare DNS Test" to checkDnsResolution("cloudflare.com"),
            "Target Host" to checkDnsResolution("mcp.api.coingecko.com")
        )
    }

    sealed class DnsResult {
        data class Success(val hostname: String, val ipAddresses: List<String>) : DnsResult()
        data class Failure(val hostname: String, val error: String) : DnsResult()
    }
}
