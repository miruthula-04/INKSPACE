-- V2: Seed Default Settings, Categories, Sample Books, and Members

-- 1. Default Application Settings
INSERT INTO app_settings (setting_key, setting_value, description) VALUES
('library_name', 'Oakridge Academic Library', 'Name of the university library institution'),
('loan_duration_days', '14', 'Standard lending period duration in calendar days'),
('max_loans_per_member', '5', 'Maximum simultaneous active borrowed books allowed per member'),
('fine_per_day', '1.50', 'Overdue fine assessed per day after grace period in dollars'),
('grace_period_days', '2', 'Grace period days before overdue fine calculation begins'),
('contact_email', 'library@oakridge.edu', 'Institution contact email address'),
('contact_phone', '+1 (555) 382-9900', 'Library front-desk help telephone')
ON DUPLICATE KEY UPDATE setting_value=VALUES(setting_value);

-- 2. Seed Categories
INSERT INTO categories (id, name, description) VALUES
(1, 'Computer Science', 'Algorithms, systems, operating environments, and programming'),
(2, 'Software Engineering', 'System architecture, design patterns, testing, and lifecycle'),
(3, 'Artificial Intelligence', 'Machine learning, deep networks, heuristics, and robotics'),
(4, 'Mathematics & Statistics', 'Discrete mathematics, linear algebra, and probability theory'),
(5, 'Literature & Humanities', 'Classic literature, academic history, and philosophy')
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- 3. Seed Books
INSERT INTO books (id, isbn, title, author, publisher, category_id, publication_year, shelf_location, total_copies, available_copies) VALUES
(1, '9780132350884', 'Clean Code: A Handbook of Agile Software Craftsmanship', 'Robert C. Martin', 'Prentice Hall', 2, 2008, 'CS-A-101', 6, 5),
(2, '9780201633610', 'Design Patterns: Elements of Reusable Object-Oriented Software', 'Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides', 'Addison-Wesley', 2, 1994, 'CS-A-102', 4, 3),
(3, '9780262033848', 'Introduction to Algorithms (4th Edition)', 'Thomas H. Cormen, Charles E. Leiserson, Ronald L. Rivest, Clifford Stein', 'MIT Press', 1, 2022, 'CS-B-201', 5, 4),
(4, '9780134685991', 'Effective Java (3rd Edition)', 'Joshua Bloch', 'Addison-Wesley', 1, 2018, 'CS-A-103', 8, 7),
(5, '9780262035613', 'Deep Learning', 'Ian Goodfellow, Yoshua Bengio, Aaron Courville', 'MIT Press', 3, 2016, 'AI-C-301', 4, 3),
(6, '9780596007126', 'Head First Design Patterns', 'Eric Freeman, Elisabeth Robson', 'O Reilly Media', 2, 2020, 'CS-A-104', 5, 5),
(7, '9781491950357', 'Designing Data-Intensive Applications', 'Martin Kleppmann', 'O Reilly Media', 2, 2017, 'CS-B-205', 6, 5),
(8, '9780131103627', 'The C Programming Language (2nd Edition)', 'Brian W. Kernighan, Dennis M. Ritchie', 'Prentice Hall', 1, 1988, 'CS-C-109', 3, 3),
(9, '9780199535569', 'Nicomachean Ethics', 'Aristotle', 'Oxford World Classics', 5, 2009, 'HUM-E-401', 4, 4),
(10, '9780321573513', 'Algorithms (4th Edition)', 'Robert Sedgewick, Kevin Wayne', 'Addison-Wesley', 1, 2011, 'CS-B-202', 5, 4)
ON DUPLICATE KEY UPDATE title=VALUES(title);

-- 4. Seed Members
INSERT INTO members (id, member_code, full_name, email, phone, department, identifier_number, membership_status) VALUES
(1, 'MEM-1001', 'Alexander Vance', 'avance@oakridge.edu', '555-0142', 'Computer Science', 'STU-2024-0891', 'ACTIVE'),
(2, 'MEM-1002', 'Elena Rostova', 'erostova@oakridge.edu', '555-0178', 'Electrical Engineering', 'STU-2024-0412', 'ACTIVE'),
(3, 'MEM-1003', 'Marcus Thorne', 'mthorne@oakridge.edu', '555-0239', 'Mathematics', 'STU-2023-1194', 'ACTIVE'),
(4, 'MEM-1004', 'Dr. Sarah Sterling', 'ssterling@oakridge.edu', '555-0811', 'Computer Science Faculty', 'FAC-2018-0045', 'ACTIVE'),
(5, 'MEM-1005', 'Liam Gallagher', 'lgallagher@oakridge.edu', '555-0390', 'Civil Engineering', 'STU-2022-0678', 'INACTIVE')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name);

-- 5. Seed Loans (Active and Historical)
INSERT INTO loans (id, book_id, member_id, issued_by_user_id, returned_by_user_id, issue_date, due_date, return_date, fine_amount, fine_paid, fine_waived, loan_status) VALUES
(1, 1, 1, 1, NULL, CURRENT_DATE - INTERVAL 7 DAY, CURRENT_DATE + INTERVAL 7 DAY, NULL, 0.00, FALSE, FALSE, 'ISSUED'),
(2, 2, 2, 1, NULL, CURRENT_DATE - INTERVAL 20 DAY, CURRENT_DATE - INTERVAL 6 DAY, NULL, 6.00, FALSE, FALSE, 'OVERDUE'),
(3, 3, 3, 1, NULL, CURRENT_DATE - INTERVAL 3 DAY, CURRENT_DATE + INTERVAL 11 DAY, NULL, 0.00, FALSE, FALSE, 'ISSUED'),
(4, 4, 1, 1, 1, CURRENT_DATE - INTERVAL 30 DAY, CURRENT_DATE - INTERVAL 16 DAY, CURRENT_DATE - INTERVAL 15 DAY, 0.00, TRUE, FALSE, 'RETURNED'),
(5, 5, 4, 1, NULL, CURRENT_DATE - INTERVAL 25 DAY, CURRENT_DATE - INTERVAL 11 DAY, NULL, 13.50, FALSE, FALSE, 'OVERDUE'),
(6, 7, 2, 1, NULL, CURRENT_DATE - INTERVAL 5 DAY, CURRENT_DATE + INTERVAL 9 DAY, NULL, 0.00, FALSE, FALSE, 'ISSUED'),
(7, 10, 3, 1, NULL, CURRENT_DATE - INTERVAL 10 DAY, CURRENT_DATE + INTERVAL 4 DAY, NULL, 0.00, FALSE, FALSE, 'ISSUED')
ON DUPLICATE KEY UPDATE loan_status=VALUES(loan_status);
