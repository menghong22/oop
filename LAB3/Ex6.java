package LAB3;


public class Ex6 {
    public static class mathClass{
        public static long factorial(int n){
            if(n<0) return -1;
            long result =1;
            for(int i=1; i<=n; i++){
                result *= i;
            }
            return result;
        }

        public static double rectangleSurface(int width, int height){
            return width*height;
        }

        public static double circleSurface(int radius){
            return Math.PI*Math.pow(radius, 2);
        }

        public static double max(double a, double b, double c, double d, double e){
            double m =a;
            if(b>m) m=b;
            if(c>m) m=c;
            if(d>m) m=d;
            if(e>m) m=e;
            return m;
        }
        public static double min(double a, double b, double c, double d, double e){
            double m=a;
            if(b<m) m=b;
            if(c<m) m=c;
            if(d<m) m=d;
            if(e<m) m=e;
            return m;
        }
        
        public static void main(String[] args){
            System.out.println("Factorial of 5: "+ mathClass.factorial(5));
            System.out.println("Rectangle surface: "+ mathClass.rectangleSurface(5, 10));
            System.out.println("Circle Surface: "+mathClass.circleSurface(5));
            System.out.println("Max is: "+max(10, 8, 25, 12, 90));
            System.out.println("Min is: "+ min(2, 10, 34, 8, 19));
        }
    }
}
