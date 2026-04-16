package LAB4;

import java.util.Scanner;

class Song {
    String title, singer, length;
    double price;

    public Song(String title, String singer, String length, double price) {
        this.title = title;
        this.singer = singer;
        this.length = length;
        this.price = price;
    }

    void display(int no) {
        System.out.printf("| %-2d | %-15s | %-12s | %-6s | %-3.0f$ |\n", no, title, singer, length, price);
    }
}

class Album {
    String title, genre;
    Song[] songs = new Song[50]; // Fixed array for songs in this album
    int songCount = 0;

    public Album(String title, String genre) {
        this.title = title;
        this.genre = genre;
    }

    void addSong(Song s) {
        if (songCount < songs.length) {
            songs[songCount++] = s;
            System.out.println("A new song added to the album");
        }
    }

    void display() {
        System.out.println("Album: " + title);
        if (songCount == 0) {
            System.out.println("None of song");
        } else {
            for (int i = 0; i < songCount; i++) {
                songs[i].display(i + 1);
            }
        }
    }
}

public class Ex5 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Album[] store = new Album[20]; // Fixed array for albums in the store
        int albumCount = 0;
        int choice;

        // Pre-fill some data as per console example
        store[albumCount++] = new Album("Skull 1", "Hiphop");
        store[0].addSong(new Song("QueenBee", "Vannda", "5mins", 12));

        do {
            System.out.println("\n====== Menu ======");
            System.out.println("1. View a music store\n2. Add a song\n3. Create an album\n4. Quit");
            System.out.print("Choose an option: ");
            choice = sc.nextInt();
            sc.nextLine(); 

            switch (choice) {
                case 1:
                    System.out.println("====== Music Store ======");
                    for (int i = 0; i < albumCount; i++) {
                        store[i].display();
                    }
                    break;

                case 2:
                    if (albumCount == 0) {
                        System.out.println("No albums available. Create one first.");
                        break;
                    }
                    System.out.println("===== Add a new song ====");
                    System.out.println("Select following album:");
                    for (int i = 0; i < albumCount; i++) {
                        System.out.println((i + 1) + ". " + store[i].title);
                    }
                    System.out.print("Choose an opt: ");
                    int albumIdx = sc.nextInt() - 1;
                    sc.nextLine();

                    System.out.print("Song title: "); String t = sc.nextLine();
                    System.out.print("Signer: "); String s = sc.nextLine();
                    System.out.print("Length: "); String l = sc.nextLine();
                    System.out.print("Price: "); double p = sc.nextDouble();
                    
                    store[albumIdx].addSong(new Song(t, s, l, p));
                    break;

                case 3:
                    System.out.println("===== Create new album ====");
                    System.out.print("Album title: "); String aTitle = sc.nextLine();
                    System.out.print("Genre: "); String genre = sc.nextLine();
                    store[albumCount++] = new Album(aTitle, genre);
                    break;
            }
        } while (choice != 4);
    }
}