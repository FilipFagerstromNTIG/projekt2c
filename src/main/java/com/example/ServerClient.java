package com.example;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ServerClient {

    private final String baseUrl;

    public ServerClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    private String sendRequest(String urlStr, String method, String body) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        if (body != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }

        int status = conn.getResponseCode();
        if (status >= 400) {
            throw new IOException("HTTP " + status);
        }

        InputStream stream = conn.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        reader.close();
        conn.disconnect();
        return sb.toString();
    }

    private JsonArray parseArray(String json, String key) {
        if (json == null || json.isEmpty()) return new JsonArray();
        if (json.trim().startsWith("[")) {
            return JsonParser.parseString(json).getAsJsonArray();
        }
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        return root.has(key) ? root.getAsJsonArray(key) : new JsonArray();
    }

    public List<Book> fetchBooks() {
        List<Book> list = new ArrayList<>();
        try {
            String json = sendRequest(baseUrl + "/books", "GET", null);
            JsonArray arr = parseArray(json, "books");
            for (int i = 0; i < arr.size(); i++) {
                JsonObject o = arr.get(i).getAsJsonObject();
                list.add(new Book(
                    o.get("id").getAsString(),
                    o.get("title").getAsString(),
                    o.get("author").getAsString(),
                    o.get("genre").getAsString(),
                    o.get("pages").getAsInt(),
                    o.get("isAvailable").getAsBoolean()
                ));
            }
        } catch (IOException e) {
            System.out.println("Fel vid hämtning av böcker: " + e.getMessage());
        }
        return list;
    }

    public Book fetchBookById(String id) {
        try {
            String json = sendRequest(baseUrl + "/books/" + id, "GET", null);
            JsonObject o = JsonParser.parseString(json).getAsJsonObject();
            return new Book(
                o.get("id").getAsString(),
                o.get("title").getAsString(),
                o.get("author").getAsString(),
                o.get("genre").getAsString(),
                o.get("pages").getAsInt(),
                o.get("isAvailable").getAsBoolean()
            );
        } catch (IOException e) {
            System.out.println("Bok med ID " + id + " hittades inte: " + e.getMessage());
            return null;
        }
    }

    public List<Magazine> fetchMagazines() {
        List<Magazine> list = new ArrayList<>();
        try {
            String json = sendRequest(baseUrl + "/magazines", "GET", null);
            JsonArray arr = parseArray(json, "magazines");
            for (int i = 0; i < arr.size(); i++) {
                JsonObject o = arr.get(i).getAsJsonObject();
                list.add(new Magazine(
                    o.get("id").getAsString(),
                    o.get("title").getAsString(),
                    o.get("issueNumber").getAsInt(),
                    o.get("category").getAsString(),
                    o.get("publishedYear").getAsInt(),
                    o.get("isAvailable").getAsBoolean()
                ));
            }
        } catch (IOException e) {
            System.out.println("Fel vid hämtning av tidningar: " + e.getMessage());
        }
        return list;
    }

    public Magazine fetchMagazineById(String id) {
        try {
            String json = sendRequest(baseUrl + "/magazines/" + id, "GET", null);
            JsonObject o = JsonParser.parseString(json).getAsJsonObject();
            return new Magazine(
                o.get("id").getAsString(),
                o.get("title").getAsString(),
                o.get("issueNumber").getAsInt(),
                o.get("category").getAsString(),
                o.get("publishedYear").getAsInt(),
                o.get("isAvailable").getAsBoolean()
            );
        } catch (IOException e) {
            System.out.println("Tidning med ID " + id + " hittades inte: " + e.getMessage());
            return null;
        }
    }

    public List<User> fetchUsers() {
        List<User> list = new ArrayList<>();
        try {
            String json = sendRequest(baseUrl + "/users", "GET", null);
            JsonArray arr = parseArray(json, "users");
            for (int i = 0; i < arr.size(); i++) {
                JsonObject o = arr.get(i).getAsJsonObject();
                list.add(new User(
                    o.get("id").getAsString(),
                    o.get("name").getAsString(),
                    o.get("email").getAsString()
                ));
            }
        } catch (IOException e) {
            System.out.println("Fel vid hämtning av användare: " + e.getMessage());
        }
        return list;
    }

    public User fetchUserById(String id) {
        try {
            String json = sendRequest(baseUrl + "/users/" + id, "GET", null);
            JsonObject o = JsonParser.parseString(json).getAsJsonObject();
            return new User(
                o.get("id").getAsString(),
                o.get("name").getAsString(),
                o.get("email").getAsString()
            );
        } catch (IOException e) {
            System.out.println("Användare med ID " + id + " hittades inte: " + e.getMessage());
            return null;
        }
    }

    public List<SuspendedUser> fetchSuspendedUsers() {
        List<SuspendedUser> list = new ArrayList<>();
        try {
            String json = sendRequest(baseUrl + "/suspendedUsers", "GET", null);
            JsonArray arr = parseArray(json, "suspendedUsers");
            for (int i = 0; i < arr.size(); i++) {
                JsonObject o = arr.get(i).getAsJsonObject();
                list.add(new SuspendedUser(
                    o.get("id").getAsString(),
                    o.get("userId").getAsString()
                ));
            }
        } catch (IOException e) {
            System.out.println("Fel vid hämtning av avstängda: " + e.getMessage());
        }
        return list;
    }

    public boolean createBook(String title, String author, String genre, int pages) {
        String body = "{\"title\":\"" + title + "\",\"author\":\"" + author +
            "\",\"genre\":\"" + genre + "\",\"pages\":" + pages + ",\"isAvailable\":true}";
        try {
            sendRequest(baseUrl + "/books", "POST", body);
            return true;
        } catch (IOException e) {
            System.out.println("Fel vid skapande av bok: " + e.getMessage());
            return false;
        }
    }

    public boolean createMagazine(String title, int issueNumber, String category, int publishedYear) {
        String body = "{\"title\":\"" + title + "\",\"issueNumber\":" + issueNumber +
            ",\"category\":\"" + category + "\",\"publishedYear\":" + publishedYear + ",\"isAvailable\":true}";
        try {
            sendRequest(baseUrl + "/magazines", "POST", body);
            return true;
        } catch (IOException e) {
            System.out.println("Fel vid skapande av tidning: " + e.getMessage());
            return false;
        }
    }

    public boolean createUser(String name, String email) {
        String body = "{\"name\":\"" + name + "\",\"email\":\"" + email + "\"}";
        try {
            sendRequest(baseUrl + "/users", "POST", body);
            return true;
        } catch (IOException e) {
            System.out.println("Fel vid skapande av användare: " + e.getMessage());
            return false;
        }
    }

    public boolean createSuspendedUser(String userId) {
        String body = "{\"userId\":\"" + userId + "\"}";
        try {
            sendRequest(baseUrl + "/suspendedUsers", "POST", body);
            return true;
        } catch (IOException e) {
            System.out.println("Fel vid avstängning av användare: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteBookByTitle(String title) {
        List<Book> all = fetchBooks();
        for (Book b : all) {
            if (b.getTitle().equalsIgnoreCase(title)) {
                try {
                    sendRequest(baseUrl + "/books/" + b.getId(), "DELETE", null);
                    return true;
                } catch (IOException e) {
                    System.out.println("Fel vid borttagning av bok: " + e.getMessage());
                    return false;
                }
            }
        }
        System.out.println("Ingen bok med titeln \"" + title + "\" hittades.");
        return false;
    }

    public boolean deleteMagazineByTitle(String title) {
        List<Magazine> all = fetchMagazines();
        for (Magazine m : all) {
            if (m.getTitle().equalsIgnoreCase(title)) {
                try {
                    sendRequest(baseUrl + "/magazines/" + m.getId(), "DELETE", null);
                    return true;
                } catch (IOException e) {
                    System.out.println("Fel vid borttagning av tidning: " + e.getMessage());
                    return false;
                }
            }
        }
        System.out.println("Ingen tidning med titeln \"" + title + "\" hittades.");
        return false;
    }

    public boolean deleteUserByEmail(String email) {
        List<User> all = fetchUsers();
        for (User u : all) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                try {
                    sendRequest(baseUrl + "/users/" + u.getId(), "DELETE", null);
                    return true;
                } catch (IOException e) {
                    System.out.println("Fel vid borttagning av användare: " + e.getMessage());
                    return false;
                }
            }
        }
        System.out.println("Ingen användare med e-posten \"" + email + "\" hittades.");
        return false;
    }

    public boolean deleteSuspendedById(String id) {
        try {
            sendRequest(baseUrl + "/suspendedUsers/" + id, "DELETE", null);
            return true;
        } catch (IOException e) {
            System.out.println("Fel vid borttagning av avstängd: " + e.getMessage());
            return false;
        }
    }

    public Book findBookByTitle(String title) {
        for (Book b : fetchBooks()) {
            if (b.getTitle().equalsIgnoreCase(title)) return b;
        }
        return null;
    }

    public Magazine findMagazineByTitle(String title) {
        for (Magazine m : fetchMagazines()) {
            if (m.getTitle().equalsIgnoreCase(title)) return m;
        }
        return null;
    }

    public User findUserByEmail(String email) {
        for (User u : fetchUsers()) {
            if (u.getEmail().equalsIgnoreCase(email)) return u;
        }
        return null;
    }
}
