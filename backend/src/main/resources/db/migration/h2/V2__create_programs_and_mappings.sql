-- ============================================
-- V2: Create Programs and Mappings Tables (H2 Compatible)
-- ============================================

-- Mentorship programs table
CREATE TABLE mentorship_programs (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    program_year INT NOT NULL,
    description VARCHAR(1000),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX idx_programs_year ON mentorship_programs(program_year);
CREATE INDEX idx_programs_is_active ON mentorship_programs(is_active);
CREATE INDEX idx_programs_start_date ON mentorship_programs(start_date);

-- Mentor-mentee mappings table
CREATE TABLE mentor_mentee_mappings (
    id UUID PRIMARY KEY,
    program_id UUID NOT NULL,
    mentor_id UUID NOT NULL,
    mentee_id UUID NOT NULL,
    assigned_by UUID,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    
    CONSTRAINT fk_mapping_program FOREIGN KEY (program_id) REFERENCES mentorship_programs(id) ON DELETE CASCADE,
    CONSTRAINT fk_mapping_mentor FOREIGN KEY (mentor_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_mapping_mentee FOREIGN KEY (mentee_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_mapping_assigned_by FOREIGN KEY (assigned_by) REFERENCES users(id) ON DELETE SET NULL,
    
    CONSTRAINT uk_program_mentee UNIQUE (program_id, mentee_id)
);

CREATE INDEX idx_mapping_program ON mentor_mentee_mappings(program_id);
CREATE INDEX idx_mapping_mentor ON mentor_mentee_mappings(mentor_id);
CREATE INDEX idx_mapping_mentee ON mentor_mentee_mappings(mentee_id);

-- Add foreign key from mentee_profiles to mentorship_programs
ALTER TABLE mentee_profiles 
ADD CONSTRAINT fk_mentee_profiles_program FOREIGN KEY (program_id) REFERENCES mentorship_programs(id) ON DELETE SET NULL;
