package LAB2;
import java.util.Scanner;

public class ex7 {
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);

        System.out.println("Input a sentence: ");
        String sentence = input.nextLine();

        int vowels=0, consonants=0, spaces=0;
        String str = sentence.toLowerCase();

        for(int i=0; i<str.length(); i++){
            char ch = str.charAt(i);

            if (ch == 'a' || ch == 'e' || ch == 'i' || ch == 'o' || ch == 'u') {
                vowels++;
            } else if (ch >= 'a' && ch <= 'z') {
                consonants++;
            } else if (ch == ' ') {
                spaces++;
            }
        }

        System.out.println("Count of vowel is: " + vowels);
        System.out.println("Count of consonant is: " + consonants);
        System.out.println("Count of space is: " + spaces);
        
        input.close();
        }
    }

