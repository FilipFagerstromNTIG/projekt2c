package com.example;

import java.util.*;

public class App {

    private static final String SERVER_URL = "http://10.151.168.5:3106";
    private static final Scanner scanner = new Scanner(System.in);
    private static final ServerClient client = new ServerClient(SERVER_URL);

    public static void main(String[] args) {
        System.out.println("=== LibSys C - Bibliotekshanteringssystem ===");
        boolean running = true;
        while (running) {
            printMainMenu();
            switch (readLine()) {
                case "1": handleFetch();       break;
                case "2": handleCreate();      break;
                case "3": handleFind();        break;
                case "4": handleDelete();      break;
                case "5": handlePrintSorted(); break;
                case "6": handleCanBorrow();   break;
                case "7":
                    running = false;
                    System.out.println("Avslutar LibSys. Hej då!");
                    break;
                default:
                    System.out.println("Ogiltigt val. Ange 1-7.");
            }
        }
        scanner.close();
    }

    private static void printMainMenu() {
        System.out.println("\n=== HUVUDMENY ===");
        System.out.println("1. Hämta");
        System.out.println("2. Skapa");
        System.out.println("3. Hitta");
        System.out.println("4. Ta bort");
        System.out.println("5. Skriv ut sorterat");
        System.out.println("6. Kolla lånerättighet");
        System.out.println("7. Avsluta");
        System.out.print("Val: ");
    }

    // --- HÄMTA ---

    private static void handleFetch() {
        boolean running = true;
        while (running) {
            System.out.println("\n-- Hämta --");
            System.out.println("1. Alla böcker");
            System.out.println("2. Alla tidningar");
            System.out.println("3. Alla användare");
            System.out.println("4. Alla avstängda");
            System.out.println("5. Enskild bok (ID)");
            System.out.println("6. Enskild tidning (ID)");
            System.out.println("7. Enskild användare (ID)");
            System.out.println("0. Tillbaka");
            System.out.print("Val: ");
            switch (readLine()) {
                case "1":
                    fetchAndPrint(client.fetchBooks());
                    break;
                case "2":
                    fetchAndPrint(client.fetchMagazines());
                    break;
                case "3":
                    fetchAndPrint(client.fetchUsers());
                    break;
                case "4":
                    fetchAndPrint(client.fetchSuspendedUsers());
                    break;
                case "5":
                    System.out.print("Ange bok-ID: ");
                    Book b = client.fetchBookById(readLine());
                    if (b != null) b.display(); else System.out.println("Hittades inte.");
                    break;
                case "6":
                    System.out.print("Ange tidnings-ID: ");
                    Magazine m = client.fetchMagazineById(readLine());
                    if (m != null) m.display(); else System.out.println("Hittades inte.");
                    break;
                case "7":
                    System.out.print("Ange användar-ID: ");
                    User u = client.fetchUserById(readLine());
                    if (u != null) u.display(); else System.out.println("Hittades inte.");
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val.");
            }
        }
    }

    private static <T> void fetchAndPrint(List<T> list) {
        if (list.isEmpty()) {
            System.out.println("Inga poster hittades.");
        } else {
            for (T item : list) {
                if (item instanceof Book)          ((Book) item).display();
                else if (item instanceof Magazine) ((Magazine) item).display();
                else if (item instanceof User)     ((User) item).display();
                else if (item instanceof SuspendedUser) ((SuspendedUser) item).display();
            }
            System.out.println("(" + list.size() + " poster)");
        }
    }

    // --- SKAPA ---

    private static void handleCreate() {
        boolean running = true;
        while (running) {
            System.out.println("\n-- Skapa --");
            System.out.println("1. Ny bok");
            System.out.println("2. Ny tidning");
            System.out.println("3. Ny användare");
            System.out.println("4. Ny avstängning");
            System.out.println("0. Tillbaka");
            System.out.print("Val: ");
            switch (readLine()) {
                case "1": createBook();          break;
                case "2": createMagazine();      break;
                case "3": createUser();          break;
                case "4": createSuspendedUser(); break;
                case "0": running = false;       break;
                default:  System.out.println("Ogiltigt val.");
            }
        }
    }

    private static void createBook() {
        System.out.println("-- Ny bok --");
        System.out.print("Titel: ");       String title  = readLine();
        System.out.print("Författare: ");  String author = readLine();
        System.out.print("Genre: ");       String genre  = readLine();
        System.out.print("Antal sidor: "); int pages     = readInt();
        if (client.createBook(title, author, genre, pages)) {
            System.out.println("Bok skapad på servern.");
        }
    }

    private static void createMagazine() {
        System.out.println("-- Ny tidning --");
        System.out.print("Titel: ");        String title        = readLine();
        System.out.print("Nummer: ");       int issueNumber     = readInt();
        System.out.print("Kategori: ");     String category     = readLine();
        System.out.print("Utgivningsår: "); int publishedYear   = readInt();
        if (client.createMagazine(title, issueNumber, category, publishedYear)) {
            System.out.println("Tidning skapad på servern.");
        }
    }

