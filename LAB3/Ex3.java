package LAB3;
import java.util.Scanner;

public class Ex3 {
    public static void main(String[] args){
        Scanner input = new Scanner(System.in);
        
        int mainMenu, subMenu;
        boolean running = true;

        while(running){
            System.out.println("Phone Setting:\n" + //
                                "1. General >\n" + //
                                "2. Wi-Fi >\n" + //
                                "3. Bluetooth >\n" + //
                                "4. Mobile Data >\n" + //
                                "5. Hotspot >\n" + //
                                "6. Notification >\n" + //
                                "0. Quit\n"+ //
                                "Choice: ");
                                mainMenu = input.nextInt();
            switch (mainMenu) {
                case 1:
                    boolean inGeneral = true;
                    while(inGeneral){
                        System.out.println("General:\n" + //
                                                        "1. About >\n" + //
                                                        "2. Software update >\n" + //
                                                        "3. Storage >\n" + //
                                                        "0. Back\n" + //
                                                        "Choice: ");
                                                        subMenu = input.nextInt();
                        if(subMenu == 1){
                            System.out.println("General > About:\n" + //
                                                                "Name iPhone\n" + //
                                                                "Model IXs\n" + //
                                                                "Version 18.5\n" + //
                                                                "0. Back");
                                                                input.nextInt();
                        }   
                        if(subMenu == 2){
                            System.out.println("General > Software Update:\n" + //
                                                                "======================\n" + //
                                                                "Software is up to date\n" + //
                                                                "======================\n" + //
                                                                "0. Back");
                                                                input.nextInt();
                        } 
                        if(subMenu ==3 || subMenu==0){
                            inGeneral=false;
                        }                 
                    }
                    break;
                case 2: 
                    boolean wifi=true;
                    while(wifi){
                        System.out.println("Wi-Fi:\n" + //
                                                "Status On\n" + //
                                                "Network I-Coffee\n" + //
                                                "1. Other networks >\n" + //
                                                "0. Back\n"+ //
                                                "Choice: ");
                                                subMenu = input.nextInt();
                        if(subMenu==1){
                            System.out.println("Wi-Fi > Other networks:\n" + //
                                                            "Bayon coffee *****\n" + //
                                                            "Angkor coffee **\n" + //
                                                            "Brown coffee ****\n" + //
                                                            "Koi *\n" + //
                                                            "0. Back");
                                                            input.nextInt();
                        }else{
                            wifi = false;
                        }
                    }
                    break;
                case 3,4,5:
                    System.out.println("Title:\n" + //
                                                "============================\n" + //
                                                "The Feature is not available\n" + //
                                                "============================\n" + //
                                                "0. Back");
                                                input.nextInt();
                                                break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invaild input.");
            }
        }

        input.close();
    }
}
