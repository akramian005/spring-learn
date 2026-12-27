--liquibase formatted sql

--changeset learner:004-add-timestamps-to-products
ALTER TABLE products
    ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT now();
--rollback ALTER TABLE products DROP COLUMN created_at, DROP COLUMN updated_at;
