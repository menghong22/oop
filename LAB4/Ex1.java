package LAB4;
import java.util.Scanner;
import java.util.ArrayList;

class Student{
    String id;
    String name;
    int age;
    public Student(String id, String name, int age){
        this.id = id;
        this.name = name;
        this.age = age;
    }
}

public class Ex1{
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);
        ArrayList<Student> studentList= new ArrayList<>();

        int count=1;
        char choice;

        do{
            System.out.println("Student #"+count+ ":");
            System.out.print("ID: ");
            String id = input.nextLine();
            System.out.print("Name: ");
            String name = input.nextLine();
            System.out.print("Age: ");
            int age = input.nextInt();
            input.nextLine();

            studentList.add(new Student(id, name, age));

            System.out.println("Do you want to add more(y/n)?: ");
            choice = input.next().charAt(0);
            count++;

        }while(choice == 'y' || choice == 'Y');

        System.out.println("==================================");
        System.out.printf("| %-3s | %-3s | %-10s | %-5s |%n", "No", "ID", "Name", "Age");
        System.out.println("==================================");

        for(int i=0; i<studentList.size(); i++){
            Student s = studentList.get(i);
            System.out.printf("| %-3d | %-3s | %-10s | %-5d |%n",  (i+1), s.id, s.name, s.age);
            
        }
        System.out.println("==================================");
    }
}
