package com.sms.model;

/**
 * Represents a Course entity mapped to the {@code courses} table.
 */
public class Course {
    private int courseId;
    private String courseCode;
    private String courseName;
    private int credits;
    private int deptId;
    private int semester;

    public Course() {}

    public Course(int courseId, String courseCode, String courseName, int credits, int deptId, int semester) {
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.credits = credits;
        this.deptId = deptId;
        this.semester = semester;
    }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public int getDeptId() { return deptId; }
    public void setDeptId(int deptId) { this.deptId = deptId; }

    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
}
