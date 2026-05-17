package com.example;

public class Book extends LibraryItem {

    private String author;
    private String genre;
    private int pages;

    public Book(String id, String title, String author, String genre, int pages, boolean isAvailable) {
        super(id, title, isAvailable);
        this.author = author;
        this.genre = genre;
        this.pages = pages;
    }

    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public int getPages() { return pages; }

    @Override
    public void display() {
        System.out.println("[BOK] " + getTitle() + " | Författare: " + author +
            " | Genre: " + genre + " | Sidor: " + pages +
            " | Tillgänglig: " + (isAvailable() ? "Ja" : "Nej"));
    }
}
