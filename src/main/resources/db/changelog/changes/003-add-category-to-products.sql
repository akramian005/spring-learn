--liquibase formatted sql

--changeset learner:003-add-category-to-products
ALTER TABLE products
    ADD COLUMN category_id BIGINT NOT NULL REFERENCES categories (id);
--rollback ALTER TABLE products DROP COLUMN category_id;
