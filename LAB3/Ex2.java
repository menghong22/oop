package LAB3;
import java.util.Scanner;

public class Ex2 {
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);

        System.out.print("Number of input: ");
        int n = input.nextInt();
        System.out.println("Number of input: "+n);

        System.out.println("Value #1: ");
        double firstVal= input.nextDouble();
        
        double min = firstVal;
        double max = firstVal;
        double sum = firstVal;

        for(int i=2; i<=n; i++){
            System.out.println("Value #"+ i);
            double mainVal= input.nextDouble();
            sum += mainVal;

            if(mainVal<min) min = mainVal;
            if(mainVal>max) max = mainVal;
        }
        double avg = sum/n;

        System.out.println("Max: "+max);
        System.out.println("Min: "+min);
        System.out.println("Average: "+avg);
        System.out.println("Sum: "+sum);
        input.close();
    }
}
