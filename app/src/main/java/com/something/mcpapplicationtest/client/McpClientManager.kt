package com.something.mcpapplicationtest.client

import android.util.Log
import com.something.mcpapplicationtest.data.TransportType
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.sse.SSE
import io.ktor.serialization.kotlinx.json.json
import io.modelcontextprotocol.kotlin.sdk.client.Client
import io.modelcontextprotocol.kotlin.sdk.client.SseClientTransport
import io.modelcontextprotocol.kotlin.sdk.client.StreamableHttpClientTransport
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.Tool
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

class McpClientManager {

    private var client: Client? = null
    private var httpClient: HttpClient? = null

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    suspend fun connect(url: String, transportType: TransportType) {
        if (_isConnected.value) {
            throw IllegalStateException("Already connected to MCP server")
        }

        if (url.isBlank()) {
            throw IllegalArgumentException("URL cannot be empty")
        }

        httpClient = HttpClient(OkHttp) {
            install(SSE)
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        Log.d("McpClient", message)
                    }
                }
                level = LogLevel.INFO
            }

            engine {
                config {
                    followRedirects(true)
                    connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    callTimeout(90, java.util.concurrent.TimeUnit.SECONDS)
                }
            }
        }

        client = Client(
            clientInfo = Implementation(
                name = "McpAndroidClient",
                version = "1.0.0"
            )
        )

        val transport = when (transportType) {
            TransportType.HTTP -> StreamableHttpClientTransport(httpClient!!, url)
            TransportType.SSE -> SseClientTransport(httpClient!!, url)
        }

        client?.connect(transport)
        _isConnected.value = true
    }

    suspend fun listTools(): List<Tool> {
        val currentClient = client ?: throw IllegalStateException("Not connected to MCP server")

        return try {
            currentClient.listTools().tools
        } catch (e: Exception) {
            throw Exception("Failed to retrieve tools: ${e.message}", e)
        }
    }

    suspend fun disconnect() {
        try {
            client?.close()
            httpClient?.close()
        } finally {
            client = null
            httpClient = null
            _isConnected.value = false
        }
    }

    fun getConnectionState(): Boolean = _isConnected.value
}
