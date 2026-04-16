package LAB2;
import java.util.Scanner;

public class ex2 {
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);

        System.out.println("Program for converting money in Riels to Dollars.");
        System.out.println("Input conversion rate of 1 dollar i Riels: ");
        double rate = input.nextDouble();
        System.out.println("Please input money to exchange in Riels: ");
        double money = input.nextDouble();

        double usd = money/rate;

        System.out.println(money+ " RIELS = "+ usd+ " USD");

        input.close();
    }
}
