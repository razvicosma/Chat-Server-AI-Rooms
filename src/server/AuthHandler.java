package server;

import client.AuthClient;
import model.Room;
import model.User;

import java.io.*;
import java.net.Socket;
import java.util.*;
import javax.net.ssl.*;

public class AuthHandler {

    public static void handle(SSLSocket socket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            out.println("Enter username:");
            String username = in.readLine();

            out.println("Enter password:");
            String password = in.readLine();
            User user = null;
            String newToken = "";

            boolean tokenOK = false;
            if (TokenManager.isToken(password)) {
                if (TokenManager.isValidToken(password)) {
                    user = UserStorage.getUser(username);
                    newToken = TokenManager.generateToken(username);
                    tokenOK = true;
                }
                else{
                    out.println("Token expired, please enter password again:");
                    password = in.readLine();
                }
            }
            if (!tokenOK) {
                user = UserStorage.getUser(username);
                if (user == null) {
                    out.println("User doesn't exist");
                    return;
                }

                if (!user.isPasswordCorrect(password)) {
                    out.println("Invalid credentials.");
                    return;
                }

                if (!user.login()) {
                    out.println("User already logged in.");
                    return;
                }

                newToken = TokenManager.generateToken(username);
            }
            System.out.println("[AuthHandler] user -" + username + "- logged in.");
            out.println("Authenticated. New token: " + newToken);

            //Room interaction loop
            try {
                mainMenu(in, out, user, socket);
            } catch (IOException e) {
                System.out.println("[AuthHandler] Connection lost with user: " + user.getUsername());
                user.logout();
            }


        } catch (IOException e) {
            System.out.println("[AuthHandler] Error: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private static void mainMenu(BufferedReader in, PrintWriter out, User user, SSLSocket socket) throws IOException {
        while (true) {
            String input = in.readLine();
            if (input == null) break;
            if (input.equals("/list")) {
                List<String> roomNames = RoomManager.listRooms();
                if (roomNames.isEmpty()) {
                    out.println("No rooms available.");
                } else {
                    out.println("Available rooms: " + String.join(", ", roomNames));
                }

            } else if (input.startsWith("/logout")) {
                user.logout();
                //TokenManager.deleteTokenFile(user.getUsername()); //todo do not delete token on logout
                out.println("Logged out.");
                System.out.println(user.getUsername() + " logged out.\n");
                break;

            } else if (input.startsWith("/create ")) {
                String roomName = input.substring(8).trim();
                boolean created = RoomManager.createRoom(roomName);
                out.println(created ? "Room created." : "Room already exists.");

            } else if (input.startsWith("/join ")) {
                String roomName = input.substring(6).trim();
                if (RoomManager.roomExists(roomName)) {
                    out.println("Joined room " + roomName);
                    MessageDispatcher.joinRoom(roomName, out, user.getUsername()); //MessageDispatcher.joinRoom(roomName, out);
                    handleChat(in, out, roomName, user.getUsername(), socket);
                    MessageDispatcher.leaveRoom(roomName, out, user.getUsername()); //MessageDispatcher.leaveRoom(roomName, out);
                    //break;
                } else {
                    out.println("Room does not exist.");
                }

            }else if (input.startsWith("/createai ")) {
                // Syntax: /createai <room-name> <prompt text...> // todo add to full option list
                String[] parts = input.substring(10).trim().split(" ", 2);
                if (parts.length < 2) {
                    out.println("Usage: /createai <room-name> <prompt>");
                } else {
                    String roomName = parts[0].trim();
                    String prompt = parts[1].trim();
                    boolean created = RoomManager.createAIRoom(roomName, prompt);
                    out.println(created ? "AI Room created." : "Room already exists.");
                }
            } else {
                out.println("Unknown command.");
            }
        }
    }
    private static void handleChat(BufferedReader in, PrintWriter out, String roomName, String username, SSLSocket socket) throws IOException {
        Room roomObj = RoomManager.getRoom(roomName);
        if (roomObj == null) {
            out.println("Error: Room not found.");
            return;
        }

        while (true) {
            String line = in.readLine();

            if (line == null) {
                System.out.println("[Server] " + username + " disconnected from room: " + roomName);
                break;
            }

            if (line.equalsIgnoreCase("/leave")) {
                out.println("You left the room.");
                break;
            }

            String fullMessage = username + ": " + line;
            roomObj.addMessage(fullMessage);
            MessageDispatcher.broadcast(roomName, fullMessage, out);  // use 3-argument version

            if (roomObj.isAI()) {
                AIRoomHandler.handle(roomObj, fullMessage);
            }
        }
    }


}
