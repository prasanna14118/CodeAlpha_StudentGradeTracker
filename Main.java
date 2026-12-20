import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Entry point for the CodeAlpha Student Grade Tracker console application.
 */
public class Main {
    private static final String DATA_FILE = "students.csv";

    public static void main(String[] args) {
        GradeTracker tracker = new GradeTracker(DATA_FILE);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        Ui.showStartupBanner();
        int loadedCount = tracker.load();
        if (loadedCount > 0) {
            Ui.printSuccess("Loaded " + loadedCount + " student record(s) from " + DATA_FILE + ".");
        } else {
            Ui.printInfo("Starting fresh (no existing records in " + DATA_FILE + ").");
        }
        Ui.pause(scanner);

        boolean running = true;
        while (running) {
            Ui.clearScreen();
            Ui.showMainMenu(tracker.getStudents().size());
            Ui.printPrompt("Choose an option (1-7): ");

            if (!scanner.hasNextLine()) {
                // Handle EOF gracefully by saving and exiting
                saveAndExit(tracker);
                break;
            }

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleAddStudent(tracker, scanner);
                case "2" -> handleAddGrades(tracker, scanner);
                case "3" -> handleSummaryReport(tracker, scanner);
                case "4" -> handleLeaderboard(tracker, scanner);
                case "5" -> handleStudentProfile(tracker, scanner);
                case "6" -> handleRemoveStudent(tracker, scanner);
                case "7" -> {
                    saveAndExit(tracker);
                    running = false;
                }
                default -> {
                    Ui.printError("Invalid choice \"" + choice + "\". Please enter a number from 1 to 7.");
                    Ui.pause(scanner);
                }
            }
        }

