-- ============================================================
-- Seed Data for Student Management System
-- ============================================================
USE student_management_db;

INSERT INTO departments (dept_code, dept_name, hod_name) VALUES
('CSE', 'Computer Science & Engineering', 'Dr. Arvind Mehta'),
('ECE', 'Electronics & Communication', 'Dr. Priya Nair'),
('IT',  'Information Technology', 'Dr. Rajesh Kulkarni'),
('ME',  'Mechanical Engineering', 'Dr. Suresh Verma');

INSERT INTO students (roll_number, first_name, last_name, email, phone, date_of_birth, dept_id, enrollment_year, status) VALUES
('CSE2023001', 'Aarav',   'Sharma',  'aarav.sharma@univ.edu',   '9876543210', '2004-05-14', 1, 2023, 'ACTIVE'),
('CSE2023002', 'Diya',    'Patel',   'diya.patel@univ.edu',     '9876543211', '2004-08-22', 1, 2023, 'ACTIVE'),
('CSE2023003', 'Rohan',   'Gupta',   'rohan.gupta@univ.edu',    '9876543212', '2004-01-10', 1, 2023, 'ACTIVE'),
('IT2023001',  'Sneha',   'Reddy',   'sneha.reddy@univ.edu',    '9876543213', '2004-11-03', 3, 2023, 'ACTIVE'),
('IT2023002',  'Vikram',  'Joshi',   'vikram.joshi@univ.edu',   '9876543214', '2003-12-19', 3, 2023, 'ACTIVE'),
('ECE2023001', 'Ananya',  'Iyer',    'ananya.iyer@univ.edu',    '9876543215', '2004-03-27', 2, 2023, 'ACTIVE'),
('ECE2023002', 'Karthik', 'Menon',   'karthik.menon@univ.edu',  '9876543216', '2004-07-08', 2, 2023, 'ACTIVE'),
('ME2022001',  'Siddharth','Rao',    'siddharth.rao@univ.edu',  '9876543217', '2003-09-15', 4, 2022, 'GRADUATED');

INSERT INTO courses (course_code, course_name, credits, dept_id, semester) VALUES
('CS301', 'Database Management Systems', 4, 1, 5),
('CS302', 'Object Oriented Programming in Java', 4, 1, 5),
('CS303', 'Data Structures & Algorithms', 4, 1, 3),
('IT301', 'Web Technologies & APIs', 3, 3, 5),
('IT302', 'Cloud Computing Fundamentals', 3, 3, 6),
('EC301', 'Digital Signal Processing', 4, 2, 5),
('ME401', 'Thermodynamics & Heat Transfer', 4, 4, 7);

INSERT INTO enrollments (student_id, course_id, academic_year, marks, grade) VALUES
(1, 1, '2025-2026', 92.50, 'A+'),
(1, 2, '2025-2026', 88.00, 'A'),
(1, 3, '2025-2026', 95.00, 'A+'),
(2, 1, '2025-2026', 85.00, 'A'),
(2, 2, '2025-2026', 91.00, 'A+'),
(3, 1, '2025-2026', 74.50, 'B'),
(3, 3, '2025-2026', 79.00, 'B+'),
(4, 4, '2025-2026', 89.00, 'A'),
(4, 5, '2025-2026', 93.00, 'A+'),
(5, 4, '2025-2026', 68.00, 'C+'),
(6, 6, '2025-2026', 86.50, 'A'),
(7, 6, '2025-2026', 77.00, 'B+'),
(8, 7, '2024-2025', 84.00, 'A');
