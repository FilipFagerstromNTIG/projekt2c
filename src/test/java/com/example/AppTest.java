package com.example;

import org.junit.Test;
import static org.junit.Assert.*;

public class AppTest {

    @Test
    public void bookCompareTo() {
        Book a = new Book("1", "Alfa", "Auth", "Crime", 100, true);
        Book b = new Book("2", "Beta", "Auth", "Crime", 200, true);
        assertTrue(a.compareTo(b) < 0);
    }

    @Test
    public void magazineCompareTo() {
        Magazine a = new Magazine("1", "Alfa", 1, "Tech", 2024, true);
        Magazine b = new Magazine("2", "Beta", 2, "Tech", 2025, true);
        assertTrue(a.compareTo(b) < 0);
    }

    @Test
    public void userCompareTo() {
        User a = new User("1", "Anna", "anna@test.se");
        User b = new User("2", "Björn", "bjorn@test.se");
        assertTrue(a.compareTo(b) < 0);
    }
}
