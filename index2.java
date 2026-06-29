import java.util.*;

/**
 * Student Attendance Management System
 * --------------------------------------
 * Console-based Java application with two roles:
 *   STAFF   -> add students, mark attendance, view reports
 *   STUDENT -> view their own attendance record
 *
 * Data is stored in memory only (ArrayList + HashMap) and is lost
 * when the program exits. No file or database storage is used.
 */
public class StudentAttendanceManagementSystem {

    // ---------- Data Model ----------

    static class Student {
        int id;
        String name;
        // date (e.g. "29-06-2026") -> true if present, false if absent
        LinkedHashMap<String, Boolean> attendance = new LinkedHashMap<>();

        Student(int id, String name) {
            this.id = id;
            this.name = name;
        }

        int totalDaysMarked() {
            return attendance.size();
        }

        int totalPresent() {
            int count = 0;
            for (boolean present : attendance.values()) {
                if (present) count++;
            }
            return count;
        }

        double attendancePercentage() {
            if (totalDaysMarked() == 0) return 0.0;
            return (totalPresent() * 100.0) / totalDaysMarked();
        }
    }

    // ---------- In-memory storage ----------

    private static final List<Student> students = new ArrayList<>();
    private static int nextId = 1;
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println(" STUDENT ATTENDANCE MANAGEMENT SYSTEM");
        System.out.println("=========================================");

        boolean exit = false;
        while (!exit) {
            System.out.println("\nLogin as:");
            System.out.println("1. Staff");
            System.out.println("2. Student");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            int choice = readInt();
            switch (choice) {
                case 1:
                    staffMenu();
                    break;
                case 2:
                    studentMenu();
                    break;
                case 3:
                    exit = true;
                    System.out.println("Exiting. All in-memory data will be lost. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.");
            }
        }
        scanner.close();
    }

    // ---------- Staff Role ----------

    private static void staffMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----- STAFF MENU -----");
            System.out.println("1. Add Student");
            System.out.println("2. Mark Attendance");
            System.out.println("3. View All Students");
            System.out.println("4. View Attendance Report (single student)");
            System.out.println("5. View Attendance Report (all students)");
            System.out.println("6. Back to Login");
            System.out.print("Enter choice: ");

            int choice = readInt();
            switch (choice) {
                case 1: addStudent(); break;
                case 2: markAttendance(); break;
                case 3: viewAllStudents(); break;
                case 4: viewSingleReport(); break;
                case 5: viewAllReports(); break;
                case 6: back = true; break;
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void addStudent() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Student name cannot be empty. Student not added.");
            return;
        }

        Student student = new Student(nextId, name);
        students.add(student);
        System.out.println("Added: " + student.name + " (ID: " + student.id + ")");
        nextId++;
    }

    private static void markAttendance() {
        if (students.isEmpty()) {
            System.out.println("No students added yet. Add a student first.");
            return;
        }

        System.out.print("Enter date (e.g. 29-06-2026): ");
        String date = scanner.nextLine().trim();
        if (date.isEmpty()) {
            System.out.println("Date cannot be empty. Attendance not marked.");
            return;
        }

        viewAllStudents();
        System.out.println("\nMark attendance for " + date + ":");

        for (Student s : students) {
            System.out.print(s.name + " (ID: " + s.id + ") - Present? (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();
            boolean present = input.equals("y") || input.equals("yes");
            s.attendance.put(date, present);
        }
        System.out.println("Attendance marked for " + date + ".");
    }

    private static void viewAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students added yet.");
            return;
        }
        System.out.println("\n----- STUDENT LIST -----");
        System.out.printf("%-5s %-20s%n", "ID", "Name");
        for (Student s : students) {
            System.out.printf("%-5d %-20s%n", s.id, s.name);
        }
    }

    private static void viewSingleReport() {
        Student s = findStudentByPrompt();
        if (s == null) return;
        printReport(s);
    }

    private static void viewAllReports() {
        if (students.isEmpty()) {
            System.out.println("No students added yet.");
            return;
        }
        for (Student s : students) {
            printReport(s);
        }
    }

    private static void printReport(Student s) {
        System.out.println("\n----- ATTENDANCE REPORT -----");
        System.out.println("Student: " + s.name + " (ID: " + s.id + ")");
        if (s.attendance.isEmpty()) {
            System.out.println("No attendance records yet.");
            return;
        }
        System.out.printf("%-15s %-10s%n", "Date", "Status");
        for (Map.Entry<String, Boolean> entry : s.attendance.entrySet()) {
            String status = entry.getValue() ? "Present" : "Absent";
            System.out.printf("%-15s %-10s%n", entry.getKey(), status);
        }
        System.out.printf("Total Days: %d | Present: %d | Attendance: %.2f%%%n",
                s.totalDaysMarked(), s.totalPresent(), s.attendancePercentage());
    }

    // ---------- Student Role ----------

    private static void studentMenu() {
        if (students.isEmpty()) {
            System.out.println("No students have been added by staff yet. Please check back later.");
            return;
        }

        Student s = findStudentByPrompt();
        if (s == null) return;

        boolean back = false;
        while (!back) {
            System.out.println("\n----- STUDENT MENU (" + s.name + ") -----");
            System.out.println("1. View My Attendance Report");
            System.out.println("2. Back to Login");
            System.out.print("Enter choice: ");

            int choice = readInt();
            switch (choice) {
                case 1: printReport(s); break;
                case 2: back = true; break;
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // ---------- Helper Methods ----------

    private static Student findStudentByPrompt() {
        System.out.print("Enter your Student ID: ");
        int id = readInt();
        for (Student s : students) {
            if (s.id == id) return s;
        }
        System.out.println("No student found with ID " + id + ".");
        return null;
    }

    /**
     * Reads an integer from the scanner safely.
     * Returns -1 if the input is not a valid integer, so callers
     * can fall through to their "invalid choice" handling.
     */
    private static int readInt() {
        String line = scanner.nextLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
