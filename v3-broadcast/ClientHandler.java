


import java.io.*;
import java.net.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class ClientHandler implements Runnable {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String name;

    private CopyOnWriteArrayList<ClientHandler> clients;

    public ClientHandler(
            Socket socket,
            CopyOnWriteArrayList<ClientHandler> clients) {

        this.socket = socket;
        this.clients = clients;
    }

    public void run() {

        try {

            in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            out = new PrintWriter(socket.getOutputStream(), true);

            name = in.readLine();

            clients.add(this);

            System.out.println(name + " connected!");

            Server.broadcast(name + " joined the chat!");

            String message;

            while ((message = in.readLine()) != null) {

                System.out.println(name + ": " + message);

                Server.broadcast(name + ": " + message);
            }

        } catch (IOException e) {

            System.out.println(name + " disconnected.");

        } finally {

            clients.remove(this);

            Server.broadcast(name + " left the chat!");

            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void sendMessage(String message) {

        if (out != null) {
            out.println(message);
        }
    }
}
