package com.chatapp.server;


import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
//instead of creating threads manually , you use thread pool to manage the threads
//runs multiple clients at the same time
// handles tasks in the background
//ExecutorService pool = Executors.newFixedThreadPool(5);
//pool.execute(() -> handleClient(socket));

import java.util.concurrent.Executors;
// helps to create executorservice easily
public class ChatServer  {
    // these are for the class every clientHandler can access these all
    // these are not spcific to any object
    //1.
    private static final int MAX_CLIENTS = 50;// maximum number of clients that can connect to the server at the same time
    private static final int PORT = 5000;// port number on which the server runs.// client connects to this port
    private static final ExecutorService pool = Executors.newFixedThreadPool(MAX_CLIENTS);
    private static final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();
    //creates the thread pool to handle multiple task

    public static void main(String[] args){
        //entry point of the server appication
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on the port" + PORT);
            while (true) {
                try{
                    //client connects
                    //accept run()
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("New client connected:" + clientSocket.getInetAddress());
                    // port par connect karne ke baad client handler create kiya new object
                    // har client ka apna
                    // socket out and run() thread hoga
                    ClientHandler clientHandler = new ClientHandler(clientSocket);
                    //client set me add hua
                    clients.add(clientHandler);
                    //client handler ko thread pool me execute kar diya
                    //thread pool ne run() start kar diya client handler ka
                    pool.execute(clientHandler);

                } catch (IOException e) {
                    System.err.println("error accepting client :" + e.getMessage());
                }
            }
        } catch (IOException e ) {
            System.err.println("server error:" + e.getMessage());
        }
    }
    //1.
    private static synchronized void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.out.println(message);
            }
        }
    }

    private static synchronized void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;
        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            //streams initialize hue
            try (
                    //client se data receive karne ke liye input stream create kiya
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            ){
                //client ko data bhejne ke liye output stream create kiya
                out = new PrintWriter(socket.getOutputStream(), true);
                //client ko welcome message bheja
                //yahan thread wait karega jab tak client name nhi bhejta
                //it's a blocking call
                out.println("enter your name: ");
                String clientName = in.readLine();
                System.out.println("Client name: " + clientName);


                // this method will send message to all clients connected to the server
                // you can maintain a list of client handlers and iterate through them to send messages

                ChatServer.broadcast( clientName + " joined (" + clients.size() + " users online)",this);

                String message;
                while ((message = in.readLine()) != null) {
                    if (message.equalsIgnoreCase("exit")) break;
                    System.out.println(clientName + ": " + message);
                    ChatServer.broadcast(clientName + ": " + message, this);
                }

            } catch (IOException e){
                System.err.println("client handler error:" + e.getMessage());
            }   finally {
                ChatServer.removeClient(this);
                ChatServer.broadcast("A client has left the chat", this);

                try {
                    socket.close();
                    System.out.println("Client disconnect: " + socket.getInetAddress());
                } catch (IOException e) {
                    System.err.println("Error closing socket: " + e.getMessage());
                }
            }
        }

    }
}

