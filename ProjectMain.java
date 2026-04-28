import java.util.*;

/**
 * Cafeteria Line Manager
 * Simulates a queue with normal and VIP arrivals, serving, and wait-time stats.
 */
public class ProjectMain {

    // the two main data structures + helper for no duplicates
    private static ArrayDeque<String> line = new ArrayDeque<>();
    private static HashMap<String, Integer> arrivalTimes = new HashMap<>();
    private static HashSet<String> allNames = new HashSet<>();

    // time + statistics data
    private static int currentTime = 0;
    private static long totalWait = 0;
    private static int servedCount = 0;

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in); // scanner, a java input reader initialisation

        printHelp(); // help menu is called at the beginning of the program

        while (true) { // looping while function that executes the program and accepts commands contstantly
            System.out.print("> ");
            String input = scanner.nextLine().trim(); // the part where users input is taken

            if (input.isEmpty()) {
                System.out.println("Invalid command.");
                continue;
            } // empty input handler

            String[] parts = input.split("\\s+"); // this line turns input into array and splits for program to read
            String command = parts[0].toUpperCase(); // enables command reader to be case-insensitive

            switch (command) { // this is the part that recognizes what command user is trying to use and executes the right function
                case "HELP":
                    printHelp();
                    break;

                case "ARRIVE":
                    handleArrive(parts, false);
                    break;

                case "VIP_ARRIVE":
                    handleArrive(parts, true);
                    break;

                case "SERVE":
                    handleServe();
                    break;

                case "LEAVE":
                    handleLeave(parts);
                    break;

                case "PEEK":
                    handlePeek();
                    break;

                case "SIZE":
                    System.out.println("Size: " + line.size());
                    break;

                case "PRINT":
                    System.out.println("Line (front -> back): " + line);
                    break;

                case "TICK":
                    handleTick(parts);
                    break;

                case "STATS":
                    handleStats();
                    break;

                case "EXIT":
                    System.out.println("Goodbye!");
                    return;

                default:
                    System.out.println("Unknown command. Type HELP.");
            }
        }
    }

    private static void printHelp() { // function that prints every command
        System.out.println("Cafeteria Line Manager — Commands:");
        System.out.println("HELP");
        System.out.println("ARRIVE <name>");
        System.out.println("VIP_ARRIVE <name>");
        System.out.println("SERVE");
        System.out.println("LEAVE <name>");
        System.out.println("PEEK");
        System.out.println("SIZE");
        System.out.println("TICK <minutes>");
        System.out.println("STATS");
        System.out.println("PRINT");
        System.out.println("EXIT");
    }

    private static void handleArrive(String[] parts, boolean isVIP) { // arrival command, that handles putting a person in line
        if (parts.length != 2) {
            System.out.println("Invalid usage. Format: ARRIVE <name>");
            return;
        }

        String name = parts[1];

        // we validate name
        if (!isValidName(name)) {
            System.out.println("Invalid name.");
            return;
        }

        // we check for duplicates
        if (allNames.contains(name) || arrivalTimes.containsKey(name)) {
            System.out.println("Name already in system");
            return;
        }
        allNames.add(name);

        // this function adds to the line and dependent on vip or not puts them in their respectful place
        if (isVIP) {
            line.addFirst(name);
            arrivalTimes.put(name, currentTime);
            System.out.println("VIP " + name + " arrived at time " + currentTime +
                    " (front). Line size = " + line.size());
        } else {
            line.addLast(name);
            arrivalTimes.put(name, currentTime);
            System.out.println(name + " arrived at time " + currentTime +
                    ". Line size = " + line.size());
        }
    }

    private static void handleServe() { // command that serves people in the line starting from the fornt
        if (line.isEmpty()) {
            System.out.println("No one to serve.");
            return;
        }

        String name = line.removeFirst();
        int arrivalTime = arrivalTimes.remove(name);

        int wait = currentTime - arrivalTime;
        totalWait += wait;
        servedCount++;

        System.out.println("Served: " + name + " (waited " + wait + " min).");
    }

    private static void handleLeave(String[] parts) { // this command handles someone leaving without getting served
        if (parts.length != 2) {
            System.out.println("Invalid usage. Format: LEAVE <name>");
            return;
        }

        String name = parts[1];

        if (!line.contains(name)) {
            System.out.println("Not found");
            return;
        }

        line.removeFirstOccurrence(name);
        arrivalTimes.remove(name);

        System.out.println(name + " left the line voluntarily. Line size = " + line.size());
    }

    private static void handlePeek() { // this commands allows you to see the next in line
        if (line.isEmpty()) {
            System.out.println("Line is empty.");
        } else {
            System.out.println("Next: " + line.peekFirst());
        }
    }

    private static void handleTick(String[] parts) { // this command handles time passage
        if (parts.length != 2) {
            System.out.println("Invalid usage. Format: TICK <minutes>");
            return;
        }

        try {
            int minutes = Integer.parseInt(parts[1]);

            if (minutes < 0) {
                System.out.println("Invalid time. Must be >= 0.");
                return;
            }

            currentTime += minutes;
            System.out.println("Time advanced by " + minutes +
                    " minutes. Current time = " + currentTime);

        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
        }
    }

    private static void handleStats() { // command that handles statistics
        double avg = (servedCount == 0) ? 0.0 : (double) totalWait / servedCount;

        System.out.printf("Served count = %d, Avg wait = %.2f min.%n",
                servedCount, avg);
    }

    private static boolean isValidName(String name) { // function that validates the name, helper function
        return name != null && !name.trim().isEmpty() && !name.contains(" ");
    }
}