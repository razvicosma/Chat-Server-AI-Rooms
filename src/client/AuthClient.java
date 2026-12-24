package client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;
import javax.net.ssl.*;

public class AuthClient {

    public static boolean authenticate(SSLSocket socket, int flag) throws IOException{
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        Scanner scanner = new Scanner(System.in);

        for (int i = 0; i < 4; i++) {
            String response = in.readLine();
            if (response == null) throw new IOException("Connection closed during authentication");

            if(response.startsWith("Enter username") && flag == 1){
                out.println(Client.getUsername());
                continue;
            }

            System.out.println("[Server]: " + response);

            if (response.startsWith("Authenticated")){
                if (Client.getRoom() != null) {
                    out.println("/join " + Client.getRoom());
                }
                return true;
            }
            else if (response.startsWith("Invalid") || response.startsWith("User already")) return false;
            else if (response.startsWith("Enter password")) {
                String token = getToken();
                if (token != null) {
                    out.println(token);
                    continue;
                }
            }

            String input = scanner.nextLine();
            if(response.startsWith("Enter username") && flag == 0){
                Client.setUsername(input);
            }

            out.println(input);
        }
        return false;
    }

    private static String getToken() {
        String token = null;
        File tokenFile = new File("client/" + Client.getUsername() + ".tok");
        if(tokenFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(tokenFile))) {
                token = reader.readLine();
            } catch (IOException e) {
                System.err.println("[TokenManager] Failed to read token file: " + e.getMessage());
            }
        }
        return token;
    }
}
