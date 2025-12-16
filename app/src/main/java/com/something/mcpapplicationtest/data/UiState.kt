package com.something.mcpapplicationtest.data

import io.modelcontextprotocol.kotlin.sdk.types.Tool

data class UiState(
    val url: String = "",
    val transport: TransportType = TransportType.SSE,
    val connectionState: McpConnectionState = McpConnectionState.Disconnected,
    val tools: List<Tool> = emptyList(),
    val errorMessage: String? = null
) {
    val isConnected: Boolean
        get() = connectionState is McpConnectionState.Connected

    val isConnecting: Boolean
        get() = connectionState is McpConnectionState.Connecting

    val canConnect: Boolean
        get() = url.isNotBlank() && connectionState is McpConnectionState.Disconnected
}
