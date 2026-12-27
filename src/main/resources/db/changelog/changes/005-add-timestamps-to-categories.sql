--liquibase formatted sql

--changeset learner:005-add-timestamps-to-categories
ALTER TABLE categories
    ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT now();
--rollback ALTER TABLE categories DROP COLUMN created_at, DROP COLUMN updated_at;
