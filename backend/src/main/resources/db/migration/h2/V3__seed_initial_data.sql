-- ============================================
-- V3: Seed Initial Data for Development (H2 Compatible)
-- ============================================

-- ============================================
-- Insert Super Admin
-- Password: admin123 (bcrypt encoded)
-- ============================================
INSERT INTO users (id, email, password_hash, name, role, avatar, department, active, created_at)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    'superadmin@company.com',
    '$2a$10$EqKcp1WFKzJKrOUNBaSiheU6.2f1T1rdxLVk/MqGjWQzLsR6lOkIe',
    'Super Admin',
    'SUPER_ADMIN',
    'SA',
    'IT',
    TRUE,
    CURRENT_TIMESTAMP
);

-- ============================================
-- Insert Admin
-- Password: admin123
-- ============================================
INSERT INTO users (id, email, password_hash, name, role, avatar, department, active, created_at)
VALUES (
    '00000000-0000-0000-0000-000000000002',
    'admin@company.com',
    '$2a$10$EqKcp1WFKzJKrOUNBaSiheU6.2f1T1rdxLVk/MqGjWQzLsR6lOkIe',
    'Alex Johnson',
    'ADMIN',
    'A',
    'HR',
    TRUE,
    CURRENT_TIMESTAMP
);

-- ============================================
-- Insert Mentors
-- Password: admin123 (all passwords are same for simplicity)
-- ============================================
INSERT INTO users (id, email, password_hash, name, role, avatar, department, active, created_at)
VALUES 
(
    '00000000-0000-0000-0000-000000000003',
    'sarah@company.com',
    '$2a$10$EqKcp1WFKzJKrOUNBaSiheU6.2f1T1rdxLVk/MqGjWQzLsR6lOkIe',
    'Sarah Smith',
    'MENTOR',
    'S',
    'Engineering',
    TRUE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0000-000000000004',
    'mike@company.com',
    '$2a$10$EqKcp1WFKzJKrOUNBaSiheU6.2f1T1rdxLVk/MqGjWQzLsR6lOkIe',
    'Mike Chen',
    'MENTOR',
    'M',
    'Product',
    TRUE,
    CURRENT_TIMESTAMP
);

-- Insert Mentor Profiles
INSERT INTO mentor_profiles (id, user_id, specialization, years_of_experience, bio, created_at)
VALUES 
(
    '00000000-0000-0000-0001-000000000003',
    '00000000-0000-0000-0000-000000000003',
    'Full Stack Development',
    8,
    'Experienced full-stack developer specializing in React and Node.js',
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0001-000000000004',
    '00000000-0000-0000-0000-000000000004',
    'Product Management',
    10,
    'Senior product manager with focus on user-centric product development',
    CURRENT_TIMESTAMP
);

-- ============================================
-- Insert Mentees
-- Password: admin123 (all passwords are same for simplicity)
-- ============================================
INSERT INTO users (id, email, password_hash, name, role, avatar, department, active, created_at)
VALUES 
(
    '00000000-0000-0000-0000-000000000005',
    'emma@company.com',
    '$2a$10$EqKcp1WFKzJKrOUNBaSiheU6.2f1T1rdxLVk/MqGjWQzLsR6lOkIe',
    'Emma Wilson',
    'MENTEE',
    'E',
    'Engineering',
    TRUE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0000-000000000006',
    'james@company.com',
    '$2a$10$EqKcp1WFKzJKrOUNBaSiheU6.2f1T1rdxLVk/MqGjWQzLsR6lOkIe',
    'James Brown',
    'MENTEE',
    'J',
    'Engineering',
    TRUE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0000-000000000007',
    'lisa@company.com',
    '$2a$10$EqKcp1WFKzJKrOUNBaSiheU6.2f1T1rdxLVk/MqGjWQzLsR6lOkIe',
    'Lisa Davis',
    'MENTEE',
    'L',
    'Product',
    TRUE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0000-000000000008',
    'robert@company.com',
    '$2a$10$EqKcp1WFKzJKrOUNBaSiheU6.2f1T1rdxLVk/MqGjWQzLsR6lOkIe',
    'Robert Taylor',
    'MENTEE',
    'R',
    'Engineering',
    TRUE,
    CURRENT_TIMESTAMP
);

