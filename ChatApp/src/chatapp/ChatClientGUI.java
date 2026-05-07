package chatapp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;


public class ChatClientGUI extends JFrame {
    private static final String SERVER_HOST = "127.0.0.1"; 
    private static final int SERVER_PORT = 20110;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JList<String> usersList;
    private DefaultListModel<String> usersModel;
    private JTextField usernameField;
    private JButton connectButton;
    private JLabel statusLabel;

    private boolean isConnected = false;

    public ChatClientGUI() {
        setTitle("Chat Application - Borg El Arab Tech University");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null); 

        initComponents();
        setupLayout();
        setupListeners();
    }

    private void initComponents() {
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 14));

        messageField = new JTextField();
        messageField.setFont(new Font("Arial", Font.PLAIN, 14));
        messageField.setEnabled(false);

        sendButton = new JButton("Send");
        sendButton.setEnabled(false);

        usersModel = new DefaultListModel<>();
        usersList = new JList<>(usersModel);
        
        usernameField = new JTextField(15);
        connectButton = new JButton("Connect");
        statusLabel = new JLabel("Status: Disconnected");
        statusLabel.setForeground(Color.RED);
    }

    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));

       
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Connection Settings"));
        topPanel.add(new JLabel("Username:"));
        topPanel.add(usernameField);
        topPanel.add(connectButton);
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Messages"));
        centerPanel.add(new JScrollPane(chatArea), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Online Users"));
        rightPanel.setPreferredSize(new Dimension(180, 0));
        rightPanel.add(new JScrollPane(usersList), BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void setupListeners() {
        connectButton.addActionListener(e -> {
            if (!isConnected) connect();
            else disconnect();
        });

        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disconnect();
            }
        });
    }

    private void connect() {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your name!", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println(username); 
            isConnected = true;

            new Thread(new MessageReceiver()).start();

            toggleUI(true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Server is not running or address is wrong!", "Connection Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void disconnect() {
        try {
            if (isConnected) {
                out.println("/quit");
                isConnected = false;
            }
            if (socket != null) socket.close();
        } catch (IOException e) { /* Ignore */ }

        toggleUI(false);
        usersModel.clear();
    }

    private void toggleUI(boolean connected) {
        usernameField.setEnabled(!connected);
        connectButton.setText(connected ? "Disconnect" : "Connect");
        messageField.setEnabled(connected);
        sendButton.setEnabled(connected);
        statusLabel.setText(connected ? "Status: Connected" : "Status: Disconnected");
        statusLabel.setForeground(connected ? new Color(0, 150, 0) : Color.RED);
    }

    private void sendMessage() {
        String msg = messageField.getText().trim();
        if (!msg.isEmpty() && isConnected) {
            out.println(msg);
            messageField.setText("");
        }
    }

    private class MessageReceiver implements Runnable {
        @Override
        public void run() {
            try {
                String line;
                while (isConnected && (line = in.readLine()) != null) {
                    final String msg = line;
                    if (msg.startsWith("[ONLINE_USERS]:")) {
                        updateUsersList(msg);
                    } else {
                        SwingUtilities.invokeLater(() -> {
                            chatArea.append(msg + "\n");
                            chatArea.setCaretPosition(chatArea.getDocument().getLength());
                        });
                    }
                }
            } catch (IOException e) {
                if (isConnected) {
                    JOptionPane.showMessageDialog(null, "Connection lost!");
                    disconnect();
                }
            }
        }
    }

    private void updateUsersList(String data) {
        SwingUtilities.invokeLater(() -> {
            usersModel.clear();
            String[] parts = data.replace("[ONLINE_USERS]:", "").trim().split(" ");
            for (String u : parts) {
                if (!u.isEmpty()) usersModel.addElement(u);
            }
        });
    }

    public static void main(String[] args) {
      
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}

        SwingUtilities.invokeLater(() -> {
            new ChatClientGUI().setVisible(true);
        });
    }
}