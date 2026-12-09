package com.sms.model;

/**
 * Represents a Student-Course enrollment record with marks and grade.
 */
public class Enrollment {
    private int enrollmentId;
    private int studentId;
    private int courseId;
    private String academicYear;
    private Double marks;
    private String grade;

    public Enrollment() {}

    public Enrollment(int studentId, int courseId, String academicYear, Double marks, String grade) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.academicYear = academicYear;
        this.marks = marks;
        this.grade = grade;
    }

    public int getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public Double getMarks() { return marks; }
    public void setMarks(Double marks) { this.marks = marks; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
}
