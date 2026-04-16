package LAB3;
import java.util.Scanner;

public class Ex4 {
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);
        
        Student[] stu = new Student[100];
        int count =0;
        char ans;

        do{
            System.out.println("Student #"+ (count+1)+ ":");
            System.out.println("Id: ");
            int id = input.nextInt();
            input.nextLine();
            System.out.println("Name: ");
            String name = input.nextLine();
            System.out.println("Age: ");
            int age = input.nextInt();
            input.nextLine();

            System.out.println("Do you want to add more (y/n)?:");
            ans = input.next().charAt(0);
            stu[count]= new Student(id, name, age);
            count++;
        }while(ans =='y' || ans =='Y');

        System.out.println("\n===============================================");
        System.out.printf("| %-2s | %-5s | %-12s | %-3s |\n", "No", "ID", "Name", "Age");
        System.out.println("===============================================");

        for (int i = 0; i < count; i++) {
            System.out.printf("| %-2d | %-5d | %-12s | %-3d |\n", 
                              (i + 1), stu[i].id, stu[i].name, stu[i].age);
        }
        
        System.out.println("===============================================");
    }

    public static class Student{
    int id;
    String name;
    int age;

    public Student(int id, String name, int age){
        this.id =id;
        this.name = name;
        this.age = age;
    }
}

}

