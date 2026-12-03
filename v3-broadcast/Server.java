


import java.io.*;
import java.net.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {

    static CopyOnWriteArrayList<ClientHandler> clients =
            new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws IOException {

        ServerSocket serverSocket = new ServerSocket(3000);

        System.out.println("Chat server started...");

        while (true) {

            Socket socket = serverSocket.accept();

            ClientHandler ch = new ClientHandler(socket, clients);

            Thread thread = new Thread(ch);
            thread.start();
        }
    }

    public static void broadcast(String message) {

        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }
}
