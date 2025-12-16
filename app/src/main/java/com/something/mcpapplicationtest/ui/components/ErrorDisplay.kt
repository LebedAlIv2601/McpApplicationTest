package com.something.mcpapplicationtest.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ErrorDisplay(
    errorMessage: String?,
    snackbarHostState: SnackbarHostState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(
                message = it,
                actionLabel = "Dismiss"
            )
            onDismiss()
        }
    }

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = modifier
    ) { data ->
        Snackbar(
            shape = RoundedCornerShape(8.dp),
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            action = {
                data.visuals.actionLabel?.let { actionLabel ->
                    TextButton(onClick = { data.dismiss() }) {
                        Text(
                            text = actionLabel,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            },
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = data.visuals.message)
        }
    }
}