        scanner.close();
    }

    private static void handleAddStudent(GradeTracker tracker, Scanner scanner) {
        Ui.clearScreen();
        Ui.printHeader("➕  ADD NEW STUDENT");
        System.out.println();

        String id = readValidatedField(scanner, "Enter Student ID (no commas): ", "Student ID");
        if (id == null) {
            return;
        }

        if (tracker.findById(id) != null) {
            Ui.printError("A student with ID \"" + id + "\" already exists.");
            Ui.pause(scanner);
            return;
        }

        String name = readValidatedField(scanner, "Enter Student Name (no commas): ", "Student Name");
        if (name == null) {
            return;
        }

        if (tracker.addStudent(id, name)) {
            Ui.printSuccess("Added student: " + name + " (ID: " + id + ")");
        } else {
            Ui.printError("Could not add student. Duplicate ID \"" + id + "\".");
        }
        Ui.pause(scanner);
    }

    private static void handleAddGrades(GradeTracker tracker, Scanner scanner) {
        Ui.clearScreen();
        Ui.printHeader("📝  ADD GRADES TO A STUDENT");
        System.out.println();

        if (tracker.getStudents().isEmpty()) {
            Ui.printWarning("No students registered yet. Add a student first.");
            Ui.pause(scanner);
            return;
        }

        Student student = promptAndFindStudent(tracker, scanner);
        if (student == null) {
            return;
        }

        Ui.printInfo("Adding grades for " + student.getName() + " (" + student.getId() + ").");
        Ui.printInfo("Enter scores from 0 to 100. Type \"done\" to finish.");
        System.out.println();

        int addedCount = 0;
        while (true) {
            Ui.printPrompt("Grade #" + (student.getGrades().size() + 1) + " (or 'done'): ");
            if (!scanner.hasNextLine()) {
                break;
            }

            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("done")) {
                break;
            }
            if (input.isEmpty()) {
                Ui.printWarning("Please enter a number between 0 and 100, or type \"done\".");
                continue;
            }

            try {
                double grade = Double.parseDouble(input);
                if (Double.isNaN(grade) || Double.isInfinite(grade) || grade < 0.0 || grade > 100.0) {
                    Ui.printError("Grade must be between 0 and 100.");
                    continue;
                }
                student.addGrade(grade);
                addedCount++;
                Ui.printSuccess("Recorded grade: " + grade + "  |  New average: "
                    + String.format("%.2f%% (%s)", student.getAverage(), student.getLetterGrade()));
            } catch (NumberFormatException e) {
                Ui.printError("Invalid input \"" + input + "\". Enter a numeric score (0-100) or \"done\".");
            }
        }

        System.out.println();
        if (addedCount > 0) {
            Ui.printSuccess("Saved " + addedCount + " new grade(s) for " + student.getName() + ".");
        } else {
            Ui.printInfo("No grades were added.");
        }
        Ui.pause(scanner);
    }

    private static void handleSummaryReport(GradeTracker tracker, Scanner scanner) {
        Ui.clearScreen();
        Ui.showSummaryReport(tracker.getStudents());
        Ui.pause(scanner);
    }

    private static void handleLeaderboard(GradeTracker tracker, Scanner scanner) {
        Ui.clearScreen();
        Ui.showLeaderboard(tracker.getRanking());
        Ui.pause(scanner);
    }

    private static void handleStudentProfile(GradeTracker tracker, Scanner scanner) {
        Ui.clearScreen();
        Ui.printHeader("👤  VIEW STUDENT PROFILE");
        System.out.println();

        if (tracker.getStudents().isEmpty()) {
            Ui.printWarning("No students registered yet.");
            Ui.pause(scanner);
            return;
        }

        Student student = promptAndFindStudent(tracker, scanner);
        if (student == null) {
            return;
        }

        System.out.println();
        Ui.showStudentProfile(student);
        Ui.pause(scanner);
    }

    private static void handleRemoveStudent(GradeTracker tracker, Scanner scanner) {
        Ui.clearScreen();
        Ui.printHeader("❌  REMOVE STUDENT");
        System.out.println();

        if (tracker.getStudents().isEmpty()) {
            Ui.printWarning("No students registered yet.");
            Ui.pause(scanner);
            return;
        }

        Student student = promptAndFindStudent(tracker, scanner);
        if (student == null) {
            return;
        }

        Ui.printWarning("About to remove: " + student.getName() + " (ID: " + student.getId() + ")");
        Ui.printPrompt("Confirm removal? (y/n): ");
        if (!scanner.hasNextLine()) {
            return;
        }

        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("y") || confirm.equalsIgnoreCase("yes")) {
            if (tracker.removeStudent(student.getId())) {
                Ui.printSuccess("Removed student " + student.getName() + " (" + student.getId() + ").");
            } else {
                Ui.printError("Student could not be removed.");
            }
        } else {
            Ui.printInfo("Removal cancelled.");
        }
        Ui.pause(scanner);
    }

    private static void saveAndExit(GradeTracker tracker) {
        Ui.showSavingAnimation(DATA_FILE);
        if (tracker.save()) {
            Ui.printSuccess("All " + tracker.getStudents().size() + " record(s) saved to " + DATA_FILE + ". Goodbye!");
        } else {
            Ui.printError("Exiting with unsaved changes due to a file error.");
        }
    }

    /**
     * Prompts until a non-empty, comma-free string is entered (or returns null on EOF).
     */
    private static String readValidatedField(Scanner scanner, String prompt, String fieldName) {
        while (true) {
            Ui.printPrompt(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                Ui.printError(fieldName + " cannot be empty.");
                continue;
            }
            if (value.contains(",")) {
                Ui.printError(fieldName + " cannot contain commas (',').");
                continue;
            }
            return value;
        }
    }

    /**
     * Prompts for a student ID, validates it, and looks up the student.
     */
    private static Student promptAndFindStudent(GradeTracker tracker, Scanner scanner) {
        String id = readValidatedField(scanner, "Enter Student ID: ", "Student ID");
        if (id == null) {
            return null;
        }
        Student student = tracker.findById(id);
        if (student == null) {
            Ui.printError("No student found with ID \"" + id + "\".");
            Ui.pause(scanner);
            return null;
        }
        return student;
    }
}
