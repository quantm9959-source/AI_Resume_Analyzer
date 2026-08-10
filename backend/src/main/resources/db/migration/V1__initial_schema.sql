CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(255) NOT NULL UNIQUE,
  full_name VARCHAR(255) NOT NULL,
  password_hash VARCHAR(255) NULL,
  provider VARCHAR(32) NOT NULL,
  role VARCHAR(32) NOT NULL,
  credits INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE refresh_tokens (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  token_hash VARCHAR(128) NOT NULL UNIQUE,
  expires_at TIMESTAMP NOT NULL,
  revoked BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_refresh_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE credit_packages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  credits INT NOT NULL,
  price_cents INT NOT NULL,
  currency VARCHAR(8) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE purchases (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  credit_package_id BIGINT NOT NULL,
  credits INT NOT NULL,
  amount_cents INT NOT NULL,
  currency VARCHAR(8) NOT NULL,
  status VARCHAR(32) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  completed_at TIMESTAMP NULL,
  CONSTRAINT fk_purchase_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_purchase_package FOREIGN KEY (credit_package_id) REFERENCES credit_packages(id)
);

CREATE TABLE credit_transactions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  amount INT NOT NULL,
  type VARCHAR(40) NOT NULL,
  reference_id BIGINT NULL,
  note VARCHAR(500) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_credit_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE analysis_results (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  file_name VARCHAR(255) NOT NULL,
  candidate_name VARCHAR(255) NULL,
  candidate_email VARCHAR(255) NULL,
  mobile_number VARCHAR(64) NULL,
  predicted_field VARCHAR(120) NULL,
  candidate_level VARCHAR(80) NULL,
  resume_score INT NOT NULL,
  no_of_pages INT NOT NULL,
  skills_json JSON NOT NULL,
  recommended_skills_json JSON NOT NULL,
  recommended_courses_json JSON NOT NULL,
  score_breakdown_json JSON NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_analysis_user FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO credit_packages (name, credits, price_cents, currency, active) VALUES
('Starter Pack', 5, 4900, 'USD', TRUE),
('Career Pack', 15, 9900, 'USD', TRUE),
('Pro Pack', 40, 19900, 'USD', TRUE);

