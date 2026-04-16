package LAB3;

public class Ex5 {
    public class mathClass{
            public static double add(double a, double b){
            return a+b;
        }
        public static double subtract(double a, double b){
            return a-b;
        }
        public static double multiply(double a, double b){
            return a*b;
        }
        public static double divide(double a, double b){
            if(b==0){
                System.out.println("Error: Denominator cannot be zero");
                return 0;
            }
            return a/b;
        }
        public static double min(double a, double b){
            return (a<b) ? a:b;
        }
        public static double max(double a, double b){
            return (a>b) ? a:b;
        }
    }
    

    public static void main(String[] args){
        double x= 20;
        double y= 10;

        System.out.println("Math Class: ");
        System.out.println("Add: "+ mathClass.add(x, y));
        System.out.println("Subtract: "+mathClass.subtract(x, y));
        System.out.println("Multiply: "+mathClass.multiply(x, y));
        System.out.println("Division: "+ mathClass.divide(x, y));
        System.out.println("Min: "+mathClass.min(x, y));
        System.out.println("Max: "+mathClass.max(x, y));
    }
}
