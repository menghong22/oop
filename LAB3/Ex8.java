package LAB3;

public class Ex8 {
    public static void main(String[] args) {
        // --- 1. Phone Shop Objects ---
        Category electronics = new Category("C01", "Electronics", "Gadgets", true, 50);
        Product p1 = new Product("P01", "iPhone 15", 999.99, 10, electronics);
        Product p2 = new Product("P02", "Samsung S24", 899.99, 15, electronics);
        Product p3 = new Product("P03", "Google Pixel 8", 699.00, 8, electronics);

        Product[] products = {p1, p2, p3};
        System.out.println("--- Phone Shop Products ---");
        for (Product p : products) {
            p.display();
        }

        // --- 2. YouTube Objects ---
        User creator = new User("U101", "TechReview", "contact@tech.com", 500000, true);
        Video v1 = new Video("V01", "Java Tutorial", 1200, 15000, creator);
        Video v2 = new Video("V02", "Spring Boot Guide", 1800, 8000, creator);
        Video v3 = new Video("V03", "Microservices Intro", 900, 12000, creator);

        Video[] videos = {v1, v2, v3};
        System.out.println("\n--- YouTube Videos ---");
        for (Video v : videos) {
            v.display();
        }

        // --- 3. Book Store Objects ---
        Author writer = new Author("A55", "J.K. Rowling", "British", 1965, 7);
        Book b1 = new Book("978-1", "Harry Potter 1", 29.99, 309, writer);
        Book b2 = new Book("978-2", "Harry Potter 2", 32.50, 341, writer);
        Book b3 = new Book("978-3", "Harry Potter 3", 35.00, 435, writer);

        Book[] books = {b1, b2, b3};
        System.out.println("\n--- Book Store Inventory ---");
        for (Book b : books) {
            b.display();
        }
    }
}
 
class Category{
    String categoryId;
    String categoryName;
    String description;
    boolean isActvive;
    int productCount;

    public Category(String id, String name, String desc, boolean active, int count){
        this.categoryId = id;
        this.categoryName = name;
        this.description = desc;
        this.isActvive = active;
        this.productCount = count;
    }
}

class Product{
    String productId;
    String productName;
    double price;
    int stockQuantity;
    Category category;

    public Product(String id, String name, double price, int stock, Category cat){
        this.productId = id;
        this.productName = name;
        this.price = price;
        this.stockQuantity = stock;
        this.category = cat;
    }

    public void display(){
        System.out.println("Product: "+productName+ " | Category: "+ category.categoryName+ " | Price: $"+ price);
    }
}

class User{
    String userId;
    String userName;
    String email;
    int subscribers;
    boolean isVerified;

    public User(String id, String name, String email, int subs, boolean verified){
        this.userId = id;
        this.userName = name;
        this.email = email;
        this.subscribers = subs;
        this.isVerified =verified;
    }
}

class Video{
    String videoId;
    String title;
    int durationSeconds;
    long views;
    User creator;

    public Video(String id, String title, int duration, long views, User user){
        this.videoId = id;
        this.title = title;
        this.durationSeconds = duration;
        this.views = views;
        this.creator = user;
    }

    public void display(){
        System.out.println("Video: ");
    }
}

class Author{
    String authorId;
    String name;
    String nationality;
    int birthYear;
    int booksPublished;
     
    public Author(String id, String name, String nationality, int year, int count){
        this.authorId= id ;
        this.name = name;
        this.nationality= nationality;
        this.birthYear =year;
        this.booksPublished = count;
    }
}

class Book{
    String isbn;
    String title;
    double price;
    int pages;
    Author author;

    public Book(String isbn, String title, double price, int pages, Author author){
        this.isbn =isbn;
        this.title = title;
        this.price = price;
        this.pages = pages;
        this.author= author;
    }

    public void display(){
        System.out.println("Book: "+ title+ " | Author: "+author.name+ " | Pages; "+pages);
    }
}