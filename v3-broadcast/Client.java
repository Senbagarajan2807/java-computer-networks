

import java.io.*;
import java.net.*;

public class Client {

    public static void main(String[] args) throws IOException {

        Socket socket = new Socket("localhost", 5000);

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );

        PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true
        );

        BufferedReader keyboard = new BufferedReader(
                new InputStreamReader(System.in)
        );

        System.out.print("Enter your name: ");
        String name = keyboard.readLine();

        out.println(name);

        // Receiver thread
        Thread receiver = new Thread(() -> {

            try {

                String message;

                while ((message = in.readLine()) != null) {
                    System.out.println(message);
                }

            } catch (IOException e) {
                System.out.println("Connection closed.");
            }
        });

        receiver.start();

        // Sender flow
        String message;

        while ((message = keyboard.readLine()) != null) {

            if (message.equalsIgnoreCase("exit")) {
                break;
            }

            out.println(message);
        }

        socket.close();
    }
}