-- ============================================
-- Insert Mentorship Programs
-- ============================================
INSERT INTO mentorship_programs (id, name, program_year, description, start_date, end_date, is_active, created_at)
VALUES 
(
    '00000000-0000-0000-0002-000000000001',
    'Summer Mentorship 2026 - Batch 1',
    2026,
    'First batch of summer mentorship program for 2026',
    '2026-01-15',
    '2026-04-15',
    TRUE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0002-000000000002',
    'Summer Mentorship 2026 - Batch 2',
    2026,
    'Second batch of summer mentorship program for 2026',
    '2026-05-01',
    '2026-08-01',
    TRUE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0002-000000000003',
    'Winter Mentorship 2025',
    2025,
    'Winter mentorship program for 2025',
    '2025-09-01',
    '2025-12-01',
    FALSE,
    CURRENT_TIMESTAMP
);

-- ============================================
-- Insert Mentee Profiles with Program IDs
-- ============================================
INSERT INTO mentee_profiles (id, user_id, join_date, status, target_role, hireable, program_id, hireability_score, conversion_ready, created_at)
VALUES 
(
    '00000000-0000-0000-0003-000000000005',
    '00000000-0000-0000-0000-000000000005',
    '2026-01-15',
    'ACTIVE',
    'Software Engineer',
    TRUE,
    '00000000-0000-0000-0002-000000000001',
    92,
    TRUE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0003-000000000006',
    '00000000-0000-0000-0000-000000000006',
    '2026-01-20',
    'ACTIVE',
    'Backend Developer',
    FALSE,
    '00000000-0000-0000-0002-000000000001',
    78,
    FALSE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0003-000000000007',
    '00000000-0000-0000-0000-000000000007',
    '2026-01-22',
    'ACTIVE',
    'Product Manager',
    FALSE,
    '00000000-0000-0000-0002-000000000001',
    85,
    FALSE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0003-000000000008',
    '00000000-0000-0000-0000-000000000008',
    '2026-02-01',
    'ACTIVE',
    'Full Stack Developer',
    FALSE,
    '00000000-0000-0000-0002-000000000002',
    70,
    FALSE,
    CURRENT_TIMESTAMP
);

-- ============================================
-- Insert Mentor-Mentee Mappings
-- ============================================
INSERT INTO mentor_mentee_mappings (id, program_id, mentor_id, mentee_id, assigned_by, assigned_at, is_active, created_at)
VALUES 
(
    '00000000-0000-0000-0004-000000000001',
    '00000000-0000-0000-0002-000000000001',
    '00000000-0000-0000-0000-000000000003',
    '00000000-0000-0000-0000-000000000005',
    '00000000-0000-0000-0000-000000000002',
    CURRENT_TIMESTAMP,
    TRUE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0004-000000000002',
    '00000000-0000-0000-0002-000000000001',
    '00000000-0000-0000-0000-000000000003',
    '00000000-0000-0000-0000-000000000006',
    '00000000-0000-0000-0000-000000000002',
    CURRENT_TIMESTAMP,
    TRUE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0004-000000000003',
    '00000000-0000-0000-0002-000000000001',
    '00000000-0000-0000-0000-000000000004',
    '00000000-0000-0000-0000-000000000007',
    '00000000-0000-0000-0000-000000000002',
    CURRENT_TIMESTAMP,
    TRUE,
    CURRENT_TIMESTAMP
),
(
    '00000000-0000-0000-0004-000000000004',
    '00000000-0000-0000-0002-000000000002',
    '00000000-0000-0000-0000-000000000004',
    '00000000-0000-0000-0000-000000000008',
    '00000000-0000-0000-0000-000000000002',
    CURRENT_TIMESTAMP,
    TRUE,
    CURRENT_TIMESTAMP
);
