package LAB4;

import java.util.Scanner;

class Book {
    String isbn, title, author;
    double price;

    public Book(String isbn, String title, String author, double price) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.price = price;
    }

    void display(int no) {
        System.out.printf("| %-2d | %-8s | %-25s | %-15s | $%-6.2f |\n", no, isbn, title, author, price);
    }
}

public class Ex3 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Book[] inventory = new Book[100]; // Fixed Array [cite: 165]
        int count = 0;
        int choice;

        do {
            System.out.println("\n==== Menu ===");
            System.out.println("1. View all books\n2. Add a new book\n3. Update a book\n4. Quit");
            System.out.print("Choose an option: ");
            choice = sc.nextInt();
            sc.nextLine(); // Clear buffer

            switch (choice) {
                case 1:
                    System.out.println("==========================================================================");
                    System.out.printf("| %-2s | %-8s | %-25s | %-15s | %-7s |\n", "No", "ISBN", "Title", "Author", "Price");
                    System.out.println("--------------------------------------------------------------------------");
                    for (int i = 0; i < count; i++) {
                        inventory[i].display(i + 1);
                    }
                    System.out.println("==========================================================================");
                    break;

                case 2:
                    System.out.print("ISBN: "); String isbn = sc.nextLine();
                    System.out.print("Title: "); String title = sc.nextLine();
                    System.out.print("Author: "); String author = sc.nextLine();
                    System.out.print("Price: "); double price = sc.nextDouble();
                    inventory[count++] = new Book(isbn, title, author, price);
                    break;

                case 3:
                    boolean found = false;
                    while (!found) {
                        System.out.println("==== Update a book ====");
                        System.out.print("Input ISBN: ");
                        String searchIsbn = sc.nextLine();

                        for (int i = 0; i < count; i++) {
                            if (inventory[i].isbn.equals(searchIsbn)) {
                                System.out.println("Please update the following:");
                                System.out.print("ISBN: "); inventory[i].isbn = sc.nextLine();
                                System.out.print("Title: "); inventory[i].title = sc.nextLine();
                                System.out.print("Price: "); inventory[i].price = sc.nextDouble();
                                sc.nextLine(); // Clear buffer
                                System.out.print("Author: "); inventory[i].author = sc.nextLine();
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            System.out.println("Book is not found. Try again");
                        }
                    }
                    break;
            }
        } while (choice != 4);
    }
}