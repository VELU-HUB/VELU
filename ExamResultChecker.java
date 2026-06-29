import java.util.Scanner;

/**
 * Exam Result Checker
 * ---------------------
 * Console-based Java program that takes a student's name and marks
 * for 5 subjects (each out of 100), then calculates:
 *   - Total marks (out of 500)
 *   - Percentage
 *   - Grade (A+, A, B, C, D, F)
 *   - Overall Pass/Fail status
 *
 * Pass rule: a student must score at least 35 in EVERY subject to pass.
 * (This is a common convention; change PASS_MARK below if your
 * institution uses a different cutoff.)
 */
public class ExamResultChecker {

    private static final int NUM_SUBJECTS = 5;
    private static final int MAX_MARK_PER_SUBJECT = 100;
    private static final int PASS_MARK = 35; // minimum mark per subject to pass that subject

    private static final String[] DEFAULT_SUBJECT_NAMES = {
            "Subject 1", "Subject 2", "Subject 3", "Subject 4", "Subject 5"
    };

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("===================================================");
        System.out.println("              EXAM RESULT CHECKER");
        System.out.println("===================================================");

        boolean checkAnother = true;
        while (checkAnother) {
            processOneStudent();

            System.out.print("\nCheck another student's result? (y/n): ");
            String again = scanner.nextLine().trim().toLowerCase();
            checkAnother = again.equals("y") || again.equals("yes");
        }

        System.out.println("\nThank you for using the Exam Result Checker. Goodbye!");
        scanner.close();
    }

    private static void processOneStudent() {
        System.out.print("\nEnter student name: ");
        String name = scanner.nextLine().trim();
        while (name.isEmpty()) {
            System.out.print("Name cannot be empty. Enter student name: ");
            name = scanner.nextLine().trim();
        }

        int[] marks = new int[NUM_SUBJECTS];
        String[] subjectNames = new String[NUM_SUBJECTS];

        for (int i = 0; i < NUM_SUBJECTS; i++) {
            System.out.print("Enter name of Subject " + (i + 1) + " (or press Enter to use default): ");
            String subjectName = scanner.nextLine().trim();
            subjectNames[i] = subjectName.isEmpty() ? DEFAULT_SUBJECT_NAMES[i] : subjectName;

            marks[i] = readValidMark(subjectNames[i]);
        }

        int total = 0;
        for (int m : marks) {
            total += m;
        }

        int maxTotal = NUM_SUBJECTS * MAX_MARK_PER_SUBJECT;
        double percentage = (total * 100.0) / maxTotal;

        boolean passed = true;
        for (int m : marks) {
            if (m < PASS_MARK) {
                passed = false;
                break;
            }
        }

        String grade = calculateGrade(percentage, passed);

        printResultCard(name, subjectNames, marks, total, maxTotal, percentage, grade, passed);
    }

    /**
     * Repeatedly prompts until a valid integer mark between 0 and
     * MAX_MARK_PER_SUBJECT (inclusive) is entered.
     */
    private static int readValidMark(String subjectName) {
        while (true) {
            System.out.print("Enter marks for " + subjectName + " (0-" + MAX_MARK_PER_SUBJECT + "): ");
            String input = scanner.nextLine().trim();
            try {
                int mark = Integer.parseInt(input);
                if (mark < 0 || mark > MAX_MARK_PER_SUBJECT) {
                    System.out.println("Marks must be between 0 and " + MAX_MARK_PER_SUBJECT + ". Please try again.");
                    continue;
                }
                return mark;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    /**
     * Grade bands based on percentage. If the student failed (scored below
     * the pass mark in any subject), the grade is always F, regardless of
     * overall percentage.
     */
    private static String calculateGrade(double percentage, boolean passed) {
        if (!passed) return "F";

        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        if (percentage >= 35) return "E";
        return "F";
    }

    private static void printResultCard(String name, String[] subjectNames, int[] marks,
                                         int total, int maxTotal, double percentage,
                                         String grade, boolean passed) {
        System.out.println("\n---------------------------------------------------");
        System.out.println("                  RESULT CARD");
        System.out.println("---------------------------------------------------");
        System.out.println("Student Name : " + name);
        System.out.println("---------------------------------------------------");
        System.out.printf("%-25s %-10s%n", "Subject", "Marks (/" + MAX_MARK_PER_SUBJECT + ")");
        System.out.println("---------------------------------------------------");
        for (int i = 0; i < subjectNames.length; i++) {
            System.out.printf("%-25s %-10d%n", subjectNames[i], marks[i]);
        }
        System.out.println("---------------------------------------------------");
        System.out.println("Total Marks  : " + total + " / " + maxTotal);
        System.out.printf("Percentage   : %.2f%%%n", percentage);
        System.out.println("Grade        : " + grade);
        System.out.println("Result       : " + (passed ? "PASS" : "FAIL"));
        System.out.println("---------------------------------------------------");

        if (!passed) {
            System.out.println("Note: A subject mark below " + PASS_MARK + " results in an overall FAIL,");
            System.out.println("      regardless of total percentage.");
        }
    }
}
