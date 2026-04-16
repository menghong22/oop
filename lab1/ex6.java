package lab1;

public class ex6 {
    public static void main(String[] args) {
        
        Student student1 = new Student();
        student1.studentID = 0002;
        student1.name = "Makara";
        student1.gender = 'F';
        student1.age = 17;
        student1.score = 88.3;
        student1.year = 4;

        Student student2 = new Student();
        student2.studentID = 0001;
        student2.name = "Tola";
        student2.gender = 'M';
        student2.age = 15;
        student2.score = 98.3;
        student2.year = 3;

        System.out.println("Console Output:");
        student1.displayStudentInfo();
        student2.displayStudentInfo();
}
}

class Student{
    int studentID;
    String name;
    char gender;
    int age;
    double score;
    int year;

    void displayStudentInfo(){
        System.out.println("ID: "+ studentID+ " Name: "+ name+ " Gender: "+gender+ " Age: "+ age+ " Score: "+ score
            + " Year: "+year
        );
    }
}