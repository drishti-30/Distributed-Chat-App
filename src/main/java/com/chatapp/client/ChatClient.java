package com.chatapp.client;
import java.io.*;
import java.net.*;

public class ChatClient {
    private static final String SERVER_ADDRESS = "127.0.0.1";
    private static final int SERVER_PORT = 5000;
    public static void main (String[] args){
        try (
                // connection creation
                //client ne server ko call kiya
                Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
                //yeh server se data receive karta hai read karta hai
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                //yeh server ko data bhejta hai write karta hai
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                //console is for user se input lene ke liye
                BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        ){
            System.out.println("connected to server.");
            System.out.println("server says:" + in.readLine());

            String userInput;
            // this where conversation starts

            System.out.println("enter your name: ");
            String name = console.readLine();
            out.println(name);

            while (true){
                System.out.println("you: ");
                //user se input le raha hai user types the message
                userInput = console.readLine();
                //agar user input null hai to break kar do loop se
                if (userInput == null) break;

                //user input ko server ko bhej do
                out.println(userInput);
                //ab client server ke reply ka wait kar raha hai and server se response receive kar raha hai
                String serverResponse = in.readLine();
                //agar server response null hai to break kar do loop se
                if (serverResponse == null) break;
                //server response ko print kar do
                System.out.println("server: " + serverResponse);

            }
        }catch (IOException e ){
            System.err.println("client error: " + e.getMessage());
        }
    }
}