    private static void createUser() {
        System.out.println("-- Ny användare --");
        System.out.print("Namn: ");    String name  = readLine();
        System.out.print("E-post: ");  String email = readLine();
        if (client.createUser(name, email)) {
            System.out.println("Användare skapad på servern.");
        }
    }

    private static void createSuspendedUser() {
        System.out.println("-- Ny avstängning --");
        System.out.print("Användar-ID att stänga av: ");
        String userId = readLine();
        if (client.createSuspendedUser(userId)) {
            System.out.println("Användare " + userId + " är nu avstängd.");
        }
    }

    // --- HITTA ---

    private static void handleFind() {
        boolean running = true;
        while (running) {
            System.out.println("\n-- Hitta --");
            System.out.println("1. Bok via titel");
            System.out.println("2. Tidning via titel");
            System.out.println("3. Användare via e-post");
            System.out.println("0. Tillbaka");
            System.out.print("Val: ");
            switch (readLine()) {
                case "1":
                    System.out.print("Titel: ");
                    Book book = client.findBookByTitle(readLine());
                    if (book != null) book.display(); else System.out.println("Ingen bok hittades.");
                    break;
                case "2":
                    System.out.print("Titel: ");
                    Magazine mag = client.findMagazineByTitle(readLine());
                    if (mag != null) mag.display(); else System.out.println("Ingen tidning hittades.");
                    break;
                case "3":
                    System.out.print("E-post: ");
                    User user = client.findUserByEmail(readLine());
                    if (user != null) user.display(); else System.out.println("Ingen användare hittades.");
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val.");
            }
        }
    }

    // --- TA BORT ---

    private static void handleDelete() {
        boolean running = true;
        while (running) {
            System.out.println("\n-- Ta bort --");
            System.out.println("1. Bok via titel");
            System.out.println("2. Tidning via titel");
            System.out.println("3. Användare via e-post");
            System.out.println("4. Avstängd via ID");
            System.out.println("0. Tillbaka");
            System.out.print("Val: ");
            switch (readLine()) {
                case "1":
                    System.out.print("Titel: ");
                    if (client.deleteBookByTitle(readLine())) System.out.println("Bok borttagen.");
                    break;
                case "2":
                    System.out.print("Titel: ");
                    if (client.deleteMagazineByTitle(readLine())) System.out.println("Tidning borttagen.");
                    break;
                case "3":
                    System.out.print("E-post: ");
                    if (client.deleteUserByEmail(readLine())) System.out.println("Användare borttagen.");
                    break;
                case "4":
                    System.out.print("Post-ID: ");
                    if (client.deleteSuspendedById(readLine())) System.out.println("Avstängning borttagen.");
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val.");
            }
        }
    }

    // --- SKRIV UT SORTERAT ---

    private static void handlePrintSorted() {
        boolean running = true;
        while (running) {
            System.out.println("\n-- Skriv ut sorterat --");
            System.out.println("1. Böcker (titel A-Ö)");
            System.out.println("2. Tidningar (titel A-Ö)");
            System.out.println("3. Användare (namn A-Ö)");
            System.out.println("0. Tillbaka");
            System.out.print("Val: ");
            switch (readLine()) {
                case "1":
                    List<Book> books = client.fetchBooks();
                    Collections.sort(books);
                    System.out.println("\n=== BÖCKER (sorterade) ===");
                    books.forEach(Book::display);
                    break;
                case "2":
                    List<Magazine> mags = client.fetchMagazines();
                    Collections.sort(mags);
                    System.out.println("\n=== TIDNINGAR (sorterade) ===");
                    mags.forEach(Magazine::display);
                    break;
                case "3":
                    List<User> users = client.fetchUsers();
                    Collections.sort(users);
                    System.out.println("\n=== ANVÄNDARE (sorterade) ===");
                    users.forEach(User::display);
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val.");
            }
        }
    }

    // --- KOLLA LÅNERÄTTIGHET ---

    private static void handleCanBorrow() {
        System.out.print("Ange e-postadress: ");
        String email = readLine();

        User user = client.findUserByEmail(email);
        if (user == null) {
            System.out.println("Ingen användare med den e-postadressen hittades.");
            return;
        }

        List<SuspendedUser> suspendedList = client.fetchSuspendedUsers();
        Set<String> suspendedIds = new HashSet<>();
        for (SuspendedUser su : suspendedList) {
            suspendedIds.add(su.getUserId());
        }

        if (suspendedIds.contains(user.getId())) {
            System.out.println(user.getName() + " är AVSTÄNGD och får inte låna.");
        } else {
            System.out.println(user.getName() + " har lånerättigheter och får låna.");
        }
    }

    // --- HJÄLPMETODER ---

    private static String readLine() {
        try {
            return scanner.nextLine().trim();
        } catch (Exception e) {
            return "";
        }
    }

    private static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(readLine());
            } catch (NumberFormatException e) {
                System.out.print("Ange ett giltigt heltal: ");
            }
        }
    }
}
