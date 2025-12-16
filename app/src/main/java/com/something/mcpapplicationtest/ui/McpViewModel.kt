package com.something.mcpapplicationtest.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.something.mcpapplicationtest.client.McpClientManager
import com.something.mcpapplicationtest.data.McpConnectionState
import com.something.mcpapplicationtest.data.TransportType
import com.something.mcpapplicationtest.data.UiState
import com.something.mcpapplicationtest.util.NetworkDiagnostics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URL

class McpViewModel : ViewModel() {

    private val mcpClientManager = McpClientManager()

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun updateUrl(url: String) {
        _uiState.update { it.copy(url = url, errorMessage = null) }
    }

    fun updateTransport(transport: TransportType) {
        _uiState.update { it.copy(transport = transport, errorMessage = null) }
    }

    fun connect() {
        val currentState = _uiState.value
        if (currentState.url.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = "URL cannot be empty",
                    connectionState = McpConnectionState.Error("URL cannot be empty")
                )
            }
            return
        }

        viewModelScope.launch {
            try {
                _uiState.update {
                    it.copy(
                        connectionState = McpConnectionState.Connecting,
                        errorMessage = null
                    )
                }

                // Perform DNS diagnostics before connecting
                val hostname = try {
                    URL(currentState.url).host
                } catch (e: Exception) {
                    Log.e("McpViewModel", "Invalid URL format: ${currentState.url}")
                    throw IllegalArgumentException("Invalid URL format")
                }

                val dnsResult = NetworkDiagnostics.checkDnsResolution(hostname)
                when (dnsResult) {
                    is NetworkDiagnostics.DnsResult.Failure -> {
                        throw Exception("DNS Resolution Failed: ${dnsResult.error}. Check your network settings.")
                    }
                    is NetworkDiagnostics.DnsResult.Success -> {
                        Log.d("McpViewModel", "DNS resolved: ${dnsResult.ipAddresses}")
                    }
                }

                mcpClientManager.connect(currentState.url, currentState.transport)

                val tools = mcpClientManager.listTools()

                _uiState.update {
                    it.copy(
                        connectionState = McpConnectionState.Connected,
                        tools = tools,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                val errorMsg = when {
                    e.message?.contains("SocketTimeoutException", ignoreCase = true) == true ->
                        "Connection timeout. Server not responding. Try a different endpoint or check if the server requires authentication."
                    e.message?.contains("timeout", ignoreCase = true) == true ->
                        "Request timeout. Server is too slow. Try a different endpoint."
                    e.message?.contains("404", ignoreCase = true) == true ->
                        "Endpoint not found (404). Verify the URL path is correct."
                    e.message?.contains("401", ignoreCase = true) == true ||
                    e.message?.contains("403", ignoreCase = true) == true ->
                        "Authentication required. This endpoint needs API keys."
                    else -> e.message ?: "Unknown connection error"
                }
                Log.e("McpViewModel", "Connection failed: $errorMsg", e)
                _uiState.update {
                    it.copy(
                        connectionState = McpConnectionState.Disconnected,
                        tools = emptyList(),
                        errorMessage = errorMsg
                    )
                }
                mcpClientManager.disconnect()
            }
        }
    }

    fun disconnect() {
        viewModelScope.launch {
            try {
                mcpClientManager.disconnect()
            } catch (e: Exception) {
                // Log error but continue with state reset
            } finally {
                _uiState.update {
                    it.copy(
                        connectionState = McpConnectionState.Disconnected,
                        tools = emptyList(),
                        errorMessage = null
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            mcpClientManager.disconnect()
        }
    }
}
