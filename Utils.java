import java.util.Scanner;
import java.util.random.RandomGenerator;
//import java.util.Arrays;

public class Utils {

    public static Scanner sc = new Scanner(System.in);

    public static int nextInt(String message) {
        System.out.print(message);
        while (!sc.hasNextInt()) {
            System.out.println("Error: has d'introduir un número enter.");
            System.out.print(message);
            sc.next();
        }
        int value = sc.nextInt();
        sc.nextLine();
        return value;
    }

    public static double nextDouble(String message) {
        System.out.print(message);
        while (!sc.hasNextDouble()) {
            System.out.println("Error: Has d'introduir un número decimal.");
            System.out.print(message);
            sc.next();
        }
        double value = sc.nextDouble();
        sc.nextLine();
        return value;
    }

    public static char nextChar(String message) {
        String in = sc.nextLine();
        while (in.isEmpty()) {
            System.out.println("Error: Null");
            System.out.print(message);
            in = sc.nextLine();
        }
        sc.nextLine();
        return in.charAt(0);
    }

    public static String nextString(String message) {
        System.out.print(message);
        String in = sc.nextLine();
        while (in.isEmpty()) {
            System.out.println("Error: Null");
            System.out.print(message);
            in = sc.nextLine();
        }
        return in;
    }

    public static int randomInt(int min, int max) {
        return RandomGenerator.getDefault().nextInt(max - min + 1) + min;
    }

    public static int[] fillWithRandomInt(int[] array, int min, int max) {
        for (int i = 0; i < array.length; i++) {
            array[i] = Utils.randomInt(min, max);
        }
        return array;
    }
}
