package server;

import model.Room;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class RoomManager {
    private static final Map<String, Room> rooms = new HashMap<>();
    private static final ReentrantLock lock = new ReentrantLock();

    public static boolean createRoom(String name) {
        lock.lock();
        try {
            if (rooms.containsKey(name)) {
                return false;
            }
            rooms.put(name, new Room(name));
            return true;
        } finally {
            lock.unlock();
        }
    }
    public static boolean createAIRoom(String name, String prompt) {
        lock.lock();
        try {
            if (rooms.containsKey(name)) return false;
            rooms.put(name, new Room(name, true, prompt));
            return true;
        } finally {
            lock.unlock();
        }
    }

    public static List<String> listRooms() {
        lock.lock();
        try {
            return new ArrayList<>(rooms.keySet());
        } finally {
            lock.unlock();
        }
    }

    public static boolean roomExists(String name) {
        lock.lock();
        try {
            return rooms.containsKey(name);
        } finally {
            lock.unlock();
        }
    }

    public static Room getRoom(String name) {
        lock.lock();
        try {
            return rooms.get(name);
        } finally {
            lock.unlock();
        }
    }
}
