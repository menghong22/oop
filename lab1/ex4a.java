package lab1;

public class ex4a {
    public static void main(String[] args) {
        System.out.print("    | ");
        for (int h = 1; h <= 10; h++) {
            System.out.printf("%3d|", h);
        }
        System.out.println("\n---------------------------------------------");

        for (int i = 1; i <= 5; i++) {
            System.out.printf("%3d| ", i);
            for (int j = 1; j <= 10; j++) {

                System.out.printf("%3d|", i * j);
            }
            System.out.println();
        }
    }
}