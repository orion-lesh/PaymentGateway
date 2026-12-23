--liquibase formatted sql

--changeset oleksii:003
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT count(*) FROM information_schema.columns WHERE table_name = 'payments' AND column_name = 'id'
--comment: Align primary key column with PaymentEntity (@Column(name = "payment_id")). Skipped if already renamed manually.
ALTER TABLE payments RENAME COLUMN id TO payment_id;