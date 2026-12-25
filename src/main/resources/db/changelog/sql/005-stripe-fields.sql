--liquibase formatted sql

--changeset oleksii:005-stripe-fields
ALTER TABLE payments ADD COLUMN currency VARCHAR(3) NOT NULL DEFAULT 'EUR';
ALTER TABLE payments ADD COLUMN idempotency_key VARCHAR(255);
ALTER TABLE payments ADD COLUMN stripe_payment_intent_id VARCHAR(255);
ALTER TABLE payments ADD COLUMN failure_reason VARCHAR(500);

ALTER TABLE payments ADD CONSTRAINT uq_payments_idempotency_key UNIQUE (idempotency_key);
ALTER TABLE payments ADD CONSTRAINT uq_payments_stripe_pi UNIQUE (stripe_payment_intent_id);