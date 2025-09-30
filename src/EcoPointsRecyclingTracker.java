import java.io.*;
import java.util.*;
import java.time.LocalDate;

public class EcoPointsRecyclingTracker {
    // since console based app, instantiate a scanner class
    private static Scanner scanner = new Scanner(System.in);

    // HashMap to collect all Household objects
    private static Map<String, Household> households = new HashMap<>();

    // main method
    public static void main(String[] args) {
        boolean running = true;
        while(running) {
            System.out.println("\n=== EcoPoints Recycling Tracker ===");
            System.out.println("1. Register Household");
            System.out.println("2. Log Recycling Event");
            System.out.println("3. Display Households");
            System.out.println("4. Display Household Recylcling Events");
            System.out.println("5. Generate Reports");
            System.out.println("6. Save and Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            // switch case statements
        }
    }
}