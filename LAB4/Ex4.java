package LAB4;

import java.util.Scanner;

class Video {
    String title, uploader, type;
    double length; // in minutes

    public Video(String title, String uploader, String type, double length) {
        this.title = title;
        this.uploader = uploader;
        this.type = type;
        this.length = length;
    }

    void display(int no) {
        System.out.println(no + ". " + title + " - " + uploader + " (" + type + ", " + length + "m)");
    }
}

public class Ex4 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Video[] gallery = new Video[100]; // Fixed Array [cite: 165]
        int count = 0;
        int choice;

        // Pre-fill some data for testing the search
        gallery[count++] = new Video("Prey Eh Kert", "Sin Sisamuth", "Music", 4.2);
        gallery[count++] = new Video("Pel Del Trov Yum", "Sinn Sisamouth", "Music", 3.5);
        gallery[count++] = new Video("Luoch Sneh Luoch Tuk", "Sinn Sisamouth", "Music", 5.0);

        do {
            System.out.println("\n==== Menu ===");
            System.out.println("1. Search\n2. View all videos\n3. Add a new video\n4. Quit");
            System.out.print("Choose an option: ");
            choice = sc.nextInt();
            sc.nextLine(); // Buffer clear

            switch (choice) {
                case 1:
                    boolean searchActive = true;
                    while (searchActive) {
                        System.out.println("==== Video Search ====");
                        System.out.print("Input title: ");
                        String query = sc.nextLine().toLowerCase();
                        
                        // Temporary storage for results to count them first
                        int foundCount = 0;
                        StringBuilder results = new StringBuilder();
                        
                        for (int i = 0; i < count; i++) {
                            if (gallery[i].title.toLowerCase().contains(query) || 
                                gallery[i].uploader.toLowerCase().contains(query)) {
                                foundCount++;
                                results.append(foundCount).append(". ")
                                       .append(gallery[i].title).append(" - ")
                                       .append(gallery[i].uploader).append("\n");
                            }
                        }

                        System.out.println(foundCount + " video(s) found:");
                        if (foundCount > 0) {
                            System.out.print(results.toString());
                            searchActive = false;
                        } else {
                            System.out.println("Try again");
                        }
                    }
                    break;

                case 2:
                    System.out.println("==== All Videos ====");
                    for (int i = 0; i < count; i++) {
                        gallery[i].display(i + 1);
                    }
                    break;

                case 3:
                    System.out.print("Title: "); String t = sc.nextLine();
                    System.out.print("Uploader: "); String u = sc.nextLine();
                    System.out.print("Type: "); String ty = sc.nextLine();
                    System.out.print("Length (min): "); double l = sc.nextDouble();
                    gallery[count++] = new Video(t, u, ty, l);
                    break;
            }
        } while (choice != 4);
    }
}