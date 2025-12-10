CREATE TABLE affiliates (
  id SERIAL PRIMARY KEY,
  document VARCHAR(64) NOT NULL UNIQUE,
  name VARCHAR(255) NOT NULL,
  salary NUMERIC NOT NULL,
  joined_at DATE NOT NULL,
  status VARCHAR(20) NOT NULL
);

CREATE TABLE risk_evaluations (
  id SERIAL PRIMARY KEY,
  score INTEGER,
  risk_level VARCHAR(20),
  detail TEXT,
  reason TEXT
);

CREATE TABLE credit_applications (
  id SERIAL PRIMARY KEY,
  affiliate_id BIGINT NOT NULL,
  amount NUMERIC NOT NULL,
  term_months INTEGER NOT NULL,
  rate NUMERIC NOT NULL,
  requested_at DATE NOT NULL,
  status VARCHAR(20) NOT NULL,
  evaluation_id BIGINT
);
