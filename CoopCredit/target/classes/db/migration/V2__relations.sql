ALTER TABLE credit_applications
  ADD CONSTRAINT fk_afiliate
  FOREIGN KEY (afiliate_id) REFERENCES afiliates(id);

ALTER TABLE credit_applications
  ADD CONSTRAINT fk_evaluation
  FOREIGN KEY (evaluation_id) REFERENCES risk_evaluations(id);
