package server;

import model.User;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class UserStorage {

    private static final Map<String, User> users = new HashMap<>();
    private static final ReentrantLock usersLock = new ReentrantLock();
    private static final String CREDENTIALS_FILE = "server/users.txt";

    static {
        loadUsersFromFile();
    }

    public static void loadUsersFromFile(){
        File file = new File(CREDENTIALS_FILE);
        if (!file.exists()) {
            System.err.println("[AuthHandler] users.txt not found in: " + file.getAbsolutePath());
            return;
        }

        try(BufferedReader reader = new BufferedReader(new FileReader(file))){
            String line;
            while((line = reader.readLine()) != null){
                String[] parts = line.split(":",2);
                if(parts.length == 2){
                    String username = parts[0];
                    String password = parts[1];
                    users.put(username, new User(username, password));
                }
            }
        } catch(IOException e){
            System.err.println("[AuthHandler] Failed to load credentials." + e.getMessage());
        }
    }

    private static void saveUsersToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CREDENTIALS_FILE))) {
            for (User user : users.values()) {
                writer.println(user.getUsername() + ":" + user.getPassword());
            }
        } catch (IOException e) {
            System.err.println("[UserStorage] Failed to save users: " + e.getMessage());
        }
    }

    public static void registerUser(String username, String password) {
        if (users.containsKey(username)) return;
        usersLock.lock();
        try {
            users.put(username, new User(username, password));
        } finally {
            usersLock.unlock();
        }
        System.out.println("[UserStorage] user -" + username + "- registered.");
        saveUsersToFile();
    }

    public static User getUser(String username){
        User user;
        usersLock.lock();
        try {
            user = users.get(username);
        } finally {
            usersLock.unlock();
        }
        return user;
    }
}
