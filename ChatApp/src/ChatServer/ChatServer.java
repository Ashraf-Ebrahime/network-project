import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private static Map<String, ClientHandler> clients = Collections.synchronizedMap(new HashMap<>());

    public static void main(String[] args) {
        int port = 20110;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("--- Server Started on Port: " + port + " ---");

            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("Server Error: " + e.getMessage());
        }
    }

    public static void broadcast(String message) {
        synchronized (clients) {
            for (ClientHandler client : clients.values()) {
                client.sendMessage(message);
            }
        }
    }

    public static void updateAllUserLists() {
        StringBuilder sb = new StringBuilder("[ONLINE_USERS]:");
        synchronized (clients) {
            for (String username : clients.keySet()) {
                sb.append(username).append(" ");
            }
        }
        broadcast(sb.toString());
    }

    public static void addClient(String username, ClientHandler handler) {
        clients.put(username, handler);
        updateAllUserLists();
    }

    public static void removeClient(String username) {
        if (username != null) {
            clients.remove(username);
            updateAllUserLists();
        }
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            username = in.readLine();
            if (username == null || username.trim().isEmpty()) return;

            ChatServer.addClient(username, this);
            ChatServer.broadcast(">>> " + username + " joined the chat!");

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                if (inputLine.equals("/quit")) break;
                
                ChatServer.broadcast(username + ": " + inputLine);
            }
        } catch (IOException e) {
            System.out.println(username + " disconnected.");
        } finally {
            ChatServer.removeClient(username);
            ChatServer.broadcast("<<< " + username + " left the chat.");
            try { socket.close(); } catch (IOException e) {}
        }
    }

    public void sendMessage(String message) {
        out.println(message);
    }
}