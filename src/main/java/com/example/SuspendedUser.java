package com.example;

public class SuspendedUser {

    private String id;
    private String userId;

    public SuspendedUser(String id, String userId) {
        this.id = id;
        this.userId = userId;
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }

    public void display() {
        System.out.println("[AVSTÄNGD] Post-ID: " + id + " | Användar-ID: " + userId);
    }
}
