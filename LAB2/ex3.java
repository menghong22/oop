package LAB2;
import java.util.Scanner;
public class ex3 {
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);

        System.out.println("==== Covid-19 Screen Health ===");

        // Question 1
        System.out.print("Q1. Feeling feverish and/or having chills? ");
        String a1 = input.nextLine();

        // Question 2
        System.out.print("Q2. Has there been any use of fever reducing medication within the last 24 hours not due to another health condition? ");
        String a2 = input.nextLine();

        // Question 3
        System.out.print("Q3. A new cough that is not due to another health condition? ");
        String a3 = input.nextLine();

        // Question 4
        System.out.print("Q4. New chills that are not due to another health condition? ");
        String a4 = input.nextLine();

        // Question 5
        System.out.print("Q5. A new sore throat that is not due to another health condition? ");
        String a5 = input.nextLine();

        // Question 6
        System.out.print("Q6. A new loss of taste or smell? ");
        String a6 = input.nextLine();

        // Question 7
        System.out.print("Q7. Have you had a positive test for the virus that causes COVID-19 disease within the past 10 days? ");
        String a7 = input.nextLine();

        // Question 8
        System.out.print("Q8. In the past 14 days, have you had close contact (within about 6 feet for 15 minutes or more) with someone with suspected or confirmed COVID-19? ");
        String a8 = input.nextLine();

        // Output Table
        System.out.println("=============================================");
        System.out.printf("| %-18s | %-18s |\n", "Questions", "Answers");
        System.out.println("=============================================");
        
        System.out.printf("| %-18s | %-18s |\n", "Q1", a1);
        System.out.println("|--------------------|--------------------|");
        
        System.out.printf("| %-18s | %-18s |\n", "Q2", a2);
        System.out.println("|--------------------|--------------------|");
        
        System.out.printf("| %-18s | %-18s |\n", "Q3", a3);
        System.out.println("|--------------------|--------------------|");
        
        System.out.printf("| %-18s | %-18s |\n", "Q4", a4);
        System.out.println("|--------------------|--------------------|");
        
        System.out.printf("| %-18s | %-18s |\n", "Q5", a5);
        System.out.println("|--------------------|--------------------|");
        
        System.out.printf("| %-18s | %-18s |\n", "Q6", a6);
        System.out.println("|--------------------|--------------------|");
        
        System.out.printf("| %-18s | %-18s |\n", "Q7", a7);
        System.out.println("|--------------------|--------------------|");
        
        System.out.printf("| %-18s | %-18s |\n", "Q8", a8);
        System.out.println("|--------------------|--------------------|");

        input.close();
    }
}
