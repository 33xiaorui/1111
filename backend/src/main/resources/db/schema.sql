CREATE DATABASE IF NOT EXISTS research_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE research_management;

CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL COMMENT 'RESEARCHER/COLLEGE_ADMIN/SCHOOL_ADMIN/FINANCE',
    department VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    status TINYINT DEFAULT 1 COMMENT '1正常 0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE research_project (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_name VARCHAR(200) NOT NULL,
    project_type VARCHAR(20) NOT NULL COMMENT 'NATIONAL/PROVINCIAL/SCHOOL/HORIZONTAL',
    applicant_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/PENDING_COLLEGE/PENDING_SCHOOL/APPROVED/REJECTED/CLOSED/SETTLED',
    apply_date DATETIME,
    budget_total DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    description TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_project_applicant FOREIGN KEY (applicant_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE project_approval (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    approver_id BIGINT NOT NULL,
    approval_level VARCHAR(20) NOT NULL COMMENT 'COLLEGE/SCHOOL',
    result VARCHAR(20) NOT NULL COMMENT 'APPROVED/REJECTED',
    opinion TEXT,
    approve_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_approval_project FOREIGN KEY (project_id) REFERENCES research_project(id),
    CONSTRAINT fk_approval_approver FOREIGN KEY (approver_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE budget_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    category VARCHAR(30) NOT NULL COMMENT 'TRAVEL/EQUIPMENT/MATERIAL/LABOR/MEETING/PUBLISH/OTHER',
    amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    description VARCHAR(500),
    CONSTRAINT fk_budget_project FOREIGN KEY (project_id) REFERENCES research_project(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE expense_claim (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    category VARCHAR(30) NOT NULL COMMENT 'TRAVEL/EQUIPMENT/MATERIAL/LABOR/MEETING/PUBLISH/OTHER',
    amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    invoice_no VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING_COLLEGE' COMMENT 'PENDING_COLLEGE/PENDING_FINANCE/APPROVED/REJECTED/WITHDRAWN/PAID',
    apply_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    description TEXT,
    college_opinion VARCHAR(500) NULL,
    college_audit_time DATETIME NULL,
    finance_opinion VARCHAR(500) NULL,
    finance_audit_time DATETIME NULL,
    invoice_file VARCHAR(500) NULL,
    pay_time DATETIME NULL,
    payee_account VARCHAR(100) NULL,
    payee_name VARCHAR(50) NULL,
    CONSTRAINT fk_claim_project FOREIGN KEY (project_id) REFERENCES research_project(id),
    CONSTRAINT fk_claim_applicant FOREIGN KEY (applicant_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE expense_audit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    claim_id BIGINT NOT NULL,
    auditor_id BIGINT NOT NULL,
    result VARCHAR(20) NOT NULL COMMENT 'APPROVED/REJECTED',
    audit_type VARCHAR(20) NULL COMMENT 'COLLEGE/FINANCE/WITHDRAW',
    opinion TEXT,
    audit_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_claim_id (claim_id),
    CONSTRAINT fk_audit_claim FOREIGN KEY (claim_id) REFERENCES expense_claim(id),
    CONSTRAINT fk_audit_auditor FOREIGN KEY (auditor_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE expense_settlement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    total_budget DECIMAL(12,2) NOT NULL,
    total_expense DECIMAL(12,2) NOT NULL,
    balance DECIMAL(12,2) NOT NULL,
    settlement_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    handler_id BIGINT NOT NULL,
    remark TEXT,
    CONSTRAINT fk_settlement_project FOREIGN KEY (project_id) REFERENCES research_project(id),
    CONSTRAINT fk_settlement_handler FOREIGN KEY (handler_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
