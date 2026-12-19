-- 1. Base User Table
CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email_encrypted VARCHAR(255) NOT NULL UNIQUE,
    email_hash VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(60) NOT NULL,
    image_path VARCHAR(512) UNIQUE,
    user_type ENUM('STUDENT', 'TEACHER', 'INSTITUTE', 'ADMIN') NOT NULL,
    url VARCHAR(255) NOT NULL
);

-- 2. TCC Group Table
CREATE TABLE group_tcc (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(8) UNIQUE NOT NULL,
    tcc_name VARCHAR(255) NOT NULL,
    tcc_url VARCHAR(300) NOT NULL UNIQUE,
    theme_tcc VARCHAR(255),
    summary TEXT,
    formation_date DATE,
    image_path VARCHAR(512) UNIQUE,
    leader_id BIGINT NOT NULL,
    members_num INTEGER DEFAULT 1
);

CREATE TABLE task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task VARCHAR(255) NOT NULL,
    create_date DATE DEFAULT (STR_TO_DATE(CURRENT_TIMESTAMP, '%Y-%m-%d')),
    create_time TIME DEFAULT (STR_TO_DATE(CURRENT_TIMESTAMP, '%H:%i:%s')),
    user_id BIGINT NOT NULL,
    group_id BIGINT NOT NULL,
    group_code VARCHAR(255) NOT NULL,
    status ENUM('MARKED', 'UNMARKED') NOT NULL DEFAULT 'UNMARKED',
    CONSTRAINT fk_task_group FOREIGN KEY (group_id) REFERENCES group_tcc(id) ON DELETE CASCADE,
    CONSTRAINT fk_task_user FOREIGN KEY  (user_id) REFERENCES user(id)
);

CREATE TABLE note (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    message VARCHAR(255) NOT NULL,
    create_date DATE DEFAULT (STR_TO_DATE(CURRENT_TIMESTAMP, '%Y-%m-%d')),
    create_time TIME DEFAULT (STR_TO_DATE(CURRENT_TIMESTAMP, '%H:%i:%s')),
    color ENUM('YELLOW', 'BLUE', 'RED', 'GREEN', 'PINK', 'WHITE', 'ORANGE') NOT NULL,
    user_id BIGINT NOT NULL,
    group_id BIGINT NOT NULL,
    group_code VARCHAR(255) NOT NULL,
    CONSTRAINT fk_note_group FOREIGN KEY (group_id) REFERENCES group_tcc(id) ON DELETE CASCADE,
    CONSTRAINT fk_note_user FOREIGN KEY  (user_id) REFERENCES user(id)

);

-- 3. User Type Specializations
CREATE TABLE institute (
    user_id BIGINT PRIMARY KEY,
    cnpj VARCHAR(14) NOT NULL UNIQUE,
    name VARCHAR(255),
    official_address VARCHAR(255),
    CONSTRAINT fk_institute_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
);

CREATE TABLE student (
    user_id BIGINT PRIMARY KEY,
    ra VARCHAR(15) NOT NULL UNIQUE,
    course VARCHAR(100),
    period ENUM('MORNING', 'AFTERNOON', 'FULL_TIME', 'NIGHT') NOT NULL,
    institute_id BIGINT,
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    CONSTRAINT fk_student_institute FOREIGN KEY (institute_id) REFERENCES institute(user_id) ON DELETE RESTRICT
);

CREATE TABLE teacher (
    user_id BIGINT PRIMARY KEY,
    registration VARCHAR(20) NOT NULL UNIQUE,
    area VARCHAR(100),
    institute_id BIGINT,
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    CONSTRAINT fk_teacher_institute FOREIGN KEY (institute_id) REFERENCES institute(user_id) ON DELETE RESTRICT
);

-- 4. Join Tables (Many-to-Many relationships)
CREATE TABLE group_user (
    group_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (group_id, user_id),
    CONSTRAINT fk_gs_group FOREIGN KEY (group_id) REFERENCES group_tcc(id) ON DELETE CASCADE,
    CONSTRAINT fk_gs_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
);

CREATE TABLE group_invite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    group_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_invite_group FOREIGN KEY (group_id) REFERENCES group_tcc(id) ON DELETE CASCADE,
    CONSTRAINT fk_invite_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 5. Files Table (One-to-Many: One group has many files)
CREATE TABLE file (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    path VARCHAR(255) NOT NULL,
    version INTEGER NOT NULL,
    group_id BIGINT, -- Referenced by 'group' in FileEntity
    author_id BIGINT NOT NULL, -- Referenced by 'author' in FileEntity
    receiver_id BIGINT, -- Referenced by 'receiver' in FileEntity
    upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    code VARCHAR(255) NOT NULL,
    hash VARCHAR(64),
    CONSTRAINT fk_file_group FOREIGN KEY (group_id) REFERENCES group_tcc(id) ON DELETE CASCADE,
    CONSTRAINT fk_file_author FOREIGN KEY (author_id) REFERENCES user(id),
    CONSTRAINT fk_file_receiver FOREIGN KEY (receiver_id) REFERENCES user(id) ON DELETE CASCADE
);

-- 6. Issues and Messages
CREATE TABLE issue (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    color VARCHAR(16) NOT NULL,
    limit_date DATETIME NOT NULL,
    group_id BIGINT,
    author_id BIGINT,
    visibility ENUM('FORALL', 'GROUP', 'TEACHERS') DEFAULT 'GROUP',
    CONSTRAINT fk_issue_group FOREIGN KEY (group_id) REFERENCES group_tcc(id) ON DELETE CASCADE,
    CONSTRAINT fk_issue_creator FOREIGN KEY (author_id) REFERENCES user(id)
);

CREATE TABLE message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content TEXT NOT NULL,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    sender_id BIGINT,
    group_id BIGINT,
    channel_type VARCHAR(50) NOT NULL,
    recipient_id BIGINT NULL,
    CONSTRAINT fk_msg_sender FOREIGN KEY (sender_id) REFERENCES user(id),
    CONSTRAINT fk_msg_group FOREIGN KEY (group_id) REFERENCES group_tcc(id) ON DELETE CASCADE,
    CONSTRAINT fk_msg_recipient FOREIGN KEY (recipient_id) REFERENCES user(id)
);