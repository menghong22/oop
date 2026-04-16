package LAB2;

class Book {
    String title;
    String author;
    String isbn;
    double price;
    boolean isAvailable;

    public Book(String title, String author, String isbn, double price, boolean isAvailable) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.price = price;
        this.isAvailable = isAvailable;
    }

    public void displayInfo() {
        System.out.println("Title: " + title + " | Author: " + author + " | Price: $" + price);
    }
}

public class ex11 {
    public static void main(String[] args) {
        
        Book b1 = new Book("Cat", "Dara", "123", 15.99, true);
        Book b2 = new Book("Dog", "Sokha", "124", 12.50, false);
        Book b3 = new Book("Frog", "Tola", "125", 45.00, true);

        Book[] library = {b1, b2, b3};

        System.out.println("=== Library Inventory ===");
        for (Book b : library) {
            b.displayInfo();
        }
    }
}