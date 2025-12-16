# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

McpApplicationTest is an Android application demonstrating the Model Context Protocol (MCP) Kotlin SDK integration. The app provides a UI to connect to MCP servers via HTTP or SSE transport, retrieve available tools, and display connection status.

**Package**: `com.something.mcpapplicationtest`
**Min SDK**: 24 (Android 7.0)
**Target SDK**: 36
**Build System**: Gradle with Kotlin DSL
**UI Framework**: Jetpack Compose with Material3

## Build and Development Commands

### Build the project
```bash
./gradlew build
```

### Run debug build on connected device/emulator
```bash
./gradlew installDebug
```

### Run unit tests
```bash
./gradlew test
```

### Run instrumented tests
```bash
./gradlew connectedAndroidTest
```

### Clean build artifacts
```bash
./gradlew clean
```

### Run specific unit test
```bash
./gradlew test --tests "FullyQualifiedTestClassName.testMethodName"
```

### Run lint checks
```bash
./gradlew lint
```

## Architecture

### Core Components

**McpViewModel** (`ui/McpViewModel.kt`)
- Primary ViewModel managing UI state and orchestrating MCP operations
- Owns `McpClientManager` instance
- Manages connection lifecycle and error states
- Uses Kotlin StateFlow for reactive UI updates

**McpClientManager** (`client/McpClientManager.kt`)
- Encapsulates MCP SDK client operations
- Manages Ktor HttpClient lifecycle
- Handles transport selection (HTTP vs SSE)
- Provides connection state via StateFlow
- Implements suspend functions for async MCP operations

**UiState** (`data/UiState.kt`)
- Immutable state holder for entire screen
- Contains computed properties (isConnected, isConnecting, canConnect)
- Holds URL, transport type, connection state, tools list, and error messages

### Data Models

**McpConnectionState** (`data/McpConnectionState.kt`)
- Sealed class representing connection states: Disconnected, Connecting, Connected, Error

**TransportType** (`data/TransportType.kt`)
- Enum for MCP transport protocols (HTTP, SSE)

### UI Layer

**McpScreen** (`ui/McpScreen.kt`)
- Top-level composable that assembles the entire UI
- Observes ViewModel state via `collectAsState()`
- Delegates to specialized components

**ConnectionForm** (`ui/components/ConnectionForm.kt`)
- Input fields for URL and transport selection
- Connect/disconnect button logic

**ToolChipsList** (`ui/components/ToolChipsList.kt`)
- Displays retrieved MCP tools as chips

**ErrorDisplay** (`ui/components/ErrorDisplay.kt`)
- Shows error messages via Snackbar

## Key Dependencies

- **MCP Kotlin SDK**: `io.modelcontextprotocol:kotlin-sdk-client:0.8.1`
- **Ktor Client**: 3.0.3 (Android engine, SSE, ContentNegotiation)
- **Kotlinx Serialization**: 1.7.3
- **Kotlinx Coroutines**: 1.9.0
- **Jetpack Compose BOM**: 2024.09.00
- **Material3**: via Compose BOM

## Project Structure

```
app/src/main/java/com/something/mcpapplicationtest/
├── MainActivity.kt              # Entry point, sets up Compose UI
├── client/
│   └── McpClientManager.kt      # MCP SDK client wrapper
├── data/
│   ├── McpConnectionState.kt    # Connection state sealed class
│   ├── TransportType.kt         # Transport enum
│   └── UiState.kt               # UI state data class
└── ui/
    ├── McpViewModel.kt          # Main ViewModel
    ├── McpScreen.kt             # Top-level screen composable
    ├── components/
    │   ├── ConnectionForm.kt
    │   ├── ErrorDisplay.kt
    │   └── ToolChipsList.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## Important Patterns

### State Management
- Single source of truth: `UiState` in `McpViewModel`
- Immutable state updates via `StateFlow.update { it.copy(...) }`
- UI observes state reactively with `collectAsState()`

### Coroutine Usage
- All MCP operations are suspend functions
- Launched in `viewModelScope` for automatic cancellation
- `onCleared()` ensures cleanup by disconnecting client

### Error Handling
- Try-catch blocks in ViewModel operations
- Errors stored in `UiState.errorMessage`
- Connection state updated to reflect errors
- Client disconnected on errors to prevent state inconsistency

### Transport Abstraction
- `McpClientManager` accepts `TransportType` enum
- Instantiates appropriate transport (StreamableHttpClientTransport or SseClientTransport)
- Single `connect()` method handles both types

### ViewModel-Client Separation
- ViewModel handles UI logic and state
- McpClientManager encapsulates MCP SDK interactions
- Clear responsibility boundaries

## Testing

- Unit tests directory: `app/src/test/java/com/something/mcpapplicationtest/`
- Instrumented tests: `app/src/androidTest/java/com/something/mcpapplicationtest/`
- Use JUnit 4 for unit tests
- Use Espresso for UI tests

## Configuration Files

- **Version Catalog**: `gradle/libs.versions.toml` - centralized dependency management
- **App Module**: `app/build.gradle.kts` - uses version catalog aliases
- **Namespace**: `com.something.mcpapplicationtest`
- **Java Compatibility**: Java 11 (source/target)
- **Kotlin JVM Target**: 11

## Permissions

- `INTERNET` - required for MCP server connections (AndroidManifest.xml)
