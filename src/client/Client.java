package client;

import java.io.IOException;
import java.net.InetSocketAddress;
import javax.net.ssl.*;
import java.io.FileInputStream;
import java.security.KeyStore;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.SSLContext;

public class Client {
    private static String username;
    private static String room = null;

    public static String getRoom() {
        return room;
    }

    public static void setRoom(String room) {
        Client.room = room;
    }

    public static String getUsername() {
        return username;
    }

    public static void setUsername(String username) {
        Client.username = username;
    }

    public static void main(String[] args) throws Exception {
        String host = "localhost";
        int port = 4445;
        int maxRetries = 5;
        int retryDelayMs = 3000;
        int first = 0;

        KeyStore ts = KeyStore.getInstance("JKS");
        try (FileInputStream fis = new FileInputStream(System.getenv("TRUST_STORE"))) {
            ts.load(fis, System.getenv("SERVER_KEY").toCharArray());
        }

        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(ts);

        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(null, tmf.getTrustManagers(), null);

        SSLSocketFactory factory = sc.getSocketFactory();

        while (true) {
            SSLSocket socket = null;

            for (int attempt = 1; attempt <= maxRetries; attempt++) {
                try {
                    socket = (SSLSocket) factory.createSocket(host, port);
                    System.out.println("[Client] Connected to server on attempt " + attempt);
                    break;
                } catch (IOException e) {
                    System.out.println("[Client] Attempt " + attempt + " failed: " + e.getMessage());
                    if (attempt == maxRetries) {
                        System.out.println("[Client] Cannot establish connection");
                        return;
                    }
                    try {
                        Thread.sleep(retryDelayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }

            if (socket != null && socket.isConnected()) {
                try {
                    if (AuthClient.authenticate(socket,first)) {
                        while (true) {
                            int result = RoomSelectionUI.run(socket);
                            if (result == 1) {
                                int state = 1;
                                while(state == 1) {
                                    System.out.println("- - Connecting to the room - -");
                                    //todo try to reconnect i.e. trimite automat /join <roomname> din parte a clientului dupa reconectare
                                    state = ChatSession.run(socket);
                                }
                            } else if (result == 2) {
                                System.out.println("- - I log out - -");
                                return;
                            } else if (result < 0) {
                                System.out.println("[Client] Connection lost. Attempting to reconnect....");
                                first = 1;
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    System.out.println("[Client] Connection lost. Attempting to reconnect...");
                } finally {
                    try {
                        socket.close();
                    } catch (IOException e) {
                        System.out.println("[Client] Error closing socket: " + e.getMessage());
                    }
                }
            }
        }
    }
}
