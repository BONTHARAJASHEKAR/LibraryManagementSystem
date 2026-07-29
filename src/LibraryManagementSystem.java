
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class LibraryManagementSystem {

    // ================= CUSTOM EXCEPTIONS =================
    static class BookNotFoundException extends Exception {
        public BookNotFoundException(String message) { super(message); }
    }

    static class BookNotAvailableException extends Exception {
        public BookNotAvailableException(String message) { super(message); }
    }

    // ================= ABSTRACTION + INHERITANCE =================
    // Abstract base class - defines what every item must be able to do
    static abstract class LibraryItem {
        protected String id;
        protected String title;
        protected boolean isIssued;

        public LibraryItem(String id, String title) {
            this.id = id;
            this.title = title;
            this.isIssued = false;
        }

        // Abstract method - each subclass implements its own rule
        public abstract int getMaxIssueDays();

        // Shared method - reused by every subclass (no need to repeat)
        public void displaySummary() {
            System.out.println(id + " | " + title + " | Issued: " + isIssued
                    + " | Max days: " + getMaxIssueDays());
        }

        public String getId() { return id; }
        public String getTitle() { return title; }
        public boolean isIssued() { return isIssued; }
        public void setIssued(boolean issued) { this.isIssued = issued; }
    }

    // ---- Inheritance: Book extends LibraryItem ----
    static class Book extends LibraryItem {
        private String author;

        public Book(String id, String title, String author) {
            super(id, title); // calls LibraryItem's constructor - ENCAPSULATION preserved
            this.author = author;
        }

        @Override
        public int getMaxIssueDays() {
            return 14; // books can be issued for 14 days
        }

        public String getAuthor() { return author; }

        @Override
        public String toString() {
            return title + " by " + author + " [" + id + "]" + (isIssued ? " (Issued)" : " (Available)");
        }
    }

    // ---- Another subclass: Magazine, different rule (POLYMORPHISM in action) ----
    static class Magazine extends LibraryItem {
        private int issueNumber;

        public Magazine(String id, String title, int issueNumber) {
            super(id, title);
            this.issueNumber = issueNumber;
        }

        @Override
        public int getMaxIssueDays() {
            return 7; // magazines only for 7 days
        }

        @Override
        public String toString() {
            return title + " (Issue #" + issueNumber + ") [" + id + "]" + (isIssued ? " (Issued)" : " (Available)");
        }
    }

    // ================= GENERICS =================
    // A generic repository that can store ANY type extending LibraryItem
    static class Repository<T extends LibraryItem> {
        private Map<String, T> items = new HashMap<>();

        public void add(T item) {
            items.put(item.getId(), item);
        }

        public T findById(String id) throws BookNotFoundException {
            T item = items.get(id);
            if (item == null) {
                throw new BookNotFoundException("No item found with ID: " + id);
            }
            return item;
        }

        public Collection<T> getAll() {
            return items.values();
        }

        public int count() {
            return items.size();
        }
    }

    // ================= LIBRARY SERVICE (business logic) =================
    static class Library {
        private Repository<LibraryItem> repository = new Repository<>();
        private List<String> transactionLog = new ArrayList<>();

        public void addItem(LibraryItem item) {
            repository.add(item);
            log("Added: " + item.getTitle());
        }

        public void issueItem(String id) throws BookNotFoundException, BookNotAvailableException {
            LibraryItem item = repository.findById(id); // may throw BookNotFoundException
            if (item.isIssued()) {
                throw new BookNotAvailableException(item.getTitle() + " is already issued");
            }
            item.setIssued(true);
            log("Issued: " + item.getTitle() + " (max " + item.getMaxIssueDays() + " days)");
            System.out.println("Issued successfully: " + item.getTitle()
                    + " | Return within " + item.getMaxIssueDays() + " days");
        }

        public void returnItem(String id) throws BookNotFoundException {
            LibraryItem item = repository.findById(id);
            item.setIssued(false);
            log("Returned: " + item.getTitle());
            System.out.println("Returned successfully: " + item.getTitle());
        }

        // Polymorphism: works the same regardless of Book or Magazine underneath
        public void showAllItems() {
            System.out.println("\n---- All Library Items ----");
            for (LibraryItem item : repository.getAll()) {
                item.displaySummary();
            }
        }

        // Uses Collections + Strings: search by keyword in title
        public List<LibraryItem> search(String keyword) {
            List<LibraryItem> results = new ArrayList<>();
            for (LibraryItem item : repository.getAll()) {
                if (item.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                    results.add(item);
                }
            }
            return results;
        }

        private void log(String action) {
            transactionLog.add(action);
        }

        // File I/O: persist the transaction log to disk
        public void saveLogToFile(String fileName) {
            try {
                Files.write(Paths.get(fileName), transactionLog);
                System.out.println("\nTransaction log saved to " + fileName);
            } catch (IOException e) {
                System.out.println("Failed to save log: " + e.getMessage());
            }
        }

        public void printLogFromFile(String fileName) {
            System.out.println("\n---- Reading Log Back From File ----");
            try {
                List<String> lines = Files.readAllLines(Paths.get(fileName));
                int i = 1;
                for (String line : lines) {
                    System.out.println(i++ + ". " + line);
                }
            } catch (IOException e) {
                System.out.println("Failed to read log: " + e.getMessage());
            }
        }
    }

    // ================= MAIN: putting it all together =================
    public static void main(String[] args) {
        Library library = new Library();

        // ---- Adding items (OOP: two different subclasses, same parent type) ----
        library.addItem(new Book("B001", "Effective Java", "Joshua Bloch"));
        library.addItem(new Book("B002", "Clean Code", "Robert Martin"));
        library.addItem(new Magazine("M001", "National Geographic", 245));

        library.showAllItems();

        // ---- Issuing items (Exception handling) ----
        System.out.println("\n---- Issuing Items ----");
        try {
            library.issueItem("B001");
            library.issueItem("B001"); // will throw BookNotAvailableException - already issued
        } catch (BookNotFoundException | BookNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try {
            library.issueItem("M999"); // will throw BookNotFoundException - doesn't exist
        } catch (BookNotFoundException | BookNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // ---- Returning an item ----
        System.out.println("\n---- Returning Items ----");
        try {
            library.returnItem("B001");
        } catch (BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // ---- Searching (Strings + Collections) ----
        System.out.println("\n---- Search Results for 'Clean' ----");
        List<LibraryItem> results = library.search("Clean");
        for (LibraryItem item : results) {
            System.out.println("Found: " + item);
        }

        library.showAllItems();

        // ---- File I/O: persist and reload transaction history ----
        library.saveLogToFile("library_transactions.txt");
        library.printLogFromFile("library_transactions.txt");
    }
}