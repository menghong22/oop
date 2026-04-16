package lab1;

public class ex4b {
    public static void main(String[] args) {
        String[][] data = {
            {"Germany", "Michael", "Computer Engineer", "19"},
            {"England", "Robert", "Artist", "34"},
            {"United Kingdom", "Julia", "Designer", "42"},
            {"United Staates", "Jo", "Actor", "21"}
        };

        String separator = "+----------------+---------+-------------------+-----+";
        
        System.out.println(separator);
        System.out.printf("| %-14s | %-7s | %-17s | %-3s |\n", "Country", "Name", "Profession", "Age");
        System.out.println(separator);

        for (String[] row : data) {
            System.out.printf("| %-14s | %-7s | %-17s | %-3s |\n", row[0], row[1], row[2], row[3]);
            System.out.println(separator);
        }
    }
}
