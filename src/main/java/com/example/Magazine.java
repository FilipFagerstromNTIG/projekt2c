package com.example;

public class Magazine extends LibraryItem {

    private int issueNumber;
    private String category;
    private int publishedYear;

    public Magazine(String id, String title, int issueNumber, String category, int publishedYear, boolean isAvailable) {
        super(id, title, isAvailable);
        this.issueNumber = issueNumber;
        this.category = category;
        this.publishedYear = publishedYear;
    }

    public int getIssueNumber() { return issueNumber; }
    public String getCategory() { return category; }
    public int getPublishedYear() { return publishedYear; }

    @Override
    public void display() {
        System.out.println("[TIDNING] " + getTitle() + " | Nr: " + issueNumber +
            " | Kategori: " + category + " | År: " + publishedYear +
            " | Tillgänglig: " + (isAvailable() ? "Ja" : "Nej"));
    }
}
