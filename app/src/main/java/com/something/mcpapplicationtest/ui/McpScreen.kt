package com.something.mcpapplicationtest.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.something.mcpapplicationtest.ui.components.ConnectionForm
import com.something.mcpapplicationtest.ui.components.ErrorDisplay
import com.something.mcpapplicationtest.ui.components.ToolChipsList

@Composable
fun McpScreen(
    viewModel: McpViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ConnectionForm(
                uiState = uiState,
                onUrlChange = viewModel::updateUrl,
                onTransportChange = viewModel::updateTransport,
                onConnect = viewModel::connect,
                onDisconnect = viewModel::disconnect
            )

            if (uiState.isConnected && uiState.tools.isNotEmpty()) {
                ToolChipsList(tools = uiState.tools)
            }
        }

        ErrorDisplay(
            errorMessage = uiState.errorMessage,
            snackbarHostState = snackbarHostState,
            onDismiss = viewModel::clearError,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
