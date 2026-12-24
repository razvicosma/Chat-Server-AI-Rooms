package client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;
import javax.net.ssl.*;

public class RoomSelectionUI {
    public static int run(SSLSocket socket) {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in);

            System.out.println("Welcome to the main menu! \nType /list, /create <name>, /createai <room-name> <prompt>, /join <name> or /logout");

            while (true) {
                String input = scanner.nextLine();
                out.println(input);

                String response = in.readLine();
                if (response == null) return -1;

                System.out.println("[Server]: " + response);

                if (response.startsWith("Joined room")){
                    String[] parts = response.split(" ");
                    Client.setRoom(parts[parts.length - 1]);
                    return 1;
                }

                else if (response.contains("Logged out")) return 2;
            }

        } catch (IOException e) {
            System.out.println("[Client] Connection is down");
            return -2;
        }
    }
}