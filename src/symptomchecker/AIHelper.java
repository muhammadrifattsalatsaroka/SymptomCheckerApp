package symptomchecker;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AIHelper {
    private static final String DEFAULT_ENDPOINT =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";
    private static final String DISCLAIMER =
            "\n\n[Disclaimer: Preliminary informational guidance only. This does not replace a licensed doctor's diagnosis.]";

    private final String configFile;
    private final String logFile;

    public AIHelper() {
        this("config.txt", "ai_log.txt");
    }

    public AIHelper(String configFile, String logFile) {
        this.configFile = configFile;
        this.logFile = logFile;
    }

    public String analyzeSymptoms(String symptoms, int severity, double temperature, String pastHistory)
            throws AIServiceException {
        String prompt = "You are a helpful health companion assistant. Provide concise:\n"
                + "1) Possible non-emergency explanations\n"
                + "2) Urgency level (Self-care / Monitor at home vs. See a campus clinic doctor soon)\n"
                + "3) Practical care & warning signs.\n"
                + "Current Symptoms: " + symptoms + "\n"
                + "Severity (1-10): " + severity + "\n"
                + "Temperature: " + temperature + " C\n"
                + "Past Context:\n" + pastHistory;
        return ask(prompt);
    }

    public String summarizePatientCase(String patientId, String historySummary) throws AIServiceException {
        String prompt = "Summarize the following multi-entry symptom log for a clinic doctor in 3-4 concise bullet points, "
                + "highlighting trends, severity/temperature patterns, and follow-up points:\n"
                + "Patient ID: " + patientId + "\n" + historySummary;
        return ask(prompt);
    }

    public String ask(String prompt) throws AIServiceException {
        String apiKey = readApiKey();
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.contains("YOUR_API_KEY")) {
            throw new AIServiceException("API key is missing in " + configFile + ". Please add your key and try again.");
        }

        HttpURLConnection conn = null;
        try {
            URL url = java.net.URI.create(DEFAULT_ENDPOINT + "?key=" + apiKey.trim()).toURL();
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(20000);
            conn.setDoOutput(true);

            String jsonBody = "{\"contents\":[{\"parts\":[{\"text\":\"" + escapeJson(prompt) + "\"}]}]}";
            byte[] payload = jsonBody.getBytes(StandardCharsets.UTF_8);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload);
            }

            int status = conn.getResponseCode();
            InputStream stream = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
            String rawResponse = readStream(stream);

            if (status < 200 || status >= 300) {
                throw new AIServiceException("AI API returned HTTP " + status + ": " + rawResponse);
            }

            String reply = extractTextFromJson(rawResponse);
            if (reply == null || reply.trim().isEmpty()) {
                throw new AIServiceException("AI response did not contain readable text.");
            }

            String finalOutput = reply.trim() + DISCLAIMER;
            appendToLog(prompt, finalOutput);
            return finalOutput;

        } catch (AIServiceException e) {
            throw e;
        } catch (IOException e) {
            throw new AIServiceException("Unable to reach AI service (check internet/Wi-Fi connection): " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public String buildOfflineFallbackAdvice(String symptoms, int severity, double temperature) {
        String urgency = (severity >= 7 || temperature >= 38.5)
                ? "See a campus clinic doctor soon (elevated severity/temperature)."
                : "Monitor at home and rest; visit the clinic if symptoms worsen.";
        return "Offline Fallback Guidance:\n"
                + "- Logged Symptoms: " + symptoms + " (Severity " + severity + "/10, Temp " + temperature + "°C)\n"
                + "- Suggested Urgency: " + urgency + "\n"
                + "- General Care: Stay hydrated, rest, and track temperature changes."
                + DISCLAIMER;
    }

    private String readApiKey() throws AIServiceException {
        File file = new File(configFile);
        if (!file.exists()) {
            throw new AIServiceException("Configuration file '" + configFile + "' not found.");
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (trimmed.startsWith("API_KEY=")) {
                    return trimmed.substring("API_KEY=".length()).trim();
                }
                return trimmed;
            }
            return "";
        } catch (IOException e) {
            throw new AIServiceException("Failed to read " + configFile + ": " + e.getMessage(), e);
        }
    }

    private String readStream(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    // String indexOf/substring JSON text extractor
    private String extractTextFromJson(String json) {
        String marker = "\"text\"";
        int keyIdx = json.indexOf(marker);
        if (keyIdx == -1) {
            return null;
        }
        int colonIdx = json.indexOf(":", keyIdx + marker.length());
        if (colonIdx == -1) {
            return null;
        }
        int firstQuote = json.indexOf("\"", colonIdx + 1);
        if (firstQuote == -1) {
            return null;
        }

        StringBuilder out = new StringBuilder();
        boolean escaped = false;
        for (int i = firstQuote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                if (c == 'n') out.append('\n');
                else if (c == 'r') out.append('\r');
                else if (c == 't') out.append('\t');
                else out.append(c);
                escaped = false;
            } else {
                if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    break;
                } else {
                    out.append(c);
                }
            }
        }
        return out.toString();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r\n", "\\n")
                .replace("\n", "\\n")
                .replace("\r", "\\n");
    }

    private void appendToLog(String prompt, String response) {
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try (PrintWriter writer = new PrintWriter(new FileWriter(logFile, true))) {
            writer.println("==== [" + stamp + "] ====");
            writer.println("PROMPT: " + prompt.replace("\n", " | "));
            writer.println("RESPONSE: " + response);
            writer.println();
        } catch (IOException e) {
            System.err.println("Could not write to " + logFile + ": " + e.getMessage());
        }
    }
}