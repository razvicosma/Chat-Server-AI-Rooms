package client;

import java.io.*;
import java.net.Socket;
import javax.net.ssl.*;

public class ChatSession {
    /**
     *
     * @param socket
     * @return 0-successful, 1-disconnected
     */
    public static int run(SSLSocket socket) {
        try {
            // Set terminal to raw mode (Unix/macOS only)
            new ProcessBuilder("sh", "-c", "stty -icanon -echo < /dev/tty").inheritIO().start().waitFor();

            BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            InputStreamReader inputReader = new InputStreamReader(System.in);
            StringBuilder userInput = new StringBuilder();

            System.out.println("You have entered the chat. Type your message:");
            System.out.print("> ");
            System.out.flush();

            // Thread for receiving messages
            Thread receiverThread = Thread.startVirtualThread(() -> {
                try {
                    String line;
                    while ((line = serverIn.readLine()) != null) {
                        System.out.print("\r\033[K"); // Clear current line
                        System.out.println(line);     // Print incoming message
                        // todo if the received message is "You left the room." exit the loop cumva: ma gandesc la break
                        System.out.print("> " + userInput); // Restore user input
                        System.out.flush();
                        if (line.contains("You left the room")) {
                            Client.setRoom(null);
                            break; // Exit the input loop and return from run()
                        }
                    }
                } catch (IOException e) {
                    System.out.println("[ChatSession] Disconnected from server.\n [ChatSession] Trying again...");
                }
            });

            // Read user input character by character
            int ch;
            while ((ch = inputReader.read()) != -1) {
                if (ch == '\n' || ch == '\r') {
                    String message = userInput.toString().trim();
                    if (!message.isEmpty()) {
                        System.out.print("\r\033[K"); // Clear line
                        System.out.println(message);  // Echo own message exactly
                        out.println(message);         // Send to server
                    }
                    userInput.setLength(0);
                    System.out.print("> ");
                    System.out.flush();
                    if (message.equalsIgnoreCase("/leave")) {
                        Client.setRoom(null);
                        return 0;
                    }
                    if (!receiverThread.isAlive()) {
                        System.out.println("[ChatSession] Exiting chat due to disconnection...");
                        return 1;
                    }
                } else if (ch == 127 || ch == 8) { // Backspace support
                    if (userInput.length() > 0) {
                        userInput.setLength(userInput.length() - 1);
                        System.out.print("\r\033[K> " + userInput);
                        System.out.flush();
                    }
                } else {
                    userInput.append((char) ch);
                    System.out.print((char) ch);
                    System.out.flush();
                }
            }

        } catch (IOException | InterruptedException e) {
            System.out.println("[ChatSession] Connection is down");
        } finally {
            try {
                // Restore terminal
                new ProcessBuilder("sh", "-c", "stty sane < /dev/tty").inheritIO().start().waitFor();
            } catch (Exception ignored) {}
        }
        return 0;
    }
}
