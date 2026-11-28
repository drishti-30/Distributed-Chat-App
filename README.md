# Distributed Chat Application — Java

A console-based TCP chat application built with Java sockets and a thread pool. The project explores client-server communication and handling multiple connected clients.

## Architecture

- **Chat server:** listens for TCP connections on port `5000`.
- **Client handler:** manages an individual connected client.
- **Thread pool:** runs client handlers concurrently.
- **Client:** connects to the server, sends a display name, and exchanges chat messages.

## Technologies and concepts

- Java
- TCP sockets (`ServerSocket` and `Socket`)
- Buffered input and output streams
- `ExecutorService` and concurrent collections
- Basic client lifecycle handling

## Requirements

- Java Development Kit (JDK 17 or later recommended)
- Two or more terminal windows for testing multiple clients

Check your Java installation:

```bash
java -version
javac -version
```

## Compile

From the repository root:

```bash
javac -d out src/main/java/com/chatapp/server/ChatServer.java src/main/java/com/chatapp/client/ChatClient.java
```

## Run

Start the server:

```bash
java -cp out com.chatapp.server.ChatServer
```

In a separate terminal, start a client:

```bash
java -cp out com.chatapp.client.ChatClient
```

Repeat the client command in additional terminals to test concurrent connections. Enter `exit` to leave the chat.

## Configuration

The current server listens on port `5000`; the client connects to `127.0.0.1:5000`. Update the constants in the source if you need to test across machines on a trusted network.

## Project structure

```text
Distributed-Chat-App/
├── src/main/java/com/chatapp/
│   ├── client/ChatClient.java
│   └── server/ChatServer.java
├── config/
│   └── server.properties
└── README.md
```

## Current scope

This is an educational TCP chat project, not a production messaging service. It does not currently provide authentication, encryption, persistent message history, or production-grade operational monitoring.

## Future improvements

- Add automated tests for multiple clients and disconnect handling.
- Move host and port settings into a consistently used configuration file.
- Add structured logging and graceful server shutdown.
- Add message validation and a documented protocol.

## License

No license has been specified yet. Contact the repository owner before reusing this code.
