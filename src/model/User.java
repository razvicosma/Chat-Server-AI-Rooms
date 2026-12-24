package model;

import java.util.concurrent.locks.ReentrantLock;

public class User {
    private final String username;
    private final String password;
    private boolean loggedIn = false;
    private final ReentrantLock lock = new ReentrantLock();

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }
    public String getPassword() {
        return password;
    }

    public boolean isPasswordCorrect(String input) {
        return password.equals(input);
    }

    public boolean login() {
        lock.lock();
        try {
            if (loggedIn) return false;
            loggedIn = true;
            return true;
        } finally {
            lock.unlock();
        }
    }

    public void logout() {
        lock.lock();
        try {
            loggedIn = false;
        } finally {
            lock.unlock();
        }
    }
}
