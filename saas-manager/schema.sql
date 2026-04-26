-- SaaS Manager schema + seed data (MySQL 8)
CREATE DATABASE IF NOT EXISTS saas_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE saas_manager;

-- =======================
-- Core tables
-- =======================

CREATE TABLE IF NOT EXISTS organizations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  domain VARCHAR(255) NOT NULL UNIQUE,
  plan VARCHAR(50) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('ADMIN','MANAGER','VIEWER') NOT NULL,
  org_id BIGINT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_users_org FOREIGN KEY (org_id) REFERENCES organizations(id)
);

CREATE TABLE IF NOT EXISTS vendors (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  org_id BIGINT NOT NULL,
  name VARCHAR(255) NOT NULL,
  website VARCHAR(255),
  support_email VARCHAR(255),
  contract_url VARCHAR(1024),
  sla_details TEXT,
  contract_end_date DATE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_vendors_org FOREIGN KEY (org_id) REFERENCES organizations(id)
);

CREATE TABLE IF NOT EXISTS subscriptions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  org_id BIGINT NOT NULL,
  tool_name VARCHAR(255) NOT NULL,
  vendor_id BIGINT,
  category VARCHAR(255) NOT NULL,
  status ENUM('ACTIVE','EXPIRED','CANCELLED') NOT NULL,
  billing_cycle ENUM('MONTHLY','ANNUAL') NOT NULL,
  cost DECIMAL(19,4) NOT NULL,
  currency CHAR(3) NOT NULL,
  seats_total INT NOT NULL,
  seats_used INT NOT NULL,
  start_date DATE,
  renewal_date DATE,
  notes TEXT,
  department VARCHAR(255),
  created_by BIGINT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_subs_org FOREIGN KEY (org_id) REFERENCES organizations(id),
  CONSTRAINT fk_subs_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(id),
  CONSTRAINT fk_subs_creator FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS subscription_users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  subscription_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  last_active TIMESTAMP NULL,
  CONSTRAINT fk_su_sub FOREIGN KEY (subscription_id) REFERENCES subscriptions(id) ON DELETE CASCADE,
  CONSTRAINT fk_su_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  UNIQUE KEY uk_sub_user (subscription_id, user_id)
);

CREATE TABLE IF NOT EXISTS alerts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  org_id BIGINT NOT NULL,
  subscription_id BIGINT NULL,
  type ENUM('RENEWAL','EXPIRY','ANOMALY') NOT NULL,
  message TEXT NOT NULL,
  is_read BOOLEAN NOT NULL DEFAULT FALSE,
  alert_date DATE NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_alerts_org FOREIGN KEY (org_id) REFERENCES organizations(id),
  CONSTRAINT fk_alerts_sub FOREIGN KEY (subscription_id) REFERENCES subscriptions(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS spend_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  subscription_id BIGINT NOT NULL,
  amount DECIMAL(19,4) NOT NULL,
  currency CHAR(3) NOT NULL,
  billing_date DATE NOT NULL,
  invoice_url VARCHAR(1024),
  CONSTRAINT fk_spend_sub FOREIGN KEY (subscription_id) REFERENCES subscriptions(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS audit_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  org_id BIGINT NOT NULL,
  user_id BIGINT NULL,
  action VARCHAR(100) NOT NULL,
  entity_type VARCHAR(100) NOT NULL,
  entity_id VARCHAR(100),
  old_value LONGTEXT,
  new_value LONGTEXT,
  timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_audit_org FOREIGN KEY (org_id) REFERENCES organizations(id),
  CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS ai_suggestions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  org_id BIGINT NOT NULL,
  suggestion_type VARCHAR(100) NOT NULL,
  message TEXT NOT NULL,
  related_subscription_id BIGINT NULL,
  status ENUM('PENDING','ACCEPTED','DISMISSED') NOT NULL DEFAULT 'PENDING',
  estimated_savings VARCHAR(255),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ai_org FOREIGN KEY (org_id) REFERENCES organizations(id),
  CONSTRAINT fk_ai_sub FOREIGN KEY (related_subscription_id) REFERENCES subscriptions(id) ON DELETE SET NULL
);

-- Refresh tokens for JWT rotation
CREATE TABLE IF NOT EXISTS refresh_tokens (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  token VARCHAR(128) NOT NULL UNIQUE,
  expires_at TIMESTAMP NOT NULL,
  revoked_at TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_rt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- =======================
-- Seed data (no seeded users; use /api/auth/register)
-- =======================

INSERT INTO organizations (name, domain, plan)
VALUES ('Acme Inc', 'acme.com', 'PRO')
ON DUPLICATE KEY UPDATE name = VALUES(name), plan = VALUES(plan);

INSERT INTO vendors (org_id, name, website, support_email, contract_url, contract_end_date)
SELECT o.id, 'GitHub', 'https://github.com', 'support@github.com', 'https://example.com/contract/github', DATE_ADD(CURDATE(), INTERVAL 200 DAY)
FROM organizations o WHERE o.domain='acme.com'
ON DUPLICATE KEY UPDATE website=VALUES(website);

INSERT INTO vendors (org_id, name, website, support_email, contract_url, contract_end_date)
SELECT o.id, 'Atlassian', 'https://atlassian.com', 'support@atlassian.com', 'https://example.com/contract/atlassian', DATE_ADD(CURDATE(), INTERVAL 120 DAY)
FROM organizations o WHERE o.domain='acme.com'
ON DUPLICATE KEY UPDATE website=VALUES(website);

-- Subscriptions
INSERT INTO subscriptions (org_id, tool_name, vendor_id, category, status, billing_cycle, cost, currency, seats_total, seats_used, start_date, renewal_date, notes, department, created_by)
SELECT o.id, 'GitHub Enterprise', v.id, 'DevOps', 'ACTIVE', 'ANNUAL', 24000.00, 'USD', 50, 22, DATE_SUB(CURDATE(), INTERVAL 200 DAY), DATE_ADD(CURDATE(), INTERVAL 25 DAY), 'Core code hosting', 'Engineering', NULL
FROM organizations o
JOIN vendors v ON v.org_id=o.id AND v.name='GitHub'
WHERE o.domain='acme.com'
ON DUPLICATE KEY UPDATE cost=VALUES(cost), seats_used=VALUES(seats_used), renewal_date=VALUES(renewal_date);

INSERT INTO subscriptions (org_id, tool_name, vendor_id, category, status, billing_cycle, cost, currency, seats_total, seats_used, start_date, renewal_date, notes, department, created_by)
SELECT o.id, 'Jira', v.id, 'Productivity', 'ACTIVE', 'MONTHLY', 1200.00, 'USD', 100, 80, DATE_SUB(CURDATE(), INTERVAL 150 DAY), DATE_ADD(CURDATE(), INTERVAL 60 DAY), 'Project tracking', 'Product', NULL
FROM organizations o
JOIN vendors v ON v.org_id=o.id AND v.name='Atlassian'
WHERE o.domain='acme.com'
ON DUPLICATE KEY UPDATE cost=VALUES(cost), seats_used=VALUES(seats_used), renewal_date=VALUES(renewal_date);

-- Spend history (12 months for GitHub subscription)
INSERT INTO spend_history (subscription_id, amount, currency, billing_date, invoice_url)
SELECT s.id, 2000.00, 'USD', DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL n.num MONTH), NULL
FROM subscriptions s
JOIN (SELECT 0 num UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9 UNION ALL SELECT 10 UNION ALL SELECT 11) n
WHERE s.tool_name='GitHub Enterprise'
ON DUPLICATE KEY UPDATE amount=VALUES(amount);

