package com.weathergis.enterprise.integration;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

/**
 * WebSocket Weather Streamer
 *
 * VULNERABILITIES:
 * - No authentication
 * - Memory leaks (connections not cleaned up)
 * - Uses old Java-WebSocket 1.3.0
 */
@SuppressWarnings("deprecation")
public class WebSocketWeatherStreamer extends WebSocketServer {

    // MEMORY LEAK: Connections never removed
    private static final List<WebSocket> connections = new ArrayList<>();

    public WebSocketWeatherStreamer(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        // NO AUTHENTICATION!
        connections.add(conn);
        // MEMORY LEAK: Never removes closed connections
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        // BUG: Doesn't remove from connections list!
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        // No validation of message content
        broadcast(message);
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        // Swallow exception
    }

    public void onStart() {
        System.out.println("WebSocket server started");
    }

    public void broadcast(String message) {
        for (WebSocket conn : connections) {
            conn.send(message);
        }
    }
}
