ALTER TABLE credit_applications
  ADD CONSTRAINT fk_affiliate
  FOREIGN KEY (affiliate_id) REFERENCES affiliates(id);

ALTER TABLE credit_applications
  ADD CONSTRAINT fk_evaluation
  FOREIGN KEY (evaluation_id) REFERENCES risk_evaluations(id);
