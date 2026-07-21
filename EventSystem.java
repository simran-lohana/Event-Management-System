import java.util.*; // For ArrayList and Scanner
import java.io.*;    // For FileWriter and IOException

// Event class to store details of each event
class Event {
    String name;
    String category;
    int totalSeats;
    int seatsFilled;
    boolean isPaid;
    int minYear;

    // Constructor to initialize event details
    public Event(String name, String category, int totalSeats, boolean isPaid, int minYear) {
        this.name = name;
        this.category = category;
        this.totalSeats = totalSeats;
        this.seatsFilled = 0; // Initially 0 students registered
        this.isPaid = isPaid;
        this.minYear = minYear;
    }

    // Check if seats are still available
    public boolean isAvailable() {
        return seatsFilled < totalSeats;
    }

    // Register one student (increase filled seats)
    public void registerStudent() {
        seatsFilled++;
    }

    // String representation of the event to show to users
    public String toString() {
        return name + " (" + category + "), Seats Left: " + (totalSeats - seatsFilled) + ", Paid: " + isPaid + ", Min Year: " + minYear;
    }

    // Format the event details for saving into file
    public String saveFormat() {
        return name + "|" + category + "|" + totalSeats + "|" + isPaid + "|" + minYear;
    }
}

// Main system class
public class EventSystem {
    static Scanner sc = new Scanner(System.in); // For input
    static ArrayList<Event> events = new ArrayList<>(); // List to store events
    static ArrayList<String> registrations = new ArrayList<>(); // List to store registration records

    // File paths
    static String folderPath = "D:\\event_data";
    static String registrationFile;
    static String eventsFile;

    // Set full file paths for registration and event data
    public static void setFilePaths() {
        registrationFile = folderPath + "\\registrations.txt";
        eventsFile = folderPath + "\\events.txt";
    }

    // Add default events when program starts
    public static void addEvents() {
        events.add(new Event("Tech Talk", "Technical", 3, true, 2));
        events.add(new Event("Drama Night", "Cultural", 5, false, 1));
        events.add(new Event("Football Match", "Sports", 4, false, 1));
    }

    // Menu shown to student
    public static void studentMenu() {
        System.out.println("\n--- Student Menu ---");
        System.out.println("1. View Events");
        System.out.println("2. Register for Event");
        System.out.println("3. Back to Main Menu");
        System.out.print("Choose: ");
        int choice = sc.nextInt();
        sc.nextLine(); // clear buffer

        if (choice == 1) {
            showEvents(); // Show available events
        } else if (choice == 2) {
            registerStudent(); // Start registration process
        } else if (choice == 3) {
            // Go back to main menu
        } else {
            System.out.println("Invalid option.");
        }
    }

    // Register student for selected event
    public static void  registerStudent()  {
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter ID: ");
        String id = sc.nextLine();
        System.out.print("Enter your year (1-4): ");
        int year = sc.nextInt();
        sc.nextLine();

        // Check for valid year
        if (year < 1 || year > 4) {
            System.out.println("Invalid year.");
            return;
        }

        // Show list of events
        showEvents();
        System.out.print("Choose event number: ");
        int eventNo = sc.nextInt();
        sc.nextLine();

        // Validate event selection
        if (eventNo < 1 || eventNo > events.size()) {
            System.out.println("Invalid event number.");
            return;
        }

        Event event = events.get(eventNo - 1);

        // Check seat availability
        if (!event.isAvailable()) {
            System.out.println("Sorry, no seats left.");
            return;
        }

        // Check eligibility based on year
        if (year < event.minYear) {
            System.out.println("You are not eligible for this event.");
            return;
        }

        // Register the student
        event.registerStudent();
        String record = name + " registered for " + event.name;
        registrations.add(record); // Save in list
        saveToFile(registrationFile, record); // Save in file
        System.out.println("✅ Registration successful!");
    }

    // Show all events
    public static void showEvents() {
        System.out.println("\n--- Event List ---");
        for (int i = 0; i < events.size(); i++) {
            System.out.println((i + 1) + ". " + events.get(i)); // Using toString()
        }
    }

    // Show all student registrations
    public static void showRegistrations() {
        System.out.println("\n--- Registered Students ---");
        if (registrations.size() == 0) {
            System.out.println("No registrations yet.");
        } else {
            for (String reg : registrations) {
                System.out.println(reg);
            }
        }
    }

    // Admin login with username & password
    public static boolean adminLogin() {
        System.out.print("Enter admin username: ");
        String user = sc.nextLine();
        System.out.print("Enter password: ");
        String pass = sc.nextLine();
        return user.equals("admin") && pass.equals("1234"); // Hardcoded login
    }

    // Admin menu for event management
    public static void adminMenu() {
        while (true) {
            System.out.println("\n--- Admin Panel ---");
            System.out.println("1. View Events");
            System.out.println("2. Add New Event");
            System.out.println("3. View All Registrations");
            System.out.println("4. Logout");
            System.out.print("Choose: ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                showEvents(); // View event list
            } else if (choice == 2) {
                addEvent(); // Add new event
            } else if (choice == 3) {
                showRegistrations(); // Show all registrations
            } else if (choice == 4) {
                System.out.println("Admin logged out.");
                break; // Exit admin menu
            } else {
                System.out.println("Invalid option.");
            }
        }
    }

    // Admin adds a new event manually
    public static void addEvent() {
        System.out.print("Enter event name: ");
        String name = sc.nextLine();
        System.out.print("Enter category: ");
        String category = sc.nextLine();
        System.out.print("Total seats: ");
        int seats = sc.nextInt();
        sc.nextLine();
        System.out.print("Is it a paid event? (true/false): ");
        boolean isPaid = sc.nextBoolean();
        sc.nextLine();
        System.out.print("Minimum eligible year (1-4): ");
        int minYear = sc.nextInt();
        sc.nextLine();

        // Create and add event
        Event newEvent = new Event(name, category, seats, isPaid, minYear);
        events.add(newEvent);
        saveToFile(eventsFile, newEvent.saveFormat()); // Save event in file
        System.out.println("✅ Event added successfully!");
    }

    // Save any string data to the given file (used for both events and registrations)
    public static void saveToFile(String filename, String data) {
        try {
            FileWriter writer = new FileWriter(filename, true); // 'true' means append mode
            writer.write(data + "\n"); // Write line
            writer.close(); // Close writer
        } catch (IOException e) {
            System.out.println("❌ Error writing to file: " + filename);
        }
    }

    // Program starts from here
    public static void main(String[] args) {
        setFilePaths(); // Set file paths
        addEvents();    // Add default events

        while (true) {
            System.out.println("\n===== Event System Menu =====");
            System.out.println("1. Student Login");
            System.out.println("2. Admin Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                studentMenu(); // Open student menu
            } else if (choice == 2) {
                if (adminLogin()) {
                    adminMenu(); // Open admin menu
                } else {
                    System.out.println("❌ Invalid admin credentials.");
                }
            } else if (choice == 3) {
                System.out.println("Thank you!");
                break; // Exit the program
            } else {
                System.out.println("Invalid option.");
            }
        }
    }
}