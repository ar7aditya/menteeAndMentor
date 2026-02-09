-- ============================================
-- V6: Seed Phase 2 Data (MySQL)
-- ============================================

-- ============================================
-- Learning Journeys
-- ============================================
INSERT INTO learning_journeys (id, mentee_id, program_id, mapping_id, start_date, day_30_target_date, day_60_target_date, day_90_target_date, day_30_progress, day_60_progress, day_90_progress, overall_progress, current_phase, is_completed, created_at)
VALUES 
(
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000001', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0004-000000000001', '-', '')),
    '2026-01-15',
    '2026-02-14',
    '2026-03-16',
    '2026-04-15',
    100,
    65,
    0,
    55,
    2,
    FALSE,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000002', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000006', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0004-000000000002', '-', '')),
    '2026-01-20',
    '2026-02-19',
    '2026-03-21',
    '2026-04-20',
    85,
    30,
    0,
    38,
    2,
    FALSE,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000003', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000007', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0004-000000000003', '-', '')),
    '2026-01-22',
    '2026-02-21',
    '2026-03-23',
    '2026-04-22',
    60,
    0,
    0,
    20,
    1,
    FALSE,
    NOW()
);

-- ============================================
-- Milestones for Program 1
-- ============================================
INSERT INTO milestones (id, name, target_date, achieved_date, status, description, week_number, is_keystone_event, program_id, display_order, created_at)
VALUES
(
    UNHEX(REPLACE('00000000-0000-0000-0006-000000000001', '-', '')),
    'Complete Orientation',
    '2026-01-22',
    '2026-01-20',
    'COMPLETED',
    'Complete all onboarding and orientation materials',
    1,
    TRUE,
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    1,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0006-000000000002', '-', '')),
    'First 1:1 with Mentor',
    '2026-01-29',
    '2026-01-28',
    'COMPLETED',
    'Have the first 1:1 meeting with assigned mentor',
    2,
    TRUE,
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    2,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0006-000000000003', '-', '')),
    'Development Environment Setup',
    '2026-02-05',
    '2026-02-03',
    'COMPLETED',
    'Set up development environment and tools',
    3,
    FALSE,
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    3,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0006-000000000004', '-', '')),
    '30-Day Review',
    '2026-02-14',
    NULL,
    'IN_PROGRESS',
    '30-day progress review with mentor',
    4,
    TRUE,
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    4,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0006-000000000005', '-', '')),
    'First Code Contribution',
    '2026-02-28',
    NULL,
    'IN_PROGRESS',
    'Submit first code contribution to the main repository',
    6,
    TRUE,
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    5,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0006-000000000006', '-', '')),
    'Complete Training Modules',
    '2026-03-07',
    NULL,
    'PENDING',
    'Complete all mandatory training modules',
    7,
    FALSE,
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    6,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0006-000000000007', '-', '')),
    '60-Day Review',
    '2026-03-16',
    NULL,
    'PENDING',
    '60-day progress review with mentor',
    8,
    TRUE,
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    7,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0006-000000000008', '-', '')),
    'Own a Feature',
    '2026-03-30',
    NULL,
    'PENDING',
    'Take ownership of a feature from design to deployment',
    10,
    TRUE,
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    8,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0006-000000000009', '-', '')),
    'Present to Team',
    '2026-04-07',
    NULL,
    'PENDING',
    'Present learnings or project to the team',
    11,
    FALSE,
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    9,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0006-000000000010', '-', '')),
    '90-Day Final Review',
    '2026-04-15',
    NULL,
    'PENDING',
    'Final 90-day review and assessment',
    12,
    TRUE,
    UNHEX(REPLACE('00000000-0000-0000-0002-000000000001', '-', '')),
    10,
    NOW()
);

-- ============================================
-- Tasks for Emma (Mentee 005)
-- ============================================
INSERT INTO tasks (id, title, description, status, priority, due_date, progress, assigned_to, created_by, category, estimated_hours, learning_journey_id, created_at)
VALUES
(
    UNHEX(REPLACE('00000000-0000-0000-0007-000000000001', '-', '')),
    'Read Company Handbook',
    'Read the company handbook and employee guidelines document',
    'COMPLETED',
    'HIGH',
    '2026-01-20',
    100,
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'Onboarding',
    4,
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000001', '-', '')),
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0007-000000000002', '-', '')),
    'Complete Security Training',
    'Complete mandatory security awareness training modules',
    'COMPLETED',
    'HIGH',
    '2026-01-25',
    100,
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'Training',
    2,
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000001', '-', '')),
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0007-000000000003', '-', '')),
    'Setup Development Environment',
    'Install and configure IDE, Git, Docker, and all required development tools',
    'COMPLETED',
    'HIGH',
    '2026-01-30',
    100,
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'Technical',
    8,
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000001', '-', '')),
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0007-000000000004', '-', '')),
    'Review Architecture Docs',
    'Review and understand the system architecture documentation',
    'IN_PROGRESS',
    'MEDIUM',
    '2026-02-10',
    60,
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'Technical',
    6,
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000001', '-', '')),
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0007-000000000005', '-', '')),
    'First Bug Fix',
    'Pick up and complete your first bug fix from the backlog',
    'IN_PROGRESS',
    'HIGH',
    '2026-02-15',
    40,
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'Development',
    16,
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000001', '-', '')),
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0007-000000000006', '-', '')),
    'Write Technical Documentation',
    'Write documentation for the feature you are working on',
    'PENDING',
    'MEDIUM',
    '2026-02-28',
    0,
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'Documentation',
    4,
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000001', '-', '')),
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0007-000000000007', '-', '')),
    'Code Review Practice',
    'Review at least 3 PRs and provide constructive feedback',
    'PENDING',
    'MEDIUM',
    '2026-03-10',
    0,
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'Development',
    6,
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000001', '-', '')),
    NOW()
);

