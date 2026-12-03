# Java Computer Networks

I'm learning **Computer Networks by implementing networking concepts in Java**.

This project is being developed step-by-step. Each version introduces a new Computer Networks concept and extends the previous implementation.

---

## Project Structure

```text
java-computer-networks/
│
├── v1-basic-tcp/
│   ├── Client.java
│   └── Server.java
│
├── v2-multiple-clients/
│   ├── Client.java
│   ├── ClientHandler.java
│   └── Server.java
│
├── v3-broadcast/
│   ├── Client.java
│   ├── ClientHandler.java
│   └── Server.java
│
├── v4-advanced/
│
├── final/
│
├── .gitignore
└── README.md
```

---

# Version 1 - Basic TCP Client-Server

## Concepts Learned

- IP Address
- Port Number
- TCP
- Client-Server Architecture
- Socket
- ServerSocket
- InputStream
- OutputStream
- BufferedReader
- PrintWriter
- Blocking I/O

## Functionality

The client connects to the server using TCP and sends:

1. Client name
2. Client message

The server receives both and sends a response back.

## Architecture

```text
Client
   |
   | TCP Connection
   ↓
Server
```

## Technologies

- Java
- TCP/IP
- Java Sockets

---

# Version 2 - Multiple Clients

## Concepts Learned

- Multiple TCP Clients
- Threads
- Runnable
- Concurrent Client Handling
- Client Handler
- ServerSocket `accept()`
- Blocking I/O
- Thread-per-client Architecture

## What Changed?

In Version 1, the server handles a single client connection.

In Version 2, the server can accept multiple clients.

Whenever a client connects, the server creates a new `ClientHandler` and assigns it to a separate thread.

```text
Server
   |
   | accept()
   ↓
Client Socket
   |
   ↓
ClientHandler
   |
   ↓
New Thread
```

## Architecture

```text
                    SERVER
                       |
                  ServerSocket
                       |
                    accept()
                       |
          ┌────────────┼────────────┐
          ↓            ↓            ↓
       Thread 1     Thread 2     Thread 3
          ↓            ↓            ↓
       Client 1     Client 2     Client 3
```

## Functionality

Multiple clients can connect to the same server simultaneously.

Example:

```text
Server
 ├── Client 1 → Thread 1
 ├── Client 2 → Thread 2
 └── Client 3 → Thread 3
```

The server continuously waits for new connections using:

```java
while (true) {
    Socket socket = serverSocket.accept();

    ClientHandler clientHandler = new ClientHandler(socket);

    Thread thread = new Thread(clientHandler);
    thread.start();
}
```

## Why Threads?

Without threads, the server would have to finish handling one client before accepting another client.

With threads, each client can be handled independently.

---

# Version 3 - Broadcasting Messages

## Concepts Learned

- TCP Message Broadcasting
- Shared Client Management
- CopyOnWriteArrayList
- Concurrent Collections
- Thread Communication
- Persistent TCP Connections
- Multiple Client Communication
- Socket InputStream and OutputStream

## What Changed?

In Version 2, multiple clients could connect to the server simultaneously, but they communicated independently with the server.

One client could not receive messages sent by another client.

In Version 3, broadcasting is introduced.

The server maintains a shared list of connected clients. Whenever a client sends a message, the server forwards that message to all connected clients.

## Architecture

```text
                  SERVER
                     |
              ServerSocket
                     |
                  accept()
                     |
          ┌──────────┼──────────┐
          ↓          ↓          ↓
       Client A   Client B   Client C
       Handler    Handler    Handler
          |          |          |
          └──────────┼──────────┘
                     |
              Shared Client List
                     |
                 Broadcast
                     |
          ┌──────────┼──────────┐
          ↓          ↓          ↓
       Client A   Client B   Client C
```

## How Broadcasting Works

1. A client connects to the server.
2. The server creates a separate ClientHandler thread.
3. The ClientHandler registers itself in the shared client list.
4. The client sends a message to the server.
5. The server receives the message through that client's handler.
6. The server broadcasts the message to all connected clients.
7. Each client receives the message through its TCP connection.

## Important Implementation

### 1. Maintaining Connected Clients

```java
static CopyOnWriteArrayList<ClientHandler> clients =
        new CopyOnWriteArrayList<>();
```

The server maintains a shared collection of connected client handlers.

### 2. Broadcasting Messages

```java
public static void broadcast(String message) {

    for (ClientHandler client : clients) {
        client.sendMessage(message);
    }
}
```

The server iterates through the connected clients and sends the message to each client.

### 3. Registering Clients

```java
clients.add(this);
```

Whenever a client connects, its ClientHandler registers itself in the shared list.

### 4. Removing Disconnected Clients

```java
clients.remove(this);
```

When a client disconnects, its handler removes itself from the shared list.

## Why CopyOnWriteArrayList?

Multiple client-handler threads can access the shared client collection simultaneously.

For example:

- One thread adds a newly connected client.
- Another thread broadcasts a message.
- Another thread removes a disconnected client.

CopyOnWriteArrayList provides thread-safe collection operations and safe iteration when multiple threads access the list.

## Client Architecture

The client uses two execution flows:

```text
                 CLIENT
                    |
          ┌─────────┴─────────┐
          ↓                   ↓
     Main Thread         Receiver Thread
          ↓                   ↓
    Read Keyboard       Receive Messages
          ↓                   ↓
     Send to Server     Display Messages
          ↓                   ↓
          └─────────┬─────────┘
                    |
                 Socket
                    |
                  Server
```

- Main thread reads messages from the keyboard and sends them to the server.
- Receiver thread continuously listens for messages from the server.

## Functionality

Multiple clients can communicate through the server.

Example:

```text
Client A: Hello everyone!

Client B receives: A: Hello everyone!
Client C receives: A: Hello everyone!
```

The server also broadcasts notifications when clients join or leave the chat.

---

# How to Run

## Version 1

Navigate to the version folder:

```bash
cd v1-basic-tcp
```

Compile:

```bash
javac *.java
```

Start the server:

```bash
java Server
```

Then open another terminal and start the client:

```bash
java Client
```

---

## Version 2

Navigate to the version folder:

```bash
cd v2-multiple-clients
```

Compile:

```bash
javac *.java
```

### Start Server

```bash
java Server
```

Keep the server running.

### Start Multiple Clients

Open separate terminals and execute:

```bash
java Client
```

Multiple clients can now connect to the same server.

---

## Version 3

Navigate to the version folder:

```bash
cd v3-broadcast
```

Compile:

```bash
javac *.java
```

### Start Server

```bash
java Server
```

Keep the server running.

### Start Client 1

Open another terminal:

```bash
java Client
```

Enter a client name.

### Start Client 2

Open another terminal:

```bash
java Client
```

Enter another client name.

### Test Broadcasting

Send a message from Client 1.

The server forwards the message to all connected clients.

All connected clients can now receive messages from one another through the server.

To disconnect, type:

```text
exit
```

---

# Learning Roadmap

```text
V1
Basic TCP Client-Server
        ↓
V2
Multiple Clients + Threads
        ↓
V3
Broadcasting Messages
        ↓
V4
Advanced Networking Concepts
        ↓
Final
Mini Networking System
```

---

# Technologies

- Java
- TCP/IP
- Java Sockets
- Multithreading
- Concurrent Collections
- Git
- GitHub

---

# Goal

The goal of this project is to understand **Computer Networks practically** rather than only studying the theory.

Each version introduces a new networking concept and builds upon the previous version.

The project focuses on understanding how network communication works internally, how servers handle multiple clients, and how concurrent applications communicate using Java Sockets.
