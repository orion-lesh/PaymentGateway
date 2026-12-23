--liquibase formatted sql

--changeset oleksii:003
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:1 SELECT count(*) FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = 'payments' AND column_name = 'id'
--precondition-sql-check expectedResult:0 SELECT count(*) FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = 'payments' AND column_name = 'payment_id'
--comment: Align primary key column with PaymentEntity (@Column(name = "payment_id")). Skipped if already renamed.
ALTER TABLE payments RENAME COLUMN id TO payment_id;