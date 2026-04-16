package LAB4;
import java.util.*;

public class Ex2{
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);
        Student[] students = new Student[100];

        int choice;
        int count=0;

        do{
            System.out.println("==== Menu ===\n" + //
                            "1. View all students\n" + //
                            "2. Add a new student\n" + //
                            "3. Delete a student\n" + //
                            "4. Quit\n" + //
                            "Choose an option:");
                            choice = input.nextInt(); 
                            input.nextLine();

            switch(choice){
                case 1: 
                    System.out.println("=================================");
                    for(int i=0; i<count; i++){
                        students[i].display(i+1);
                    }
                    System.out.println("=================================");
                    break;
                }
                case 2:
                    System.out.println("Id: ");
                    String id.
        }while(choice!=4);
    }
}

class Student{
    String name;
    String id;
    int age;
    public Student(String name, String id, int age){
        this.name = name;
        this.id = id;
        this.age = age;
    }

    void display(int no){
        System.out.printf("| %-2d | %-5s | %-10s | %-3d |\n", no, id, name, age);
    }
}