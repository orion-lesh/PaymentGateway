--liquibase formatted sql

--changeset oleksii:004-migrate-statuses
--comment: Map old statuses to the new Stripe-like lifecycle
UPDATE payments SET status = 'PENDING'   WHERE status = 'NEW';
UPDATE payments SET status = 'SUCCEEDED' WHERE status = 'PROCESSED';
UPDATE payments SET status = 'FAILED'    WHERE status = 'DECLINED';

--changeset oleksii:004-status-check
ALTER TABLE payments ADD CONSTRAINT chk_payments_status
    CHECK (status IN ('PENDING', 'REQUIRES_ACTION', 'PROCESSING', 'SUCCEEDED', 'FAILED', 'CANCELED', 'REFUNDED'));

--changeset oleksii:004-version
--comment: Optimistic locking (@Version in PaymentEntity)
ALTER TABLE payments ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

--changeset oleksii:004-fk-user
--comment: NOT VALID = enforced for new/updated rows, old orphan rows are not rejected
ALTER TABLE payments ADD CONSTRAINT fk_payments_user
    FOREIGN KEY (user_id) REFERENCES users (id) NOT VALID;