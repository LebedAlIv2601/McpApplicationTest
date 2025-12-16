# Known MCP Server Endpoints - Testing Guide

## Important Notes

Many MCP servers listed on mcpservers.org are **NOT publicly accessible** without:
- API keys/authentication
- Special configuration
- Being run locally

Most "remote" MCP servers are designed to be used through the `mcp-remote` npm package, not direct HTTP/SSE connections.

## Testing Strategy

### 1. Start with Local Test Server

The most reliable way to test is running your own local MCP server:

```bash
# Install a simple MCP server
npx -y @modelcontextprotocol/server-everything

# Or use the fetch server
npx -y @modelcontextprotocol/server-fetch
```

Then connect to `http://localhost:3000/mcp` or whatever port it's running on.

### 2. Public Endpoints Status

Most endpoints from mcpservers.org require authentication or are not directly accessible:

**CoinGecko** (`https://mcp.api.coingecko.com/*`)
- Status: Requires proper MCP client handshake
- May timeout on direct SSE connections
- Consider using HTTP transport with `/mcp` path instead of `/sse`

**GitHub Copilot** (`https://api.githubcopilot.com/mcp/`)
- Status: Requires GitHub authentication

**Notion** (`https://mcp.notion.com/mcp`)
- Status: Requires Notion API key

**Sentry** (`https://mcp.sentry.dev/sse`)
- Status: May require authentication

### 3. Recommended Testing Approach

**Option A: Use the MCP Kotlin SDK's test server**
```kotlin
// Create a simple echo server for testing
// See: https://github.com/modelcontextprotocol/kotlin-sdk/tree/main/samples
```

**Option B: Use ngrok with local server**
```bash
# Run local MCP server
npx @modelcontextprotocol/server-fetch

# Expose via ngrok
ngrok http 3000

# Use the ngrok URL in your Android app
```

**Option C: Deploy your own MCP server**
- Deploy to Cloudflare Workers
- Deploy to Railway/Render/Vercel
- Use the public URL in your app

## Troubleshooting Timeouts

If you're getting `SocketTimeoutException`:

1. **The endpoint doesn't exist or isn't publicly accessible**
2. **The endpoint requires authentication headers**
3. **The MCP handshake is failing**
4. **The transport type (HTTP vs SSE) is wrong**

### Check Endpoint Availability

```bash
# Test if endpoint responds at all
curl -v https://mcp.api.coingecko.com/mcp 2>&1 | grep -E "HTTP|200|404|401"

# Test SSE endpoint
curl -N -H "Accept: text/event-stream" https://mcp.api.coingecko.com/sse
```

## Current Timeout Settings

Your app now has these timeouts:
- **Connect timeout**: 30 seconds
- **Read timeout**: 60 seconds
- **Write timeout**: 60 seconds
- **Call timeout**: 90 seconds (total operation)

If a server doesn't respond within these times, you'll get a timeout error.
