-- =========================================
-- Phase 2: Tasks, Milestones, Learning Journeys, Feedback, Assessments
-- =========================================

-- Tasks table
CREATE TABLE IF NOT EXISTS tasks (
    id UUID PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(2000),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    due_date DATE,
    progress INT DEFAULT 0,
    assigned_to UUID NOT NULL,
    created_by UUID NOT NULL,
    category VARCHAR(100),
    estimated_hours INT,
    learning_journey_id UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_tasks_assigned_to FOREIGN KEY (assigned_to) REFERENCES users(id),
    CONSTRAINT fk_tasks_created_by FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_tasks_assigned_to ON tasks(assigned_to);
CREATE INDEX IF NOT EXISTS idx_tasks_created_by ON tasks(created_by);
CREATE INDEX IF NOT EXISTS idx_tasks_status ON tasks(status);
CREATE INDEX IF NOT EXISTS idx_tasks_due_date ON tasks(due_date);

-- Milestones table
CREATE TABLE IF NOT EXISTS milestones (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    target_date DATE,
    achieved_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    description VARCHAR(1000),
    week_number INT,
    is_keystone_event BOOLEAN DEFAULT FALSE,
    program_id UUID,
    learning_journey_id UUID,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_milestones_program FOREIGN KEY (program_id) REFERENCES mentorship_programs(id)
);

CREATE INDEX IF NOT EXISTS idx_milestones_program_id ON milestones(program_id);
CREATE INDEX IF NOT EXISTS idx_milestones_learning_journey_id ON milestones(learning_journey_id);
CREATE INDEX IF NOT EXISTS idx_milestones_status ON milestones(status);
CREATE INDEX IF NOT EXISTS idx_milestones_date ON milestones(target_date);

-- Learning Journeys table
CREATE TABLE IF NOT EXISTS learning_journeys (
    id UUID PRIMARY KEY,
    mentee_id UUID NOT NULL,
    program_id UUID NOT NULL,
    mapping_id UUID,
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
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_learning_journeys_mentee FOREIGN KEY (mentee_id) REFERENCES users(id),
    CONSTRAINT fk_learning_journeys_program FOREIGN KEY (program_id) REFERENCES mentorship_programs(id),
    CONSTRAINT fk_learning_journeys_mapping FOREIGN KEY (mapping_id) REFERENCES mentor_mentee_mappings(id)
);

CREATE INDEX IF NOT EXISTS idx_learning_journeys_mentee ON learning_journeys(mentee_id);
CREATE INDEX IF NOT EXISTS idx_learning_journeys_program ON learning_journeys(program_id);
CREATE INDEX IF NOT EXISTS idx_learning_journeys_mapping ON learning_journeys(mapping_id);

-- Feedback table
CREATE TABLE IF NOT EXISTS feedback (
    id UUID PRIMARY KEY,
    from_user_id UUID NOT NULL,
    to_user_id UUID NOT NULL,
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
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_feedback_from_user FOREIGN KEY (from_user_id) REFERENCES users(id),
    CONSTRAINT fk_feedback_to_user FOREIGN KEY (to_user_id) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_feedback_from_user ON feedback(from_user_id);
CREATE INDEX IF NOT EXISTS idx_feedback_to_user ON feedback(to_user_id);
CREATE INDEX IF NOT EXISTS idx_feedback_type ON feedback(feedback_type);
CREATE INDEX IF NOT EXISTS idx_feedback_rating ON feedback(rating);

-- Assessments table
CREATE TABLE IF NOT EXISTS assessments (
    id UUID PRIMARY KEY,
    mentee_id UUID NOT NULL,
    evaluator_id UUID NOT NULL,
    learning_journey_id UUID,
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
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_assessments_mentee FOREIGN KEY (mentee_id) REFERENCES users(id),
    CONSTRAINT fk_assessments_evaluator FOREIGN KEY (evaluator_id) REFERENCES users(id),
    CONSTRAINT fk_assessments_journey FOREIGN KEY (learning_journey_id) REFERENCES learning_journeys(id)
);

CREATE INDEX IF NOT EXISTS idx_assessments_mentee ON assessments(mentee_id);
CREATE INDEX IF NOT EXISTS idx_assessments_evaluator ON assessments(evaluator_id);
CREATE INDEX IF NOT EXISTS idx_assessments_type ON assessments(assessment_type);
CREATE INDEX IF NOT EXISTS idx_assessments_status ON assessments(status);

-- Add foreign key for tasks -> learning_journeys (after learning_journeys table is created)
ALTER TABLE tasks ADD CONSTRAINT fk_tasks_learning_journey FOREIGN KEY (learning_journey_id) REFERENCES learning_journeys(id);

-- Add foreign key for milestones -> learning_journeys
ALTER TABLE milestones ADD CONSTRAINT fk_milestones_learning_journey FOREIGN KEY (learning_journey_id) REFERENCES learning_journeys(id);
