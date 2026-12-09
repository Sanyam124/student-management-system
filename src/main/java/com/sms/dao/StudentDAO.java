package com.sms.dao;

import com.sms.config.DBConnection;
import com.sms.model.Student;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Student CRUD operations using JDBC PreparedStatements.
 */
public class StudentDAO {

    /**
     * Inserts a new student record and populates its generated {@code studentId}.
     */
    public int addStudent(Student student) throws SQLException {
        String sql = """
                INSERT INTO students (roll_number, first_name, last_name, email, phone, date_of_birth, dept_id, enrollment_year, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, student.getRollNumber());
            ps.setString(2, student.getFirstName());
            ps.setString(3, student.getLastName());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getPhone());
            ps.setDate(6, Date.valueOf(student.getDateOfBirth()));
            ps.setInt(7, student.getDeptId());
            ps.setInt(8, student.getEnrollmentYear());
            ps.setString(9, student.getStatus() != null ? student.getStatus() : "ACTIVE");

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        student.setStudentId(id);
                        return id;
                    }
                }
            }
            return -1;
        }
    }

    /**
     * Retrieves all students joined with their department details, ordered by roll number.
     */
    public List<Student> getAllStudents() throws SQLException {
        String sql = """
                SELECT s.student_id, s.roll_number, s.first_name, s.last_name, s.email, s.phone,
                       s.date_of_birth, s.dept_id, d.dept_code, d.dept_name, s.enrollment_year, s.status
                FROM students s
                INNER JOIN departments d ON s.dept_id = d.dept_id
                ORDER BY s.roll_number ASC
                """;
        List<Student> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * Finds a student by their roll number (case-insensitive).
     */
    public Optional<Student> findByRollNumber(String rollNumber) throws SQLException {
        String sql = """
                SELECT s.student_id, s.roll_number, s.first_name, s.last_name, s.email, s.phone,
                       s.date_of_birth, s.dept_id, d.dept_code, d.dept_name, s.enrollment_year, s.status
                FROM students s
                INNER JOIN departments d ON s.dept_id = d.dept_id
                WHERE UPPER(s.roll_number) = UPPER(?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Searches students by partial match on first name, last name, or roll number.
     */
    public List<Student> searchStudents(String keyword) throws SQLException {
        String sql = """
                SELECT s.student_id, s.roll_number, s.first_name, s.last_name, s.email, s.phone,
                       s.date_of_birth, s.dept_id, d.dept_code, d.dept_name, s.enrollment_year, s.status
                FROM students s
                INNER JOIN departments d ON s.dept_id = d.dept_id
                WHERE LOWER(s.first_name) LIKE LOWER(?)
                   OR LOWER(s.last_name) LIKE LOWER(?)
                   OR LOWER(s.roll_number) LIKE LOWER(?)
                ORDER BY s.last_name ASC, s.first_name ASC
                """;
        String pattern = "%" + keyword.trim() + "%";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Updates a student's email, phone, and status by roll number.
     */
    public boolean updateStudentContactAndStatus(String rollNumber, String email, String phone, String status) throws SQLException {
        String sql = "UPDATE students SET email = ?, phone = ?, status = ? WHERE UPPER(roll_number) = UPPER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, phone);
            ps.setString(3, status);
            ps.setString(4, rollNumber.trim());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a student by roll number (cascades to enrollments).
     */
    public boolean deleteByRollNumber(String rollNumber) throws SQLException {
        String sql = "DELETE FROM students WHERE UPPER(roll_number) = UPPER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rollNumber.trim());
            return ps.executeUpdate() > 0;
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("student_id"));
        s.setRollNumber(rs.getString("roll_number"));
        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        s.setDeptId(rs.getInt("dept_id"));
        s.setDeptCode(rs.getString("dept_code"));
        s.setDeptName(rs.getString("dept_name"));
        s.setEnrollmentYear(rs.getInt("enrollment_year"));
        s.setStatus(rs.getString("status"));
        return s;
    }
}
