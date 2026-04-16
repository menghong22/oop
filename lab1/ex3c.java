package lab1;

public class ex3c {
    public static void main(String[] args) {
        int rows = 5;
        int cols = 5;

        for (int i = 1; i <= rows; i++) {

            for (int j = 0; j < cols; j++) {

                System.out.print((i + j) + " ");
            }
            System.out.println();
        }
    }
}