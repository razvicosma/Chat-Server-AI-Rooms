package server;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class OllamaClient {

    public static String queryLLM(String prompt) {
        try {
            URL url = new URL("http://localhost:11434/api/generate");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");

            String body = "{\"model\": \"llama3\", \"prompt\": " + jsonEscape(prompt) + ", \"stream\": false}";
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes());
            }

            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
            }

            String json = response.toString();
//            System.out.println("[DEBUG]"+json);
            int contentIndex = json.indexOf("\"response\":\"");
            if (contentIndex != -1) {
                String raw = json.substring(contentIndex + 12);
                int end = raw.indexOf("\"");
                return raw.substring(0, end).replace("\\n", "\n");
            }

        } catch (Exception e) {
            return "[Bot Error] " + e.getMessage();
        }
        return "[Bot Error] No response.";
    }

    private static String jsonEscape(String s) {
        return "\"" + s.replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }
}
