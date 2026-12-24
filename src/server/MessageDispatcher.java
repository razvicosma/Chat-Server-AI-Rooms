package server;

import java.io.PrintWriter;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class MessageDispatcher {
    private static final Map<String, Set<PrintWriter>> roomWriters = new HashMap<>();
    private static final ReentrantLock lock = new ReentrantLock();

    public static void joinRoom(String room, PrintWriter out, String username) {
        lock.lock();
        try {
            roomWriters.putIfAbsent(room, new HashSet<>());
            Set<PrintWriter> writers = roomWriters.get(room);
            for (PrintWriter writer : writers) {
                if (writer != out) {
                    writer.println("[" + username + " entered the room]");
                }
            }
            writers.add(out);
        } finally {
            lock.unlock();
        }
    }


    public static void leaveRoom(String room, PrintWriter out, String username) {
        lock.lock();
        try {
            Set<PrintWriter> writers = roomWriters.get(room);
            if (writers != null) {
                writers.remove(out);
                for (PrintWriter writer : writers) {
                    writer.println("[" + username + " left the room]");
                }
                if (writers.isEmpty()) {
                    roomWriters.remove(room);
                }
            }
        } finally {
            lock.unlock();
        }
    }

    public static void broadcast(String room, String message, PrintWriter senderOut) {
        lock.lock();
        try {
            if (roomWriters.containsKey(room)) {
                for (PrintWriter out : roomWriters.get(room)) {
                    if (out != senderOut) {
                        out.println(message);
                    }
                }
            }
        } finally {
            lock.unlock();
        }
    }

}