-- ============================================
-- Tasks for James (Mentee 006)
-- ============================================
INSERT INTO tasks (id, title, description, status, priority, due_date, progress, assigned_to, created_by, category, estimated_hours, learning_journey_id, created_at)
VALUES
(
    UNHEX(REPLACE('00000000-0000-0000-0007-000000000008', '-', '')),
    'Read Company Handbook',
    'Read the company handbook and employee guidelines document',
    'COMPLETED',
    'HIGH',
    '2026-01-25',
    100,
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000006', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'Onboarding',
    4,
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000002', '-', '')),
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0007-000000000009', '-', '')),
    'Backend Architecture Overview',
    'Study the backend architecture and microservices design',
    'COMPLETED',
    'HIGH',
    '2026-02-01',
    100,
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000006', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'Technical',
    8,
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000002', '-', '')),
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0007-000000000010', '-', '')),
    'API Development Task',
    'Develop a new REST API endpoint following team conventions',
    'IN_PROGRESS',
    'HIGH',
    '2026-02-15',
    50,
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000006', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'Development',
    20,
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000002', '-', '')),
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0007-000000000011', '-', '')),
    'Database Optimization',
    'Analyze and optimize slow database queries',
    'PENDING',
    'MEDIUM',
    '2026-03-01',
    0,
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000006', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'Development',
    12,
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000002', '-', '')),
    NOW()
);

-- ============================================
-- Feedback entries
-- ============================================
INSERT INTO feedback (id, from_user_id, to_user_id, feedback_type, rating, comments, is_anonymous, week_number, period_label, communication_rating, technical_skills_rating, availability_rating, overall_satisfaction_rating, strengths, areas_for_improvement, created_at)
VALUES
(
    UNHEX(REPLACE('00000000-0000-0000-0008-000000000001', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    'MENTOR_TO_MENTEE',
    5,
    'Emma has shown exceptional progress in her first month. She quickly grasped the development environment setup and has already started contributing to code reviews.',
    FALSE,
    4,
    '30-Day Review',
    5,
    4,
    5,
    5,
    'Quick learner, excellent communication, proactive in asking questions',
    'Could focus more on understanding the business context of features',
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0008-000000000002', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000006', '-', '')),
    'MENTOR_TO_MENTEE',
    4,
    'James is making steady progress. His backend development skills are strong, but he needs to work on his documentation practices.',
    FALSE,
    4,
    '30-Day Review',
    4,
    5,
    4,
    4,
    'Strong technical skills, good problem-solving abilities',
    'Documentation and communication could be improved',
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0008-000000000003', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    'MENTEE_TO_MENTOR',
    5,
    'Sarah has been an excellent mentor. She is always available for questions and provides clear, actionable guidance.',
    FALSE,
    4,
    '30-Day Review',
    5,
    5,
    5,
    5,
    'Very supportive, clear explanations, patient',
    NULL,
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0008-000000000004', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    'WEEKLY_CHECKIN',
    4,
    'Good progress this week on the bug fix. Keep up the momentum!',
    FALSE,
    6,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NOW()
);

-- ============================================
-- Assessments
-- ============================================
INSERT INTO assessments (id, mentee_id, evaluator_id, learning_journey_id, assessment_type, status, scheduled_date, completed_date, overall_score, overall_rating, technical_competency, communication_skills, problem_solving, initiative, teamwork, adaptability, accomplishments, goals_met, areas_of_strength, areas_for_development, goals_for_next_period, evaluator_comments, recommendation, created_at)
VALUES
(
    UNHEX(REPLACE('00000000-0000-0000-0009-000000000001', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000001', '-', '')),
    '30_DAY',
    'APPROVED',
    '2026-02-14',
    '2026-02-15',
    92,
    'EXCEEDS',
    4,
    5,
    4,
    5,
    5,
    5,
    'Completed onboarding ahead of schedule. Successfully set up development environment. Started contributing to code reviews.',
    'All 30-day goals met and some exceeded',
    'Communication, proactiveness, learning speed',
    'Deep dive into system architecture, technical documentation',
    'Complete first feature development. Take ownership of a component.',
    'Emma has exceeded expectations in her first 30 days. Recommend continuing on the current trajectory.',
    'CONTINUE',
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0009-000000000002', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000006', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000002', '-', '')),
    '30_DAY',
    'SUBMITTED',
    '2026-02-19',
    '2026-02-20',
    78,
    'MEETS',
    5,
    3,
    4,
    4,
    4,
    4,
    'Completed onboarding. Good progress on backend understanding.',
    'Most goals met with minor delays',
    'Technical skills, problem-solving',
    'Communication, documentation habits',
    'Improve communication frequency. Complete API development task.',
    'James shows strong technical potential. Focus on soft skills in the next phase.',
    'CONTINUE',
    NOW()
),
(
    UNHEX(REPLACE('00000000-0000-0000-0009-000000000003', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000005', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0000-000000000003', '-', '')),
    UNHEX(REPLACE('00000000-0000-0000-0005-000000000001', '-', '')),
    '60_DAY',
    'DRAFT',
    '2026-03-16',
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NOW()
);
