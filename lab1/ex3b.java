package lab1;

public class ex3b {
    public static void main(String[] args) {
        int width = 20; 
        int height = 10; 

        for (int i = 1; i <= height; i++) {
            for (int j = 1; j <= width; j++) {

                if (i == 1 || i == height || j == 1 || j == width) {
                    System.out.print("*");
                } else {

                    System.out.print(" ");
                }
            }

            System.out.println();
        }
    }
}