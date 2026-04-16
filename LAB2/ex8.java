package LAB2;
import java.util.Scanner;

public class ex8 {
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);

        System.out.println("Input value of A: ");
        int a = input.nextInt();
        System.out.println("Input value of B: ");
        int b = input.nextInt();
        System.out.println("Input value of C: ");
        int c = input.nextInt();
        System.out.println("Input value of D: ");
        int d = input.nextInt();
        System.out.println("Input value of E: ");
        int e = input.nextInt();

        int min = a;

        if(b<min) min = b;
        if(c<min) min = c;
        if(d<min) min = d;
        if(e<min) min = e;

        System.out.println("The smallest number among A,B,C,D,E is: "+min);

        input.close();
    }
}
