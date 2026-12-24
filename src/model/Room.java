package model;

import java.util.ArrayList;
import java.util.List;

public class Room {
    private final String name;
    private final boolean isAI;
    private final String prompt;
    private final List<String> messageHistory; //todo check if synchronized

    public Room(String name) {
        this(name, false, null);
    }

    public Room(String name, boolean isAI, String prompt) {
        this.name = name;
        this.isAI = isAI;
        this.prompt = prompt;
        this.messageHistory = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public boolean isAI() {
        return isAI;
    }

    public String getPrompt() {
        return prompt;
    }

    public synchronized void addMessage(String message) {
        messageHistory.add(message);
    }

    public synchronized List<String> getMessageHistory() {
        return new ArrayList<>(messageHistory);
    }
}
