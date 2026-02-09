-- ============================================
-- V1: Create Users Tables (H2 Compatible)
-- ============================================

-- Users table
CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    avatar VARCHAR(500),
    department VARCHAR(100),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_active ON users(active);

-- Mentor profiles table
CREATE TABLE mentor_profiles (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    specialization VARCHAR(200),
    years_of_experience INT,
    bio VARCHAR(1000),
    rating DECIMAL(3, 2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    
    CONSTRAINT fk_mentor_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Mentee profiles table
CREATE TABLE mentee_profiles (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    join_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    target_role VARCHAR(100),
    hireable BOOLEAN NOT NULL DEFAULT FALSE,
    program_id UUID,
    hireability_score INT,
    conversion_ready BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    
    CONSTRAINT fk_mentee_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_mentee_profiles_status ON mentee_profiles(status);
CREATE INDEX idx_mentee_profiles_program_id ON mentee_profiles(program_id);
