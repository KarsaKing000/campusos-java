CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL PRIMARY KEY,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    display_name VARCHAR(80) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS knowledge_documents (
    id BIGINT NOT NULL PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    file_name VARCHAR(255),
    content_type VARCHAR(120),
    storage_key VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'READY',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    INDEX idx_knowledge_owner (owner_id)
);

CREATE TABLE IF NOT EXISTS knowledge_tags (
    id BIGINT NOT NULL PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    name VARCHAR(80) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT uk_knowledge_tag_owner_name UNIQUE (owner_id, name)
);

CREATE TABLE IF NOT EXISTS knowledge_document_tags (
    document_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (document_id, tag_id)
);

CREATE TABLE IF NOT EXISTS campus_projects (
    id BIGINT NOT NULL PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'PLANNED',
    started_at DATE,
    ended_at DATE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    INDEX idx_project_owner (owner_id)
);

CREATE TABLE IF NOT EXISTS career_jobs (
    id BIGINT NOT NULL PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    company VARCHAR(160) NOT NULL,
    title VARCHAR(160) NOT NULL,
    jd_content TEXT NOT NULL,
    skills TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'SAVED',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    INDEX idx_job_owner (owner_id)
);

CREATE TABLE IF NOT EXISTS career_interviews (
    id BIGINT NOT NULL PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    job_id BIGINT,
    interview_at TIMESTAMP,
    notes TEXT,
    result VARCHAR(40),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS resume_versions (
    id BIGINT NOT NULL PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    content TEXT NOT NULL,
    version_no INT NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS ai_tasks (
    id BIGINT NOT NULL PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    task_type VARCHAR(40) NOT NULL,
    input_text TEXT,
    result_text TEXT,
    status VARCHAR(30) NOT NULL,
    error_message VARCHAR(1000),
    created_at TIMESTAMP NOT NULL,
    started_at TIMESTAMP,
    finished_at TIMESTAMP,
    updated_at TIMESTAMP NOT NULL,
    INDEX idx_ai_task_owner_status (owner_id, status)
);

CREATE TABLE IF NOT EXISTS counter_events (
    id BIGINT NOT NULL PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    counter_name VARCHAR(80) NOT NULL,
    delta_value BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    INDEX idx_counter_owner_name (owner_id, counter_name)
);
