package com.sms;

import com.sms.dao.AnalyticsDAO;
import com.sms.dao.EnrollmentDAO;
import com.sms.dao.StudentDAO;
import com.sms.model.Student;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Interactive CLI entry point for the Student Management System.
 */
public class Main {

    private static final StudentDAO studentDAO = new StudentDAO();
    private static final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private static final AnalyticsDAO analyticsDAO = new AnalyticsDAO();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            System.out.println();
            try {
                switch (choice) {
                    case "1" -> handleAddStudent();
                    case "2" -> handleViewAllStudents();
                    case "3" -> handleSearchStudents();
                    case "4" -> handleUpdateStudent();
                    case "5" -> handleDeleteStudent();
                    case "6" -> handleEnrollStudent();
                    case "7" -> handleUpdateMarks();
                    case "8" -> handleViewTranscript();
                    case "9" -> handleDepartmentSummary();
                    case "10" -> handleTopPerformers();
                    case "11" -> handleCourseStats();
                    case "0" -> {
                        running = false;
                        System.out.println("Exiting Student Management System. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please choose 0-11.");
                }
            } catch (SQLException e) {
                System.err.println("[Database Error] " + e.getMessage());
            } catch (Exception e) {
                System.err.println("[Input Error] " + e.getMessage());
            }
        }
    }

    private static void printBanner() {
        System.out.println("==================================================================");
        System.out.println("        STUDENT MANAGEMENT SYSTEM  |  Java 17 + MySQL (JDBC)      ");
        System.out.println("==================================================================");
    }

    private static void printMenu() {
        System.out.println("\n--- MAIN MENU ----------------------------------------------------");
        System.out.println(" [CRUD Operations]");
        System.out.println("  1. Add New Student");
        System.out.println("  2. View All Students (JOIN Departments)");
        System.out.println("  3. Search Students (Name / Roll Number)");
        System.out.println("  4. Update Student Contact & Status");
        System.out.println("  5. Delete Student");
        System.out.println(" [Enrollments & Grades]");
        System.out.println("  6. Enroll Student in Course");
        System.out.println("  7. Record / Update Student Marks");
        System.out.println("  8. View Student Transcript (SQL View)");
        System.out.println(" [SQL Analytics (JOIN, GROUP BY, ORDER BY, Aggregates)]");
        System.out.println("  9. Department-wise Summary");
        System.out.println(" 10. Top Performers Leaderboard");
        System.out.println(" 11. Course Performance Statistics");
        System.out.println("  0. Exit");
        System.out.print("Select an option: ");
    }

    private static void handleAddStudent() throws SQLException {
        System.out.print("Roll Number (e.g., CSE2024001): ");
        String roll = scanner.nextLine().trim();
        System.out.print("First Name: ");
        String first = scanner.nextLine().trim();
        System.out.print("Last Name: ");
        String last = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Date of Birth (YYYY-MM-DD): ");
        LocalDate dob = LocalDate.parse(scanner.nextLine().trim());
        System.out.print("Department ID (1=CSE, 2=ECE, 3=IT, 4=ME): ");
        int deptId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Enrollment Year (e.g., 2024): ");
        int year = Integer.parseInt(scanner.nextLine().trim());

        Student s = new Student(roll, first, last, email, phone, dob, deptId, year, "ACTIVE");
        int id = studentDAO.addStudent(s);
        System.out.println(id > 0
                ? "Student added successfully with ID: " + id
                : "Failed to add student.");
    }

    private static void handleViewAllStudents() throws SQLException {
        List<Student> students = studentDAO.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.printf("%-12s %-22s %-26s %-6s %-6s %-10s%n",
                "ROLL NO", "NAME", "EMAIL", "DEPT", "YEAR", "STATUS");
        System.out.println("-".repeat(88));
        for (Student s : students) {
            System.out.printf("%-12s %-22s %-26s %-6s %-6d %-10s%n",
                    s.getRollNumber(), s.getFullName(), s.getEmail(),
                    s.getDeptCode(), s.getEnrollmentYear(), s.getStatus());
        }
    }

    private static void handleSearchStudents() throws SQLException {
        System.out.print("Enter name or roll number keyword: ");
        String keyword = scanner.nextLine().trim();
        List<Student> results = studentDAO.searchStudents(keyword);
        if (results.isEmpty()) {
            System.out.println("No matching students found.");
            return;
        }
        System.out.printf("%-12s %-22s %-26s %-6s %-10s%n",
                "ROLL NO", "NAME", "EMAIL", "DEPT", "STATUS");
        System.out.println("-".repeat(80));
        for (Student s : results) {
            System.out.printf("%-12s %-22s %-26s %-6s %-10s%n",
                    s.getRollNumber(), s.getFullName(), s.getEmail(), s.getDeptCode(), s.getStatus());
        }
    }

    private static void handleUpdateStudent() throws SQLException {
        System.out.print("Enter Roll Number to update: ");
        String roll = scanner.nextLine().trim();
        Optional<Student> existing = studentDAO.findByRollNumber(roll);
        if (existing.isEmpty()) {
            System.out.println("Student not found.");
            return;
        }
        System.out.print("New Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("New Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("New Status (ACTIVE / GRADUATED / SUSPENDED): ");
        String status = scanner.nextLine().trim().toUpperCase();

        boolean ok = studentDAO.updateStudentContactAndStatus(roll, email, phone, status);
        System.out.println(ok ? "Student updated successfully." : "Update failed.");
    }

    private static void handleDeleteStudent() throws SQLException {
        System.out.print("Enter Roll Number to delete: ");
        String roll = scanner.nextLine().trim();
        boolean ok = studentDAO.deleteByRollNumber(roll);
        System.out.println(ok ? "Student deleted." : "Student not found.");
    }

    private static void handleEnrollStudent() throws SQLException {
        System.out.print("Enter Student Roll Number: ");
        String roll = scanner.nextLine().trim();
        Optional<Student> student = studentDAO.findByRollNumber(roll);
        if (student.isEmpty()) {
            System.out.println("Student not found.");
            return;
        }
        List<String[]> courses = enrollmentDAO.getAllCourses();
        System.out.printf("%-4s %-8s %-36s %-7s %-6s %-4s%n", "ID", "CODE", "COURSE NAME", "CREDITS", "DEPT", "SEM");
        System.out.println("-".repeat(70));
        for (String[] c : courses) {
            System.out.printf("%-4s %-8s %-36s %-7s %-6s %-4s%n", c[0], c[1], c[2], c[3], c[4], c[5]);
        }
        System.out.print("Enter Course ID: ");
        int courseId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Academic Year (e.g., 2025-2026): ");
        String year = scanner.nextLine().trim();

        boolean ok = enrollmentDAO.enrollStudent(student.get().getStudentId(), courseId, year);
        System.out.println(ok ? "Student enrolled successfully." : "Enrollment failed.");
    }

    private static void handleUpdateMarks() throws SQLException {
        System.out.print("Enter Student Roll Number: ");
        String roll = scanner.nextLine().trim();
        Optional<Student> student = studentDAO.findByRollNumber(roll);
        if (student.isEmpty()) {
            System.out.println("Student not found.");
            return;
        }
        System.out.print("Enter Course ID: ");
        int courseId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Academic Year (e.g., 2025-2026): ");
        String year = scanner.nextLine().trim();
        System.out.print("Marks (0-100): ");
        double marks = Double.parseDouble(scanner.nextLine().trim());

        boolean ok = enrollmentDAO.updateMarks(student.get().getStudentId(), courseId, year, marks);
        System.out.println(ok ? "Marks & grade updated successfully." : "Enrollment record not found.");
    }

    private static void handleViewTranscript() throws SQLException {
        System.out.print("Enter Student Roll Number: ");
        String roll = scanner.nextLine().trim();
        List<String[]> rows = analyticsDAO.getStudentTranscript(roll);
        if (rows.isEmpty()) {
            System.out.println("No transcript records found for " + roll);
            return;
        }
        System.out.printf("%-8s %-36s %-7s %-10s %-8s %-6s%n",
                "CODE", "COURSE", "CREDITS", "YEAR", "MARKS", "GRADE");
        System.out.println("-".repeat(80));
        for (String[] r : rows) {
            System.out.printf("%-8s %-36s %-7s %-10s %-8s %-6s%n", r[0], r[1], r[2], r[3], r[4], r[5]);
        }
    }

    private static void handleDepartmentSummary() throws SQLException {
        List<String[]> rows = analyticsDAO.getDepartmentSummary();
        System.out.printf("%-6s %-32s %-10s %-10s %-10s%n",
                "CODE", "DEPARTMENT", "STUDENTS", "AVG MARKS", "HIGHEST");
        System.out.println("-".repeat(74));
        for (String[] r : rows) {
            System.out.printf("%-6s %-32s %-10s %-10s %-10s%n", r[0], r[1], r[2], r[3], r[4]);
        }
    }

    private static void handleTopPerformers() throws SQLException {
        List<String[]> rows = analyticsDAO.getTopPerformers(5);
        System.out.printf("%-12s %-22s %-6s %-8s %-8s %-10s%n",
                "ROLL NO", "NAME", "DEPT", "COURSES", "CREDITS", "AVG MARKS");
        System.out.println("-".repeat(72));
        for (String[] r : rows) {
            System.out.printf("%-12s %-22s %-6s %-8s %-8s %-10s%n", r[0], r[1], r[2], r[3], r[4], r[5]);
        }
    }

    private static void handleCourseStats() throws SQLException {
        List<String[]> rows = analyticsDAO.getCourseStatistics();
        System.out.printf("%-8s %-36s %-9s %-9s %-8s %-8s%n",
                "CODE", "COURSE", "ENROLLED", "AVG", "MIN", "MAX");
        System.out.println("-".repeat(82));
        for (String[] r : rows) {
            System.out.printf("%-8s %-36s %-9s %-9s %-8s %-8s%n", r[0], r[1], r[2], r[3], r[4], r[5]);
        }
    }
}
