-- ============================================
-- V2: Create Programs and Mappings Tables (MySQL)
-- ============================================

-- Mentorship programs table
CREATE TABLE mentorship_programs (
    id CHAR(36) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    program_year INT NOT NULL,
    description VARCHAR(1000),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_programs_year (program_year),
    INDEX idx_programs_is_active (is_active),
    INDEX idx_programs_start_date (start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Mentor-mentee mappings table
CREATE TABLE mentor_mentee_mappings (
    id CHAR(36) PRIMARY KEY,
    program_id CHAR(36) NOT NULL,
    mentor_id CHAR(36) NOT NULL,
    mentee_id CHAR(36) NOT NULL,
    assigned_by CHAR(36),
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_mapping_program FOREIGN KEY (program_id) REFERENCES mentorship_programs(id) ON DELETE CASCADE,
    CONSTRAINT fk_mapping_mentor FOREIGN KEY (mentor_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_mapping_mentee FOREIGN KEY (mentee_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_mapping_assigned_by FOREIGN KEY (assigned_by) REFERENCES users(id) ON DELETE SET NULL,
    
    CONSTRAINT uk_program_mentee UNIQUE (program_id, mentee_id),
    
    INDEX idx_mapping_program (program_id),
    INDEX idx_mapping_mentor (mentor_id),
    INDEX idx_mapping_mentee (mentee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add foreign key from mentee_profiles to mentorship_programs
ALTER TABLE mentee_profiles 
ADD CONSTRAINT fk_mentee_profiles_program FOREIGN KEY (program_id) REFERENCES mentorship_programs(id) ON DELETE SET NULL;
