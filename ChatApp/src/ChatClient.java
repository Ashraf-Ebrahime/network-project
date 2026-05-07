import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 20110; 

        try (Socket socket = new Socket(host, port)) {
            System.out.println("Connected! Type 'quit' to exit.");

            new Thread(() -> {
                try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                    String serverMsg;
                    while ((serverMsg = in.readLine()) != null) {
                        System.out.println("\n" + serverMsg);
                        System.out.print("> ");
                    }
                } catch (IOException e) { System.out.println("Disconnected."); }
            }).start();

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner sc = new Scanner(System.in);
            while (true) {
                String input = sc.nextLine();
                out.println(input);
                if (input.equalsIgnoreCase("quit")) break;
            }
        } catch (IOException e) { System.err.println("Cannot connect: " + e.getMessage()); }
    }
}