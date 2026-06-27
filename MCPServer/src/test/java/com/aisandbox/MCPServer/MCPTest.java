package com.aisandbox.MCPServer;

import java.util.Map;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;       // Corrected Import
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;// Corrected Import
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;

public class MCPTest {

    public static void main(String[] args) {

        // 1. Configure the parameters to invoke your local JAR file as a subprocess
        ServerParameters params = ServerParameters.builder("java")
            .args("-jar", "/Users/{username}/Downloads/MCPServer/target/MCPServer-0.0.1-SNAPSHOT.jar")
            .build();

        // 2. Initialize the standard Input/Output communication bridge
        StdioClientTransport transport = new StdioClientTransport(params);

        // 3. Build a synchronous blocking client using the transport
        McpSyncClient client = McpClient.sync(transport).build();

        // 4. Perform the protocol handshake initialization exchange
        client.initialize();

        // 5. Query and print all available tools registered on your server
        System.out.println("Available Tools: " + client.listTools());

        // 6. Execute a specific tool payload execution
        var result = client.callTool(new CallToolRequest(
            "getWeatherForecastByLocation",
            Map.of("latitude", 47.6062, "longitude", -122.3321)
        ));


        System.out.println("Tool Result: " + result);

        // 7. Tear down the subprocess streams cleanly
        client.closeGracefully();
    }
}
