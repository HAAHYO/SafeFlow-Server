CREATE INDEX idx_transactions_customer_created_at ON transactions (customer_id, created_at);
CREATE INDEX idx_transactions_created_at_id ON transactions (created_at, id);
CREATE INDEX idx_care_action_created_at_id ON care_action (created_at, id);
CREATE INDEX idx_care_action_customer_status ON care_action (customer_id, status);
CREATE INDEX idx_care_action_send_history_care_action_created_at_id ON care_action_send_history (care_action_id, created_at, id);
