-- ============================================
-- V4: Fix enum values and password hashes
-- ============================================

-- Fix MenteeStatus enum values (in case any old values exist)
UPDATE mentee_profiles SET status = 'ACTIVE' WHERE status = 'Active';
UPDATE mentee_profiles SET status = 'ON_LEAVE' WHERE status = 'On Leave';
UPDATE mentee_profiles SET status = 'COMPLETED' WHERE status = 'Completed';
UPDATE mentee_profiles SET status = 'GRADUATED' WHERE status = 'Graduated';
UPDATE mentee_profiles SET status = 'HIRED' WHERE status = 'Hired';

-- Fix UserRole enum values (in case any old values exist)
UPDATE users SET role = 'SUPER_ADMIN' WHERE role = 'superadmin';
UPDATE users SET role = 'ADMIN' WHERE role = 'admin';
UPDATE users SET role = 'MENTOR' WHERE role = 'mentor';
UPDATE users SET role = 'MENTEE' WHERE role = 'mentee';

-- Update all passwords to 'admin123' (BCrypt encoded)
-- This hash was generated using BCrypt with cost factor 10
UPDATE users SET password_hash = '$2a$10$rDkPvvAFV8GjhGJfnqpVVOeFS6/B0cZ5e/6hIAtI0q6g6qj6CX7fK';
