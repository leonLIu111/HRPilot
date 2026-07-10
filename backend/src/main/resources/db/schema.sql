-- AI秒聘 schema (H2 MODE=MySQL 方言)
-- 表前缀 miaopin_；枚举一律 VARCHAR 存英文 code
-- 软删统一 deleted BOOLEAN NOT NULL DEFAULT FALSE

DROP TABLE IF EXISTS miaopin_talent_pool;
DROP TABLE IF EXISTS miaopin_interview;
DROP TABLE IF EXISTS miaopin_ai_evaluation_report;
DROP TABLE IF EXISTS miaopin_resume_file;
DROP TABLE IF EXISTS miaopin_candidate;
DROP TABLE IF EXISTS miaopin_job_ai_tag;
DROP TABLE IF EXISTS miaopin_job;

CREATE TABLE miaopin_job (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    recruit_type VARCHAR(20) NOT NULL,
    education VARCHAR(20),
    experience VARCHAR(20),
    category VARCHAR(20) NOT NULL,
    salary_min INT NOT NULL,
    salary_max INT NOT NULL,
    salary_months VARCHAR(20),
    reason VARCHAR(50) NOT NULL,
    level VARCHAR(20),
    is_key_position BOOLEAN NOT NULL DEFAULT FALSE,
    hc_count INT NOT NULL,
    priority VARCHAR(20),
    status VARCHAR(20) NOT NULL,
    work_type VARCHAR(20) NOT NULL,
    location VARCHAR(100) NOT NULL,
    department VARCHAR(100) NOT NULL,
    demand_month VARCHAR(10) NOT NULL,
    direct_leader VARCHAR(50),
    recruiter VARCHAR(50),
    hrbp_owner VARCHAR(50),
    start_date DATE NOT NULL,
    latest_arrival_date DATE,
    actual_finish_date DATE,
    description TEXT NOT NULL,
    requirement TEXT,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE miaopin_job_ai_tag (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    job_id BIGINT NOT NULL,
    group_type VARCHAR(20) NOT NULL,
    tag_name VARCHAR(50) NOT NULL,
    source VARCHAR(20) NOT NULL,
    confidence DECIMAL(3,2),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_job_group_tag UNIQUE (job_id, group_type, tag_name)
);
CREATE INDEX idx_job_group ON miaopin_job_ai_tag (job_id, group_type);

CREATE TABLE miaopin_candidate (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    source VARCHAR(20) NOT NULL,
    target_job_id BIGINT,
    applied_job_name VARCHAR(100),
    latest_resume_id BIGINT,
    resume_version INT NOT NULL DEFAULT 1,
    contact VARCHAR(100),
    interview_status VARCHAR(20) NOT NULL,
    pool_status VARCHAR(20) NOT NULL,
    grade VARCHAR(2),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE miaopin_resume_file (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL,
    file_name VARCHAR(200) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    file_type VARCHAR(10) NOT NULL,
    parsed_text TEXT,
    upload_time TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_resume_candidate ON miaopin_resume_file (candidate_id);

CREATE TABLE miaopin_ai_evaluation_report (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    report_no VARCHAR(40) NOT NULL UNIQUE,
    candidate_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    score INT NOT NULL,
    grade VARCHAR(2) NOT NULL,
    conclusion VARCHAR(50) NOT NULL,
    match_rate INT NOT NULL,
    resume_credibility INT NOT NULL,
    risk_level VARCHAR(10) NOT NULL,
    radar_json TEXT NOT NULL,
    analysis_json TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    model_version VARCHAR(20) NOT NULL,
    ai_provider VARCHAR(32),
    ai_model VARCHAR(64),
    ai_generated BOOLEAN NOT NULL DEFAULT FALSE,
    fallback_used BOOLEAN NOT NULL DEFAULT FALSE,
    needs_human_review BOOLEAN NOT NULL DEFAULT TRUE,
    ai_error_summary VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_report_candidate ON miaopin_ai_evaluation_report (candidate_id);
CREATE INDEX idx_report_job ON miaopin_ai_evaluation_report (job_id);

CREATE TABLE miaopin_interview (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    round_code VARCHAR(20) NOT NULL,
    interview_time TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    offer_join_date DATE,
    entry_status VARCHAR(20),
    actual_join_date DATE,
    interviewer VARCHAR(50),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_interview_candidate ON miaopin_interview (candidate_id);
CREATE INDEX idx_interview_job ON miaopin_interview (job_id);

CREATE TABLE miaopin_talent_pool (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL UNIQUE,
    source VARCHAR(20) NOT NULL,
    entered_at TIMESTAMP NOT NULL,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT FALSE
);