-- =========================================
-- Phase 2: Tasks, Milestones, Learning Journeys, Feedback, Assessments
-- MySQL version
-- =========================================

-- Tasks table
CREATE TABLE IF NOT EXISTS tasks (
    id BINARY(16) PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(2000),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    due_date DATE,
    progress INT DEFAULT 0,
    assigned_to BINARY(16) NOT NULL,
    created_by BINARY(16) NOT NULL,
    category VARCHAR(100),
    estimated_hours INT,
    learning_journey_id BINARY(16),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_tasks_assigned_to (assigned_to),
    INDEX idx_tasks_created_by (created_by),
    INDEX idx_tasks_status (status),
    INDEX idx_tasks_due_date (due_date),
    
    CONSTRAINT fk_tasks_assigned_to FOREIGN KEY (assigned_to) REFERENCES users(id),
    CONSTRAINT fk_tasks_created_by FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Milestones table
CREATE TABLE IF NOT EXISTS milestones (
    id BINARY(16) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    target_date DATE,
    achieved_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    description VARCHAR(1000),
    week_number INT,
    is_keystone_event BOOLEAN DEFAULT FALSE,
    program_id BINARY(16),
    learning_journey_id BINARY(16),
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_milestones_program_id (program_id),
    INDEX idx_milestones_learning_journey_id (learning_journey_id),
    INDEX idx_milestones_status (status),
    INDEX idx_milestones_date (target_date),
    
    CONSTRAINT fk_milestones_program FOREIGN KEY (program_id) REFERENCES mentorship_programs(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Learning Journeys table
CREATE TABLE IF NOT EXISTS learning_journeys (
    id BINARY(16) PRIMARY KEY,
    mentee_id BINARY(16) NOT NULL,
    program_id BINARY(16) NOT NULL,
    mapping_id BINARY(16),
    start_date DATE NOT NULL,
    day_30_target_date DATE,
    day_60_target_date DATE,
    day_90_target_date DATE,
    day_30_progress INT DEFAULT 0,
    day_60_progress INT DEFAULT 0,
    day_90_progress INT DEFAULT 0,
    overall_progress INT DEFAULT 0,
    current_phase INT DEFAULT 1,
    is_completed BOOLEAN DEFAULT FALSE,
    completed_date DATE,
    notes VARCHAR(2000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_learning_journeys_mentee (mentee_id),
    INDEX idx_learning_journeys_program (program_id),
    INDEX idx_learning_journeys_mapping (mapping_id),
    
    CONSTRAINT fk_learning_journeys_mentee FOREIGN KEY (mentee_id) REFERENCES users(id),
    CONSTRAINT fk_learning_journeys_program FOREIGN KEY (program_id) REFERENCES mentorship_programs(id),
    CONSTRAINT fk_learning_journeys_mapping FOREIGN KEY (mapping_id) REFERENCES mentor_mentee_mappings(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Feedback table
CREATE TABLE IF NOT EXISTS feedback (
    id BINARY(16) PRIMARY KEY,
    from_user_id BINARY(16) NOT NULL,
    to_user_id BINARY(16) NOT NULL,
    feedback_type VARCHAR(50) NOT NULL,
    rating INT NOT NULL,
    comments VARCHAR(3000),
    is_anonymous BOOLEAN DEFAULT FALSE,
    week_number INT,
    period_label VARCHAR(100),
    communication_rating INT,
    technical_skills_rating INT,
    availability_rating INT,
    overall_satisfaction_rating INT,
    strengths VARCHAR(1000),
    areas_for_improvement VARCHAR(1000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_feedback_from_user (from_user_id),
    INDEX idx_feedback_to_user (to_user_id),
    INDEX idx_feedback_type (feedback_type),
    INDEX idx_feedback_rating (rating),
    
    CONSTRAINT fk_feedback_from_user FOREIGN KEY (from_user_id) REFERENCES users(id),
    CONSTRAINT fk_feedback_to_user FOREIGN KEY (to_user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Assessments table
CREATE TABLE IF NOT EXISTS assessments (
    id BINARY(16) PRIMARY KEY,
    mentee_id BINARY(16) NOT NULL,
    evaluator_id BINARY(16) NOT NULL,
    learning_journey_id BINARY(16),
    assessment_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    scheduled_date DATE,
    completed_date DATE,
    overall_score INT,
    overall_rating VARCHAR(50),
    technical_competency INT,
    communication_skills INT,
    problem_solving INT,
    initiative INT,
    teamwork INT,
    adaptability INT,
    accomplishments VARCHAR(2000),
    goals_met VARCHAR(2000),
    areas_of_strength VARCHAR(2000),
    areas_for_development VARCHAR(2000),
    goals_for_next_period VARCHAR(2000),
    evaluator_comments VARCHAR(3000),
    mentee_comments VARCHAR(2000),
    mentee_acknowledged BOOLEAN DEFAULT FALSE,
    acknowledged_date DATE,
    recommendation VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_assessments_mentee (mentee_id),
    INDEX idx_assessments_evaluator (evaluator_id),
    INDEX idx_assessments_type (assessment_type),
    INDEX idx_assessments_status (status),
    
    CONSTRAINT fk_assessments_mentee FOREIGN KEY (mentee_id) REFERENCES users(id),
    CONSTRAINT fk_assessments_evaluator FOREIGN KEY (evaluator_id) REFERENCES users(id),
    CONSTRAINT fk_assessments_journey FOREIGN KEY (learning_journey_id) REFERENCES learning_journeys(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add foreign key for tasks -> learning_journeys (after learning_journeys table is created)
ALTER TABLE tasks ADD CONSTRAINT fk_tasks_learning_journey FOREIGN KEY (learning_journey_id) REFERENCES learning_journeys(id);

-- Add foreign key for milestones -> learning_journeys
ALTER TABLE milestones ADD CONSTRAINT fk_milestones_learning_journey FOREIGN KEY (learning_journey_id) REFERENCES learning_journeys(id);
