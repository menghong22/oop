package LAB2;

import java.util.Scanner;

public class ex10 {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int choice;

        while (true) {
            System.out.println("=== Math Menu ===");
            System.out.println("1. Addition (+)");
            System.out.println("2. Substruction (-)");
            System.out.println("3. Multiplication (x)");
            System.out.println("4. Division (/)");
            System.out.println("5. Quit");
            System.out.print("Please choose an option: ");
            
            choice = input.nextInt();

            if (choice == 5) {
                System.out.println("Goodbye!");
                break;
            }

            if (choice < 1 || choice > 4) {
                System.out.println("Please choose an option again.");
                continue; 
            }

            boolean continueCalc = true;
            while (continueCalc) {
                String opName = "";
                char symbol = ' ';

                switch (choice) {
                    case 1: opName = "Addition"; symbol = '+'; break;
                    case 2: opName = "Substruction"; symbol = '-'; break;
                    case 3: opName = "Multiplication"; symbol = 'x'; break;
                    case 4: opName = "Division"; symbol = '/'; break;
                }

                System.out.println("=== " + opName + " (" + symbol + ")===");
                System.out.print("Please input value A: ");
                double a = input.nextDouble();
                System.out.print("Please input value B: ");
                double b = input.nextDouble();

                double result = 0;
                if (choice == 1) result = a + b;
                else if (choice == 2) result = a - b;
                else if (choice == 3) result = a * b;
                else if (choice == 4) {
                    if (b != 0) result = a / b;
                    else {
                        System.out.println("Error: Cannot divide by zero.");
                    }
                }

                System.out.println("Answer of A " + symbol + " B = " + result);

                System.out.println("Do you want to continue? If no go to Menu.");
                System.out.print("Input your answer (y/n): ");
                String again = input.next();
                
                if (!again.equalsIgnoreCase("y")) {
                    continueCalc = false;
                }
            }
        }
        input.close();
    }
}
