// package phonebook;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Handles reading and writing contacts to a JSON file.
 * No external libraries -- pure hand-rolled JSON serialization/deserialization.
 */
public class JsonStorage {

    private final String filePath;

    public JsonStorage(String filePath) {
        this.filePath = filePath;
    }

    // ---- Save ---------------------------------------------------------------

    public void save(List<Contact> contacts) throws IOException {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < contacts.size(); i++) {
            sb.append(toJson(contacts.get(i)));
            if (i < contacts.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        Files.write(Path.of(filePath), sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    // ---- Load ---------------------------------------------------------------

    public List<Contact> load() throws IOException {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) return new ArrayList<>();

        String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8).trim();
        if (content.isEmpty() || content.equals("[]")) return new ArrayList<>();

        return parseJsonArray(content);
    }

    // ---- Serialization ------------------------------------------------------

    private String toJson(Contact c) {
        return String.format(
            "  {\"id\":\"%s\",\"name\":\"%s\",\"phone\":\"%s\",\"email\":\"%s\",\"address\":\"%s\"}",
            escape(c.getId()),
            escape(c.getName()),
            escape(c.getPhone()),
            escape(c.getEmail()   != null ? c.getEmail()   : ""),
            escape(c.getAddress() != null ? c.getAddress() : "")
        );
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    // ---- Deserialization ----------------------------------------------------

    private List<Contact> parseJsonArray(String json) {
        List<Contact> result = new ArrayList<>();
        String inner = json.substring(json.indexOf('[') + 1, json.lastIndexOf(']')).trim();
        if (inner.isEmpty()) return result;

        for (String obj : splitJsonObjects(inner)) {
            Contact c = parseJsonObject(obj.trim());
            if (c != null) result.add(c);
        }
        return result;
    }

    private List<String> splitJsonObjects(String inner) {
        List<String> objects = new ArrayList<>();
        int depth = 0, start = 0;
        for (int i = 0; i < inner.length(); i++) {
            char ch = inner.charAt(i);
            if (ch == '{') { if (depth == 0) start = i; depth++; }
            else if (ch == '}') { depth--; if (depth == 0) objects.add(inner.substring(start, i + 1)); }
        }
        return objects;
    }

    private Contact parseJsonObject(String obj) {
        try {
            return new Contact(
                extractValue(obj, "id"),
                extractValue(obj, "name"),
                extractValue(obj, "phone"),
                extractValue(obj, "email"),
                extractValue(obj, "address")
            );
        } catch (Exception e) {
            return null;
        }
    }

    private String extractValue(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start == -1) return "";
        start += search.length();
        StringBuilder value = new StringBuilder();
        boolean escaped = false;
        for (int i = start; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (escaped) {
                if      (ch == '"')  value.append('"');
                else if (ch == '\\') value.append('\\');
                else if (ch == 'n')  value.append('\n');
                else if (ch == 'r')  value.append('\r');
                else                 value.append(ch);
                escaped = false;
            } else if (ch == '\\') {
                escaped = true;
            } else if (ch == '"') {
                break;
            } else {
                value.append(ch);
            }
        }
        return value.toString();
    }
}