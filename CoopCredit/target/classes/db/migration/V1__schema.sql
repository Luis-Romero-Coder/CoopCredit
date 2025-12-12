CREATE TABLE afiliates (
  id BIGSERIAL PRIMARY KEY,
  document VARCHAR(64) NOT NULL UNIQUE,
  name VARCHAR(255) NOT NULL,
  salary DOUBLE PRECISION NOT NULL,
  joined_at DATE NOT NULL,
  status VARCHAR(20) NOT NULL
);

CREATE TABLE risk_evaluations (
  id BIGSERIAL PRIMARY KEY,
  score INTEGER,
  risk_level VARCHAR(20),
  detail TEXT,
  reason TEXT
);

CREATE TABLE credit_applications (
  id BIGSERIAL PRIMARY KEY,
  affiliate_id BIGINT NOT NULL,
  amount DOUBLE PRECISION NOT NULL,
  term_months INTEGER NOT NULL,
  rate DOUBLE PRECISION NOT NULL,
  requested_at DATE NOT NULL,
  status VARCHAR(20) NOT NULL,
  evaluation_id BIGINT
);
