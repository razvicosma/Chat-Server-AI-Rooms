package server;

import model.Room;

import java.io.PrintWriter;

public class AIRoomHandler {
// docker run -d -v ollama:/root/.ollama -p 11434:11434 --name ollama ollama/ollama
    public static void handle(Room room, String userMessage) {
        room.addMessage(userMessage);

        Thread.startVirtualThread(() -> {
            StringBuilder context = new StringBuilder(room.getPrompt()).append("\n");

            for (String msg : room.getMessageHistory()) {
                context.append(msg).append("\n");
            }

            String botReply = OllamaClient.queryLLM(context.toString()).trim();
            String fullReply = "Bot: " + botReply;

            //room.addMessage(fullReply); //todo check if we want this or not
            MessageDispatcher.broadcast(room.getName(), fullReply, null);
        });
    }
}
