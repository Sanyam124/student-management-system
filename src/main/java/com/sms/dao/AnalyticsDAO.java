package com.sms.dao;

import com.sms.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides SQL analytics queries using JOIN, GROUP BY, ORDER BY, HAVING, and aggregate functions.
 */
public class AnalyticsDAO {

    /**
     * 1. Department-wise Summary: LEFT JOIN + GROUP BY + COUNT + AVG + ORDER BY.
     */
    public List<String[]> getDepartmentSummary() throws SQLException {
        String sql = """
                SELECT d.dept_code,
                       d.dept_name,
                       COUNT(DISTINCT s.student_id) AS total_students,
                       ROUND(AVG(e.marks), 2) AS avg_marks,
                       MAX(e.marks) AS highest_marks
                FROM departments d
                LEFT JOIN students s ON d.dept_id = s.dept_id
                LEFT JOIN enrollments e ON s.student_id = e.student_id
                GROUP BY d.dept_id, d.dept_code, d.dept_name
                ORDER BY total_students DESC, avg_marks DESC
                """;
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[]{
                        rs.getString("dept_code"),
                        rs.getString("dept_name"),
                        String.valueOf(rs.getInt("total_students")),
                        rs.getObject("avg_marks") != null ? rs.getString("avg_marks") : "N/A",
                        rs.getObject("highest_marks") != null ? rs.getString("highest_marks") : "N/A"
                });
            }
        }
        return rows;
    }

    /**
     * 2. Top Performers Leaderboard: Multi-table INNER JOIN + GROUP BY + AVG + SUM + ORDER BY.
     */
    public List<String[]> getTopPerformers(int limit) throws SQLException {
        String sql = """
                SELECT s.roll_number,
                       CONCAT(s.first_name, ' ', s.last_name) AS student_name,
                       d.dept_code,
                       COUNT(e.course_id) AS courses_taken,
                       SUM(c.credits) AS total_credits,
                       ROUND(AVG(e.marks), 2) AS avg_marks
                FROM students s
                INNER JOIN departments d ON s.dept_id = d.dept_id
                INNER JOIN enrollments e ON s.student_id = e.student_id
                INNER JOIN courses c ON e.course_id = c.course_id
                WHERE e.marks IS NOT NULL
                GROUP BY s.student_id, s.roll_number, student_name, d.dept_code
                HAVING COUNT(e.course_id) >= 1
                ORDER BY avg_marks DESC, total_credits DESC
                LIMIT ?
                """;
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{
                            rs.getString("roll_number"),
                            rs.getString("student_name"),
                            rs.getString("dept_code"),
                            String.valueOf(rs.getInt("courses_taken")),
                            String.valueOf(rs.getInt("total_credits")),
                            rs.getString("avg_marks")
                    });
                }
            }
        }
        return rows;
    }

    /**
     * 3. Course Performance Stats: INNER JOIN + GROUP BY + COUNT + MIN + MAX + AVG.
     */
    public List<String[]> getCourseStatistics() throws SQLException {
        String sql = """
                SELECT c.course_code,
                       c.course_name,
                       COUNT(e.enrollment_id) AS enrolled_count,
                       ROUND(AVG(e.marks), 2) AS avg_marks,
                       MIN(e.marks) AS min_marks,
                       MAX(e.marks) AS max_marks
                FROM courses c
                LEFT JOIN enrollments e ON c.course_id = e.course_id
                GROUP BY c.course_id, c.course_code, c.course_name
                ORDER BY enrolled_count DESC, avg_marks DESC
                """;
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[]{
                        rs.getString("course_code"),
                        rs.getString("course_name"),
                        String.valueOf(rs.getInt("enrolled_count")),
                        rs.getObject("avg_marks") != null ? rs.getString("avg_marks") : "N/A",
                        rs.getObject("min_marks") != null ? rs.getString("min_marks") : "N/A",
                        rs.getObject("max_marks") != null ? rs.getString("max_marks") : "N/A"
                });
            }
        }
        return rows;
    }

    /**
     * 4. Student Transcript using the MySQL View {@code vw_student_transcript}.
     */
    public List<String[]> getStudentTranscript(String rollNumber) throws SQLException {
        String sql = """
                SELECT course_code, course_name, credits, academic_year, marks, grade
                FROM vw_student_transcript
                WHERE UPPER(roll_number) = UPPER(?)
                ORDER BY academic_year DESC, course_code ASC
                """;
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{
                            rs.getString("course_code"),
                            rs.getString("course_name"),
                            String.valueOf(rs.getInt("credits")),
                            rs.getString("academic_year"),
                            rs.getObject("marks") != null ? rs.getString("marks") : "Pending",
                            rs.getObject("grade") != null ? rs.getString("grade") : "-"
                    });
                }
            }
        }
        return rows;
    }
}
