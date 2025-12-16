package com.something.mcpapplicationtest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.something.mcpapplicationtest.data.TransportType
import com.something.mcpapplicationtest.data.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionForm(
    uiState: UiState,
    onUrlChange: (String) -> Unit,
    onTransportChange: (TransportType) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier
) {
    var transportExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "MCP Server Connection",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = uiState.url,
                onValueChange = onUrlChange,
                label = { Text("Server URL") },
                placeholder = { Text("https://example.com/mcp") },
                enabled = !uiState.isConnected && !uiState.isConnecting,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            ExposedDropdownMenuBox(
                expanded = transportExpanded,
                onExpandedChange = {
                    if (!uiState.isConnected && !uiState.isConnecting) {
                        transportExpanded = it
                    }
                }
            ) {
                OutlinedTextField(
                    value = uiState.transport.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Transport") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = transportExpanded)
                    },
                    enabled = !uiState.isConnected && !uiState.isConnecting,
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                ExposedDropdownMenu(
                    expanded = transportExpanded,
                    onDismissRequest = { transportExpanded = false }
                ) {
                    TransportType.entries.forEach { transport ->
                        DropdownMenuItem(
                            text = { Text(transport.displayName) },
                            onClick = {
                                onTransportChange(transport)
                                transportExpanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (uiState.isConnected) {
                        onDisconnect()
                    } else {
                        onConnect()
                    }
                },
                enabled = !uiState.isConnecting && (uiState.canConnect || uiState.isConnected),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (uiState.isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(8.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = if (uiState.isConnected) "Disconnect" else "Connect",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
