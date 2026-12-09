package com.sms.dao;

import com.sms.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages student course enrollments and grade updates.
 */
public class EnrollmentDAO {

    /**
     * Enrolls a student in a course for a given academic year.
     */
    public boolean enrollStudent(int studentId, int courseId, String academicYear) throws SQLException {
        String sql = "INSERT INTO enrollments (student_id, course_id, academic_year) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.setString(3, academicYear);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Updates marks and automatically computes letter grade within a JDBC transaction.
     */
    public boolean updateMarks(int studentId, int courseId, String academicYear, double marks) throws SQLException {
        String grade = computeGrade(marks);
        String sql = """
                UPDATE enrollments
                SET marks = ?, grade = ?
                WHERE student_id = ? AND course_id = ? AND academic_year = ?
                """;
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, marks);
                ps.setString(2, grade);
                ps.setInt(3, studentId);
                ps.setInt(4, courseId);
                ps.setString(5, academicYear);

                int updated = ps.executeUpdate();
                conn.commit();
                return updated > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Lists all available courses for selection in the CLI.
     */
    public List<String[]> getAllCourses() throws SQLException {
        String sql = """
                SELECT c.course_id, c.course_code, c.course_name, c.credits, d.dept_code, c.semester
                FROM courses c
                INNER JOIN departments d ON c.dept_id = d.dept_id
                ORDER BY d.dept_code, c.semester, c.course_code
                """;
        List<String[]> courses = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courses.add(new String[]{
                        String.valueOf(rs.getInt("course_id")),
                        rs.getString("course_code"),
                        rs.getString("course_name"),
                        String.valueOf(rs.getInt("credits")),
                        rs.getString("dept_code"),
                        String.valueOf(rs.getInt("semester"))
                });
            }
        }
        return courses;
    }

    public static String computeGrade(double marks) {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 75) return "B+";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C+";
        if (marks >= 50) return "C";
        if (marks >= 40) return "D";
        return "F";
    }
}
