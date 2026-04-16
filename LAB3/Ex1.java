package LAB3;
import java.util.*;

public class Ex1 {
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);

        System.out.println("Program for calcualting roots of equation ax^2+ bx + c= 0");
        System.out.println("Input value of a: ");
        int a = input.nextInt();
        System.out.println("Input value of b: ");
        int b = input.nextInt();
        System.out.println("Input value of c: ");
        int c = input.nextInt();

        if(a<0){
            System.out.println("Value of a can't be zero.");
        }else{
            solveQuadratic(a, b, c);
        }

        input.close();
    }

    public static void solveQuadratic(int a, int b, int c){
        double discriminant = (b*b) - 4*a*c;

        if(discriminant>0){
            double X1 = (-b+ Math.sqrt(discriminant)) /(2*a);
            double X2 = (-b- Math.sqrt(discriminant)) /(2*a);
            System.out.println("X1= "+X1+ ", X2= "+X2);
        }
        else if(discriminant==0){
            double x = -b/(2*a);
            System.out.println("X1 = X2 = "+x);
        }else{
            System.out.println("Equation roots are complex!");
        }
    }
}

