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
        loadHouseholdsFromFile();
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
            switch (choice) {
                case "1":
                    registerHousehold();
                    break;
                case "2":
                    logRecyclingEvent();
                    break;
                case "3":
                    displayHouseholds();
                    break;
                case "4":
                    displayHouseholdEvents();
                    break;
                case "5":
                    generateReports();
                    break;
                case "6":
                    saveHouseholdsToFile();
                    running = false;
                    System.out.println("Data saved. Goodbye!");
                    break;
            
                default:
                    System.out.println("Inavlid choice. Please select 1-6.");
            }
        }
    }

    private static void registerHousehold() {
        // Prompt the user to enter household ID
        System.out.println("Enter Household ID: ");
        String id = scanner.nextLine().trim(); // Read and trim input

        // check if a household with the same ID already exists
        if (households.containsKey(id)) {
            System.out.println("ERROR: Household with ID " + id + " already exists.");
            return; // exit the method if duplicate ID
        }

        // Prompt the user to enter household name
        System.out.println("Enter Household Name: ");
        String name = scanner.nextLine().trim(); // Read and trim input

        // Prompt the user to enter household address
        System.out.println("Enter Household Address: ");
        String address = scanner.nextLine().trim(); // Read and trim input

        // Create a new Household object and add it to the map
        Household household = new Household(id, name, address);
        households.put(id, household);

        // Confirm registration
        System.out.println("Household " + name + " registered successfully! on " + household.getJoinDate());
    }

    private static void logRecyclingEvent() {
        // ask the user for the household ID
        System.out.println("Enter Household ID: ");
        String id = scanner.nextLine().trim(); // Read and trim input

        // look up the household in the map
        Household household = households.get(id);
        if (household == null) {
            System.out.println("ERROR: No household found with ID " + id);
            return; // exit the method if household not found
        }

        // Prompt the user to enter material type
        System.out.println("Enter Material Type (Plastic, Paper, Glass, Metal): ");
        String material = scanner.nextLine().trim(); // Read and trim input

        double weight = 0.0;

        // loop until valid weight is entered
        while (true) {
            try {
                System.out.println("Enter Weight (in kg): ");
                weight = Double.parseDouble(scanner.nextLine()); // convert input to double

                // check if weight is positive
                if (weight <= 0) throw new IllegalArgumentException();
                break; // exit the loop if valid weight
            } catch (NumberFormatException e) {
                System.out.println("ERROR: Invalid weight. Please enter a positive number.");
            } catch (IllegalArgumentException e) {
                System.out.println("ERROR: Weight must be a positive number.");
            }
        }
        // Create new RecyclingEvent object
        RecyclingEvent event = new RecyclingEvent(material, weight);

        // Add the event to the household and update points
        household.addEvent(event);

        // show success message with points earned
        System.out.println("Recycling event logged successfully! You earned " + event.getEcoPoints() + " EcoPoints.");
    }

    private static void displayHouseholds() {
       // check if teh households map is empty
       if (households.isEmpty()) {
            System.out.println("No households registered.");
            return;
       }

       // if there are households, print a header first
       System.out.println("\nRegistered households:");

       // loop through each household
       for (Household h : households.values()) {
            System.out.println("Id: " + h.getId() +
                                ", Name: " + h.getName() +
                                ", Address: " + h.getAddress() +
                                ", Joined: " + h.getJoinDate()
            );                      
       }
    }
    private static void displayHouseholdEvents() {
         // prompt the user to enter household ID
        System.out.println("Enter household ID: ");
        String id = scanner.nextLine().trim(); // Read and trim input

        // Look up the household in the map using the provided ID
        Household household = households.get(id);

        // if household is not found, show error and exit
        if (household == null) {
            System.out.println("ERROR: No household found with ID " + id);
            return; // exit the method if household not found
        }

        // Print a header with the household's name
        System.out.println("\n=== Household: " + household.getName() + " ===");

        // check if the household has any recycling events
        if (household.getEvents().isEmpty()) {
            System.out.println("No recycling events logged yet.");
        } else {
            // Loop through the household's recycling events and print each one
            for (RecyclingEvent event : household.getEvents()) {
                System.out.println(event);
            }
            // After listing events, show the total weight recycled by this household
            System.out.println("Total Weight Recycled: " + household.getTotalWeight() + " kg");
            System.out.println("Total EcoPoints: " + household.getTotalPoints());
        }
    }

    private static void generateReports() {
        // check if there are any households registered
        if (households.isEmpty()) {
            System.out.println("No households registered yet.");
            return; // exit the method if no households
        }

        // -------------------------------
        // Find the household with highest points
        // -------------------------------

        Household top = null; // variable to hold the top household
        for (Household household : households.values()) {
            // if 'top' is null, or this household has more points than 'top'
            if (top == null || household.getTotalPoints() > top.getTotalPoints()) {
                top = household; // update 'top' to this household
            }
        }

        // -------------------------------
        // Calculate total community recycling weight
        // -------------------------------
        double totalWeight = 0.0; // variable to hold total weight
        for (Household household : households.values()) {
            totalWeight += household.getTotalWeight(); // add this household's weight to total
        }

        // Print total community recycling weight
        System.out.println("Total Community Recycling Weight: " + totalWeight + " kg");
    }

    private static void saveHouseholdsToFile() {
        try {
            // create a FileOutputStream to write to the file named "households.ser"
            ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream("households.ser")
            );

            // write the entire households map to the file
            out.writeObject(households);

            // if successful, show success message
            System.out.println("Household data saved successfully!");
        } catch (IOException e) {
            // if something goes wrong while saving print an error message
            System.out.println("Error saving datea: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked") // Supresses unchecked cast warning when reading the object
    private static void loadHouseholdsFromFile() {
        // use try-with-resources block to automatically close the input stream
        try (
            // Open an ObjectInputStream to read from the file "households.ser"
            ObjectInputStream in = new ObjectInputStream(new FileInputStream("households.ser"))
        ) {
            // read the object from the file and caset it back to teh correct type
            households = (Map<String, Household>) in.readObject();

            // confirmation message to let the user now data was loaded
            System.out.println("Household data loaded.");
        } catch (FileNotFoundException e) {
            // if the file doesn't exist yet, that's okay - start with empty data
            System.out.println("No saved data found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            // Handle other errors, lik if the file is corrupted or unreadable
            System.out.println("Error loading data: " + e.getMessage());
        }
    }
}