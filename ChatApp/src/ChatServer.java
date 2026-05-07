import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
 
    private static Set<ClientHandler> clientHandlers = Collections.synchronizedSet(new HashSet<>());

    public static void main(String[] args) {
        int port = 20110; 
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("--- Server Level 3 (Bonus) Started ---");
            System.out.println("Listening on Port: " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connected: " + socket.getInetAddress());

               
                ClientHandler handler = new ClientHandler(socket);
                clientHandlers.add(handler);
                
               
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("Server Error: " + e.getMessage());
        }
    }


    public static void broadcast(String message, ClientHandler excludeUser) {
        synchronized (clientHandlers) {
            for (ClientHandler client : clientHandlers) {
                if (client != excludeUser) {
                    client.sendMessage(message);
                }
            }
        }
    }


    public static void removeClient(ClientHandler handler) {
        clientHandlers.remove(handler);
        System.out.println("A client has been removed. Remaining: " + clientHandlers.size());
    }
}