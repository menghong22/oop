package LAB2;

import java.util.Scanner;

public class ex6 {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.print("Input a number to check whether it is a prime number: ");
        int num = input.nextInt();

        boolean isPrime = true;
        int divisor = 0;

        if (num <= 1) {
            isPrime = false;
        } else {
            // Check divisibility from 2 up to num/2
            for (int i = 2; i <= num / 2; i++) {
                if (num % i == 0) {
                    isPrime = false;
                    divisor = i; // Store the first divisor found for the output message
                    break;
                }
            }
        }

        if (isPrime) {
            System.out.println(num + " is a prime number.");
        } else {
            System.out.println(num + " is not a prime number, because it is divisible by " + divisor + ".");
        }
        input.close();
    }
}
