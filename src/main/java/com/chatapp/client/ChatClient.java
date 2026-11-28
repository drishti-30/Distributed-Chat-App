package com.chatapp.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 * Console client for the distributed chat application.
 * One background thread receives broadcasts while the main thread sends messages.
 */
public class ChatClient {
    private static final String SERVER_ADDRESS = "127.0.0.1";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
             BufferedReader serverInput = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter serverOutput = new PrintWriter(socket.getOutputStream(), true);
             Scanner console = new Scanner(System.in)) {

            System.out.println("Connected to chat server.");
            System.out.print("Enter your name: ");
            String name = console.nextLine().trim();

            if (name.isEmpty()) {
                System.out.println("Name cannot be empty.");
                return;
            }
            serverOutput.println(name);

            Thread receiver = new Thread(() -> {
                try {
                    String message;
                    while ((message = serverInput.readLine()) != null) {
                        System.out.println();
                        System.out.println(message);
                        System.out.print("> ");
                    }
                } catch (IOException e) {
                    System.err.println("Connection closed: " + e.getMessage());
                }
            }, "chat-message-receiver");

            receiver.setDaemon(true);
            receiver.start();

            System.out.println("Type messages and press Enter. Type 'exit' to leave.");
            while (console.hasNextLine()) {
                System.out.print("> ");
                String message = console.nextLine();
                serverOutput.println(message);

                if ("exit".equalsIgnoreCase(message.trim())) {
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Unable to connect to chat server: " + e.getMessage());
        }
    }
}
