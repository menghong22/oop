package LAB3;
import java.util.*;

public class Ex7 {
    public static class Student{
        int id;
        String name;
        int age;
        void setValues(int id, String name, int age){
            this.id = id;
            this.name = name;
            this.age = age;
        }

        void display(int no){
            System.out.printf("| %-2d | %-5d | %-10s | %3d |\n", no, id, name, age);
        }
    }

    public static void main(String[] args){
        Scanner input = new Scanner(System.in);

        Student[] studentList = new Student[100];
        int count =0;
        int choice;

        do{
            System.out.println("==== Menu ====");
            System.out.println("1. Create a student");
            System.out.println("2. List Students");
            System.out.println("3. Quit");
            System.out.println("Choose an option: ");
            choice = input.nextInt();
            
            if(choice ==1){
                if(count< studentList.length){
                    studentList[count] = new Student();
                    System.out.println("Student #"+ (count+1));
                    System.out.println("Id: ");
                    int id = input.nextInt();
                    input.nextLine();
                    System.out.println("Name: ");
                    String name = input.nextLine();
                    System.out.println("Age: ");
                    int age = input.nextInt();
                    input.nextLine();
                    studentList[count].setValues(id, name, age);
                    count++;
                    System.out.println("A student is added to the list");
                }else{
                    System.out.println("List is full!");
                }
            }else if(choice == 2){
                System.out.println("============================");
                System.out.printf("| %-2s | %-5s | %-10s | %-3s |\n", "No", "ID", "Name", "Age");
                System.out.println("============================");
                for(int i=0; i<count; i++){
                    studentList[i].display(+1);
                }
                System.out.println("============================");
            }                 
            
        }while(choice != 3);
    }
}
