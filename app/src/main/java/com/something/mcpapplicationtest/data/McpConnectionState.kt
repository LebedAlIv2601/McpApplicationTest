package com.something.mcpapplicationtest.data

sealed class McpConnectionState {
    data object Disconnected : McpConnectionState()
    data object Connecting : McpConnectionState()
    data object Connected : McpConnectionState()
    data class Error(val message: String) : McpConnectionState()
}
