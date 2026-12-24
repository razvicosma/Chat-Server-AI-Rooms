package server;

import java.io.FileInputStream;
import java.security.KeyStore;
import javax.net.ssl.*;

public class Server {
    public static void main(String[] args) throws Exception {
        int port = 4445;

        KeyStore ks = KeyStore.getInstance("JKS");
        try (FileInputStream fis = new FileInputStream(System.getenv("KEY_STORE"))) {
            ks.load(fis, System.getenv("SERVER_KEY").toCharArray());
        }

        KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
        kmf.init(ks, System.getenv("SERVER_KEY").toCharArray());

        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(kmf.getKeyManagers(), null, null);

        //ServerSocket serverSocket = new ServerSocket(port);
        SSLServerSocketFactory ssf = sc.getServerSocketFactory();
        SSLServerSocket serverSocket = (SSLServerSocket) ssf.createServerSocket(port);

        System.out.println("[Server] Listening on port " + port);
        RoomManager.createRoom("room");

        while (true) {
            //Socket clientSocket = serverSocket.accept();
            SSLSocket clientSocket = (SSLSocket) serverSocket.accept();
            Thread.startVirtualThread(() -> AuthHandler.handle(clientSocket));
        }
    }
}
