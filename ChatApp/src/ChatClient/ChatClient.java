import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 20110; 

        try (Socket socket = new Socket(host, port)) {
            System.out.println("Connected to the Multi-User Chat!");

            new Thread(() -> {
                try {
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    String response;
                    while ((response = in.readLine()) != null) {
                        System.out.println("\n" + response);
                        System.out.print("> "); 
                    }
                } catch (IOException e) {
                    System.out.println("Lost connection to server.");
                }
            }).start();

            
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in);
            while (true) {
                String msg = scanner.nextLine();
                out.println(msg);
                if (msg.equalsIgnoreCase("quit")) break;
            }
        } catch (IOException e) {
            System.err.println("Connection failed.");
        }
    }
}