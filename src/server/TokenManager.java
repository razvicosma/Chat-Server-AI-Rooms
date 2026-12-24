package server;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class TokenManager {

    private static final Map<String, String> tokens = new HashMap<>();
    private static final ReentrantLock tokensLock = new ReentrantLock();

    protected static void saveTokenToFile(String username, String token) {
        File file = new File("client/" + username + ".tok");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(token);
        } catch (IOException e) {
            System.err.println("[TokenManager] Failed to write token file for user " + username + ": " + e.getMessage());
        }
    }

    protected static String generateToken(String username) {
        String token = UUID.randomUUID().toString() + ":" + System.currentTimeMillis();
        tokensLock.lock();
        try {
            tokens.put(token, username);
        } finally {
            tokensLock.unlock();
        }
        TokenManager.saveTokenToFile(username, token);
        return token;
    }

    protected static boolean isValidToken(String token) {
        tokensLock.lock();
        try {
            return tokens.containsKey(token) && (System.currentTimeMillis() - Long.parseLong(token.split(":")[1]) <= 180000); // 180 seconds = 3 minutes
        } finally {
            tokensLock.unlock();
        }
    }

    protected static void deleteTokenFile(String username) {
        File file = new File("client/" + username + ".tok");
        if(file.exists())
            file.delete();
    }

    protected static boolean isToken(String input) {
        if (input == null) return false;

        String[] parts = input.split(":");
        if (parts.length != 2) return false;

        try {
            UUID.fromString(parts[0]); // validate UUID
            Long.parseLong(parts[1]);  // validate timestamp
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
