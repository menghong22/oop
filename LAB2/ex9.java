package LAB2;

import java.util.Scanner;
import java.util.ArrayList;

public class ex9 {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        ArrayList<Integer> numbers = new ArrayList<>();
        int index = 0;
        String choice;

        do {
            System.out.print("Input value in Array at index " + index + ": ");
            int value = input.nextInt();
            numbers.add(value);
            index++;

            System.out.print("Do you want to add more (y/n)?: ");
            choice = input.next();
        } while (choice.equalsIgnoreCase("y"));

        if (numbers.size() > 0) {
            int max = numbers.get(0); 

            for (int i = 1; i < numbers.size(); i++) {
                if (numbers.get(i) > max) {
                    max = numbers.get(i);
                }
            }

            System.out.println("The biggest number among in Array is: " + max);
        } else {
            System.out.println("No numbers were entered.");
        }

        input.close();
    }
}
