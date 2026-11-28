package com.chatapp.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Multi-client TCP chat server.
 * Each accepted client is handled by a worker from a bounded thread pool.
 */
public class ChatServer {
    private static final int PORT = 5000;
    private static final int MAX_CLIENTS = 50;

    private static final ExecutorService clientPool =
            Executors.newFixedThreadPool(MAX_CLIENTS);
    private static final Set<ClientHandler> clients =
            ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        System.out.println("Starting chat server on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();

                try {
                    // Construct streams before publishing the handler to other threads.
                    ClientHandler handler = new ClientHandler(socket);
                    clients.add(handler);
                    clientPool.execute(handler);
                    System.out.println("Client connected: " + socket.getRemoteSocketAddress());
                } catch (IOException e) {
                    System.err.println("Could not initialize client: " + e.getMessage());
                    socket.close();
                }
            }
        } catch (IOException e) {
            System.err.println("Chat server stopped: " + e.getMessage());
        } finally {
            clientPool.shutdownNow();
        }
    }

    private static void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.send(message);
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private final BufferedReader input;
        private final PrintWriter output;
        private String clientName = "Anonymous";

        private ClientHandler(Socket socket) throws IOException {
            this.socket = socket;
            this.input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            this.output = new PrintWriter(socket.getOutputStream(), true);
        }

        private void send(String message) {
            output.println(message);
            if (output.checkError()) {
                System.err.println("Message delivery failed for " + clientName);
            }
        }

        @Override
        public void run() {
            try {
                send("Welcome. Please enter your name.");
                String requestedName = input.readLine();

                if (requestedName == null || requestedName.trim().isEmpty()) {
                    return;
                }

                clientName = requestedName.trim();
                broadcast(clientName + " joined the chat.");

                String message;
                while ((message = input.readLine()) != null) {
                    if ("exit".equalsIgnoreCase(message.trim())) {
                        break;
                    }
                    if (!message.trim().isEmpty()) {
                        // Echo to every connected client, including the sender.
                        broadcast(clientName + ": " + message);
                    }
                }
            } catch (IOException e) {
                System.err.println("Connection error for " + clientName + ": " + e.getMessage());
            } finally {
                clients.remove(this);
                try {
                    socket.close();
                } catch (IOException e) {
                    System.err.println("Error closing client socket: " + e.getMessage());
                }
                broadcast(clientName + " left the chat.");
                System.out.println("Client disconnected: " + clientName);
            }
        }
    }
}
