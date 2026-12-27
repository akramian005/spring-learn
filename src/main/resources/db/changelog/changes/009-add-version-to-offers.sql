--liquibase formatted sql

--changeset learner:009-add-version-to-offers
ALTER TABLE offers
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE offers DROP COLUMN version;
