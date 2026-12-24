INSERT INTO ADMIN (full_name, email, password_hash) VALUES
 ('System Admin',     'admin@uconnect.edu.my',   'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f'),
 ('Zulkifli Hamid',   'zulkifli@uconnect.edu.my','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f'),
 ('Rosnah Ismail',    'rosnah@uconnect.edu.my',  'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f'),
 ('Kamarul Azmi',     'kamarul@uconnect.edu.my', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f'),
 ('Salmah Yusof',     'salmah@uconnect.edu.my',  'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f'),
 ('Tan Boon Kiat',    'boonkiat@uconnect.edu.my','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f'),
 ('Nadia Rahim',      'nadia@uconnect.edu.my',   'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f'),
 ('Hasan Basri',      'hasan@uconnect.edu.my',   'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f');

INSERT INTO CLUB (club_name, description, category) VALUES
 ('Computer Science Society', 'Coding, hackathons and tech talks',        'Academic'),
 ('Entrepreneurship Club',    'Startup workshops and business talks',     'Business'),
 ('Photography Club',         'Photo walks and editing workshops',        'Arts'),
 ('Debate Society',           'Public speaking and debate training',      'Academic'),
 ('Volunteer Club',           'Community service and charity programs',   'Community'),
 ('Chess Club',               'Chess training and tournaments',           'Sports'),
 ('Music Club',               'Live performances and open mic nights',    'Arts'),
 ('Robotics Club',            'Building and programming robots',          'Technology');

INSERT INTO VENUE (venue_name, capacity, location_desc) VALUES
 ('Dewan Agung Tuanku Canselor (DATC)', 2000, 'UiTM Shah Alam'),
 ('Dewan Seri Budiman',                  300, 'UiTM Shah Alam'),
 ('Dewan Delta FSG',                     200, 'Faculty of Applied Sciences, UiTM Shah Alam'),
 ('Bilik Seminar Epsilon FSG',            40, 'Faculty of Applied Sciences, UiTM Shah Alam'),
 ('Dewan Al-Ghazali',                    300, 'Faculty of Computer Science, CS1'),
 ('Dewan Kuliah 2',                      120, 'Faculty of Computer Science, CS2'),
 ('Computer Lab 15',                      30, 'Faculty of Computer Science, CS2'),
 ('Stadium UiTM',                      10000, 'UiTM Shah Alam');

INSERT INTO COMMITTEE (club_id, full_name, email, password_hash, position_title) VALUES
 (1, 'Aiman Hakim',     'aiman@uconnect.edu.my',  'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'President'),
 (2, 'Nurul Huda',      'huda@uconnect.edu.my',   'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Secretary'),
 (3, 'Daniel Lee',      'daniel@uconnect.edu.my', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Treasurer'),
 (4, 'Sarah Wong',      'sarah@uconnect.edu.my',  'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'President'),
 (5, 'Hafiz Rahman',    'hafiz@uconnect.edu.my',  'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Vice President'),
 (6, 'Lim Jun Hao',     'junhao@uconnect.edu.my', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'President'),
 (7, 'Aina Sofea',      'aina@uconnect.edu.my',   'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Secretary'),
 (8, 'Irfan Zulkifli',  'irfan@uconnect.edu.my',  'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'President');

INSERT INTO STUDENT (student_id, student_no, full_name, email, password_hash, program, phone) VALUES
 (1, '2024000001', 'Nur Aisyah',      'aisyah@student.edu.my', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'CS110', '0111111111'),
 (2, '2024000002', 'Muhammad Haziq',  'haziq@student.edu.my',  'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'CS110', '0122222222'),
 (3, '2024000003', 'Siti Balqis',     'balqis@student.edu.my', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'CS230', '0133333333'),
 (4, '2024000004', 'Daniel Tan',      'dtan@student.edu.my',   'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'CS230', '0144444444'),
 (5, '2024000005', 'Priya Nair',      'priya@student.edu.my',  'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'BM119', '0155555555'),
 (6, '2024000006', 'Ahmad Danish',    'danish@student.edu.my', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'BM119', '0166666666'),
 (7, '2024000007', 'Farah Nabila',    'farah@student.edu.my',  'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'EE220', '0177777777'),
 (8, '2024000008', 'Wei Jie Lim',     'weijie@student.edu.my', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'EE220', '0188888888');

INSERT INTO EVENT (club_id, venue_id, created_by, title, description, event_start, event_end, capacity, seats_available, status, waitlist_enabled) VALUES
 (1, 6, 1, 'Intro to Web Development',      'Beginner workshop on HTML, CSS and JSP',   TIMESTAMP('2026-11-14 09:00:00'), TIMESTAMP('2026-11-14 12:00:00'), 100,  98, 'COMPLETED', TRUE),
 (2, 1, 2, 'Startup Pitch Night',           'Students pitch their business ideas',      TIMESTAMP('2026-12-05 19:00:00'), TIMESTAMP('2026-12-05 22:00:00'), 200, 198, 'COMPLETED', TRUE),
 (3, 3, 3, 'Mobile Photography Workshop',   'Small hands-on class with limited seats',  TIMESTAMP('2027-01-20 14:00:00'), TIMESTAMP('2027-01-20 16:00:00'),   2,   0, 'FULL',      TRUE),
 (1, 7, 1, 'Java Hackathon 2027',           '24-hour coding challenge',                 TIMESTAMP('2027-02-10 09:00:00'), TIMESTAMP('2027-02-11 09:00:00'),  30,  30, 'OPEN',      TRUE),
 (2, 1, 2, 'Digital Marketing Talk',        'Guest speaker from the industry',          TIMESTAMP('2027-02-25 10:00:00'), TIMESTAMP('2027-02-25 12:00:00'), 200, 200, 'OPEN',      TRUE),
 (4, 3, 4, 'Debate Mentoring Session',      'One-to-one coaching with a senior debater',TIMESTAMP('2026-12-12 14:00:00'), TIMESTAMP('2026-12-12 17:00:00'),   2,   0, 'COMPLETED', TRUE),
 (7, 1, 7, 'Open Mic Night',                'Perform live in front of your friends',    TIMESTAMP('2027-03-08 19:00:00'), TIMESTAMP('2027-03-08 22:00:00'), 150, 150, 'OPEN',      FALSE),
 (8, 3, 8, 'Robotics Bootcamp',             'Hands-on robot building (cancelled)',      TIMESTAMP('2027-03-15 09:00:00'), TIMESTAMP('2027-03-15 17:00:00'),  30,  30, 'CANCELLED', FALSE);

INSERT INTO WAITLIST (event_id, student_id, queue_position, waitlist_status, promoted_at) VALUES
 (3, 6, 1, 'WAITING',   NULL),
 (3, 7, 2, 'WAITING',   NULL),
 (3, 8, 3, 'WAITING',   NULL),
 (6, 6, 1, 'PROMOTED',  TIMESTAMP('2026-12-10 10:00:00')),
 (6, 7, 2, 'CANCELLED', NULL),
 (6, 8, 3, 'CANCELLED', NULL),
 (3, 1, 4, 'WAITING',   NULL),
 (3, 2, 5, 'WAITING',   NULL);

INSERT INTO REGISTRATION (event_id, student_id, waitlist_id, booking_status, ticket_code) VALUES
 (1, 1, NULL, 'CONFIRMED', 'UC-1001'),
 (1, 2, NULL, 'CONFIRMED', 'UC-1002'),
 (2, 1, NULL, 'CONFIRMED', 'UC-1003'),
 (2, 3, NULL, 'CONFIRMED', 'UC-1004'),
 (3, 4, NULL, 'CONFIRMED', 'UC-1005'),
 (3, 5, NULL, 'CONFIRMED', 'UC-1006'),
 (6, 2, NULL, 'CONFIRMED', 'UC-1007'),
 (6, 6, 4,    'CONFIRMED', 'UC-1008');

INSERT INTO ATTENDANCE (registration_id, attendance_status, marked_at, marked_by) VALUES
 (1, 'ATTENDED', TIMESTAMP('2026-11-14 09:30:00'), 1),
 (2, 'NO_SHOW',  TIMESTAMP('2026-11-14 12:00:00'), 1),
 (3, 'ATTENDED', TIMESTAMP('2026-12-05 19:15:00'), 2),
 (4, 'ATTENDED', TIMESTAMP('2026-12-05 19:20:00'), 2),
 (5, 'PENDING',  NULL, NULL),
 (6, 'PENDING',  NULL, NULL),
 (7, 'ATTENDED', TIMESTAMP('2026-12-12 14:10:00'), 4),
 (8, 'NO_SHOW',  TIMESTAMP('2026-12-12 17:00:00'), 4);