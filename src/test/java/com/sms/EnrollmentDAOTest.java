package com.sms;

import com.sms.dao.EnrollmentDAO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnrollmentDAOTest {

    @Test
    void testComputeGradeBoundaries() {
        assertEquals("A+", EnrollmentDAO.computeGrade(95.0));
        assertEquals("A", EnrollmentDAO.computeGrade(85.0));
        assertEquals("B+", EnrollmentDAO.computeGrade(76.0));
        assertEquals("B", EnrollmentDAO.computeGrade(70.0));
        assertEquals("C+", EnrollmentDAO.computeGrade(62.0));
        assertEquals("C", EnrollmentDAO.computeGrade(50.0));
        assertEquals("D", EnrollmentDAO.computeGrade(40.0));
        assertEquals("F", EnrollmentDAO.computeGrade(32.5));
    }
}
